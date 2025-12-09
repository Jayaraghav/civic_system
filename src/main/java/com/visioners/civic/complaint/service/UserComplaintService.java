package com.visioners.civic.complaint.service;

import static org.mockito.Mockito.description;

import java.io.IOException;
import java.util.*;

import com.visioners.civic.complaint.exception.ResourceNotFoundException;
import com.visioners.civic.util.GeoUtils;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.aws.S3Service;
import com.visioners.civic.community.service.CommunityInteractionService;
import com.visioners.civic.complaint.Specifications.ComplaintSpecification;
import com.visioners.civic.complaint.dto.usercomplaintdtos.*;
import com.visioners.civic.complaint.entity.*;
import com.visioners.civic.complaint.model.*;
import com.visioners.civic.complaint.repository.*;
import com.visioners.civic.exception.*;
import com.visioners.civic.notification.ComplaintNotificationService;
import com.visioners.civic.proximity.ProximityResult;
import com.visioners.civic.proximity.ProximityService;
import com.visioners.civic.subcomplaint.entity.SubComplaint;
import com.visioners.civic.subcomplaint.entity.SubComplaintAssignment;
import com.visioners.civic.subcomplaint.repository.SubComplaintRepository;
import com.visioners.civic.user.entity.Users;
import com.visioners.civic.user.repository.UsersRepository;
import com.visioners.civic.util.ComplaintIdGenerator;
import com.visioners.civic.ml.MLService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserComplaintService {

        private final ComplaintRepository complaintRepository;
        private final DistrictRepository districtRepository;
        private final BlockRepository blockRepository;
        private final DepartmentRepository departmentRepository;
        private final UsersRepository usersRepository;
        private final S3Service s3Service;
        private final GeometryFactory geometryFactory;
        private final ComplaintAudioRepository audioRepository;
        private final ComplaintIdGenerator complaintIdGenerator;
        private final ComplaintNotificationService notificationService;
        private final CommunityInteractionService communityInteractionService;
        private final ComplaintAuditService auditService;
        private final MLService mlService;
        private final SubComplaintRepository subComplaintRepository;
        private final LuceneComplaintIndexService luceneService;
        private final ProximityService proximityService;

        @Transactional
        public ComplaintRaiseResponseDTO raiseComplaint(
                        ComplaintRaiseRequest request,
                        MultipartFile imageFile,
                        MultipartFile audioFile,
                        UserPrincipal principal) throws IOException {

                Users user = usersRepository.findByMobileNumber(principal.getUsername())
                                .orElseThrow(() -> new UserNotFoundException("User not found"));
                
                validateCategory(request.category(),request.subcategory());
                
                Location loc = request.location();
                Point point = createPoint(loc.getLatitude(), loc.getLongitude());

                District district = districtRepository.findByName(loc.getDistrict()).orElseThrow();
                Block block = blockRepository.findByName(loc.getBlock()).orElseThrow();
                
                //ml validation and department routing 
                var mlResponse = mlService.validateAndRouteImage(imageFile, request.description());
                
                System.out.println("========== ML Response Details ==========");
                System.out.println("Prediction Label: " + mlResponse.prediction_label());
                System.out.println("Confidence: " + mlResponse.confidence());
                System.out.println("Department Confidence Scores: " + mlResponse.department_confidence_scores());
                System.out.println("==========================================");
                
                double confidence = mlResponse.confidence();
                boolean mlUnknown = false;
                if(confidence > 3.5 && confidence < 6.5){
                        mlUnknown = true;
                }

                if("Invalid Grievance".equals(mlResponse.prediction_label())){
                        throw new RuntimeException("Image is invalid");
                }

                String deptName = "";
                double mlScore = 0.0;
                if(!mlUnknown){
                        var deptsWithConfidence = mlResponse.department_confidence_scores();
                        for(var depts : deptsWithConfidence.entrySet()){
                                if(mlScore <= depts.getValue()){
                                        mlScore = depts.getValue();
                                        deptName = depts.getKey();
                                }
                        }
                }
                
                Department department = mlUnknown ? null
                                : departmentRepository.findByNameAndBlockId(deptName, block.getId()).orElseThrow();
                
                MultipartFile maskImage = mlService.privacyMask(imageFile);
                String imageUrl = s3Service.uploadFile(maskImage, user.getId());
                String complaintId = complaintIdGenerator.generateComplaintId(loc);

                String description = request.description().isEmpty() ? mlResponse.caption() : request.description();

                Complaint complaint = Complaint.builder()
                                .complaintId(complaintId)
                                .description(description)
                                .severity(IssueSeverity.MEDIUM)
                                .locationPoint(point)
                                .imageUrl(imageUrl)
                                .category(request.category())
                                .subCategory(request.subcategory())
                                .status(mlUnknown ? IssueStatus.PENDING : IssueStatus.OPEN)
                                .raisedBy(user)
                                .district(district)
                                .block(block)
                                .department(department)
                                .mergeCount(0)
                                .build();

                complaintRepository.save(complaint);

                double lat = loc.getLatitude();
                double lon = loc.getLongitude();

                ProximityResult prox = proximityService.evaluate(lat, lon);

                complaint.setCriticalTags(prox.tags());
                complaint.setProximityScore(prox.score());

                // severity calculation
                double proximityScore = prox.score();

                IssueSeverity severity =
                        proximityScore >= 0.50 ? IssueSeverity.HIGH :
                        proximityScore >= 0.20 ? IssueSeverity.MEDIUM :
                                        IssueSeverity.LOW;

                complaint.setSeverity(severity);

                complaint.setCriticalTags(prox.tags());
                complaint.setProximityScore(prox.score());

                luceneService.indexComplaint(complaint);

                handleAudioUpload(audioFile, complaint, user);

                if (!mlUnknown) {
                        notificationService.notifyDepartmentOfficer(
                                        complaintId, department.getId(), NotificationType.NEW_COMPLAINT);
                } else {
                        notificationService.notifyBlockAdmin(
                                        complaintId, block.getId(), NotificationType.FOR_ROUTING);
                }

                auditService.log(
                                complaint.getId(), null, ActionType.CREATED,
                                ActorType.USER, user.getId(), null,
                                complaint.getStatus().name(), "", null, null,
                                loc.getLatitude(), loc.getLongitude());

                         complaintRepository.save(complaint);
                return new ComplaintRaiseResponseDTO(
                                complaint.getComplaintId(),
                                department == null ? -1 : department.getId(),
                                department == null ? "TBD" : department.getName(),
                                complaint.getSeverity(),
                                complaint.getStatus(),
                                complaint.getCreatedAt());
        }

        public DuplicateCheckResponse precheckDuplicate(
                        ComplaintRaiseRequest request,
                        UserPrincipal principal) {

                Location loc = request.location();
                Point point = GeoUtils.toPoint(geometryFactory, loc.getLatitude(), loc.getLongitude());

                District district = districtRepository.findByName(loc.getDistrict()).orElseThrow();
                Block block = blockRepository.findByName(loc.getBlock()).orElseThrow();

                // var mlResponse = mlService.validateAndRouteImage(imageFile, request.description());
                
                // double confidence = mlResponse.confidence();
                
                // boolean mlUnknown = false;
                // if(confidence > 3.5 && confidence < 6.5){
                //         mlUnknown = true;
                // }

                // if("Invalid Grievance".equals(mlResponse.prediction_label())){
                //         throw new RuntimeException("Image is invalid");
                // }

                // var deptsWithConfidence = mlResponse.department_confidence_scores();
                // String deptName = "";
                // double mlScore = 0.0;
                // for(var depts : deptsWithConfidence.entrySet()){
                //         if(mlScore <= depts.getValue()){
                //                 mlScore = depts.getValue();
                //                 deptName = depts.getKey();
                //         }
                // }
                
                // Department department = mlUnknown ? null
                //                 : departmentRepository.findByNameAndBlockId(deptName, block.getId()).orElseThrow();

                List<Complaint> cluster = complaintRepository.findPossibleMergeComplaints(
                                request.category().name(),
                                request.subcategory().name(),
                                district.getId(),
                                block.getId(),
                                point.getX(),
                                point.getY(),
                                20);

                if (cluster.isEmpty()) {
                        return new DuplicateCheckResponse("NO_DUPLICATE", null, List.of());
                }

                // ✅ LUCENE TOP-3
                List<LuceneMatchResult> ranked = luceneService.searchSimilar(request.description(), 3);

                List<SimilarComplaintDTO> matches = new ArrayList<>();

                for (LuceneMatchResult r : ranked) {
                        cluster.stream()
                                        .filter(c -> c.getComplaintId().equals(r.complaintId()))
                                        .findFirst()
                                        .ifPresent(c -> matches.add(
                                                        new SimilarComplaintDTO(
                                                                        c.getComplaintId(),
                                                                        c.getDescription(),
                                                                        c.getStatus())));
                }

                if (matches.isEmpty()) {
                        return new DuplicateCheckResponse("NO_DUPLICATE", null, List.of());
                }

                double bestScore = ranked.get(0).score();

                if (bestScore < 0.8) {
                        return new DuplicateCheckResponse("NO_DUPLICATE", bestScore, List.of());
                }

                return new DuplicateCheckResponse("POSSIBLE_DUPLICATE", bestScore, matches);
        }

        @Transactional
        public void joinExistingComplaint(
                        UserPrincipal principal,
                        ComplaintRaiseRequest request,
                        MultipartFile imageFile) throws IOException {

                Users user = usersRepository.findByMobileNumber(principal.getUsername())
                                .orElseThrow(() -> new UserNotFoundException("User not found"));

                Complaint root = complaintRepository.findByComplaintId(request.representativeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

                // ✅ increment root merge count
                root.incrementMergeCount();
                complaintRepository.save(root); // ✅ REQUIRED

                Location loc = request.location();
                District district = districtRepository.findByName(loc.getDistrict()).orElseThrow();
                Block block = blockRepository.findByName(loc.getBlock()).orElseThrow();

                var mlResponse = mlService.validateAndRouteImage(imageFile, request.description());
                
                double confidence = mlResponse.confidence();
                
                boolean mlUnknown = false;
                if(confidence > 3.5 && confidence < 6.5){
                        mlUnknown = true;
                }

                if("Invalid Grievance".equals(mlResponse.prediction_label())){
                        throw new RuntimeException("Image is invalid");
                }

                var deptsWithConfidence = mlResponse.department_confidence_scores();
                String deptName = "";
                double mlScore = 0.0;
                for(var depts : deptsWithConfidence.entrySet()){
                        if(mlScore <= depts.getValue()){
                                mlScore = depts.getValue();
                                deptName = depts.getKey();
                        }
                }
                
                Department department = mlUnknown ? null
                                : departmentRepository.findByNameAndBlockId(deptName, block.getId()).orElseThrow();

                String complaintId = complaintIdGenerator.generateComplaintId(loc);
                Point point = GeoUtils.toPoint(geometryFactory, loc.getLatitude(), loc.getLongitude());
                String imageUrl = s3Service.uploadFile(imageFile, user.getId());

                // ✅ create duplicate complaint linked to root
                Complaint complaint = Complaint.builder()
                                .complaintId(complaintId)
                                .description(request.description())
                                .severity(IssueSeverity.MEDIUM)
                                .locationPoint(point)
                                .imageUrl(imageUrl)
                                .category(request.category())
                                .subCategory(request.subcategory())
                                .status(root.getStatus())
                                .raisedBy(user)
                                .district(district)
                                .block(block)
                                .department(department)
                                .representativeId(request.representativeId()) // ✅ LINK
                                .mergeCount(0)
                                .build();

                // ✅ SAVE DUPLICATE COMPLAINT (THIS WAS MISSING)
                complaintRepository.save(complaint);

                // ✅ INDEX DUPLICATE FOR FUTURE PRECHECKS
                luceneService.indexComplaint(complaint);

                notificationService.notifyDepartmentOfficer(
                                root.getComplaintId(),
                                root.getDepartment().getId(),
                                NotificationType.COMPLAINT_JOINED);

                auditService.log(
                                root.getId(), null, ActionType.JOINED,
                                ActorType.USER, user.getId(), null,
                                root.getStatus().name(), "", null, null,
                                root.getLocationPoint().getY(),
                                root.getLocationPoint().getX());
        }

        public Page<ComplaintSummaryDTO> getAllComplaints(
                        UserPrincipal principal,
                        Pageable page,
                        IssueSeverity severity,
                        IssueStatus status,
                        Date from,
                        Date to) {

                Users user = usersRepository.findByMobileNumber(principal.getUsername())
                                .orElseThrow(() -> new UserNotFoundException("User not found"));

                Specification<Complaint> spec = Specification.unrestricted();

                spec = spec.and(ComplaintSpecification.hasRaisedBy(user))
                                .and(ComplaintSpecification.hasSeverity(severity))
                                .and(ComplaintSpecification.hasStatus(status))
                                .and(ComplaintSpecification.hasDate(from, to));

                return complaintRepository.findAll(spec, page)
                                .map(c -> ComplaintSummaryDTO.builder()
                                                .complaintId(c.getComplaintId())
                                                .status(c.getStatus())
                                                .severity(c.getSeverity())
                                                .location(ComplaintService.convertToLocation(c))
                                                .supportCount(communityInteractionService.getSupportCount(c))
                                                .commentCount(communityInteractionService.getCommentCount(c))
                                                .createdAt(c.getCreatedAt())
                                                .build());
        }

        // ---------------------------------------------------------------------------
        // GET SINGLE COMPLAINT DETAIL (USER)
        // ---------------------------------------------------------------------------
        public ComplaintDetailDTO getComplaintDetail(UserPrincipal principal, String complaintId) {

                Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found"));

                if (!complaint.getRaisedBy().getId().equals(principal.getUser().getId())) {
                        throw new AccessDeniedException("You do not own this complaint");
                }

                Optional<ComplaintAudio> audioOpt = audioRepository.findByComplaintId(complaint.getId());

                // Fetch sub-complaints if they exist
                List<UserSubComplaintDTO> subComplaintDTOs = new ArrayList<>();
                List<SubComplaint> subComplaints = subComplaintRepository.findByParentComplaintId(complaint.getId());

                for (SubComplaint subComplaint : subComplaints) {
                        List<UserSubComplaintDTO.TargetDepartmentInfo> targetDeptInfos = new ArrayList<>();

                        for (SubComplaintAssignment assignment : subComplaint.getAssignments()) {
                                UserSubComplaintDTO.TargetDepartmentInfo targetInfo = UserSubComplaintDTO.TargetDepartmentInfo
                                                .builder()
                                                .targetDepartmentName(assignment.getTargetDepartment().getName())
                                                .status(assignment.getStatus())
                                                .assignedAt(assignment.getCreatedAt())
                                                .build();

                                targetDeptInfos.add(targetInfo);
                        }

                        UserSubComplaintDTO subComplaintDTO = UserSubComplaintDTO.builder()
                                        .subComplaintId(subComplaint.getSubComplaintId())
                                        .originDepartmentName(subComplaint.getOriginDepartment().getName())
                                        .createdAt(subComplaint.getCreatedAt())
                                        .targetDepartments(targetDeptInfos)
                                        .build();

                        subComplaintDTOs.add(subComplaintDTO);
                }

                return ComplaintDetailDTO.builder()
                                .complaintId(complaint.getComplaintId())
                                .description(complaint.getDescription())
                                .status(complaint.getStatus())
                                .severity(complaint.getSeverity())
                                .audioUrl(audioOpt.map(ComplaintAudio::getAudioUrl).orElse(null))
                                .location(ComplaintService.convertToLocation(complaint))
                                .imageUrl(complaint.getImageUrl())
                                .createdAt(complaint.getCreatedAt())
                                .assignedAt(complaint.getAssignedAt())
                                .resolvedAt(complaint.getResolvedAt())
                                .solutionNote(
                                                complaint.getStatus() == IssueStatus.RESOLVED
                                                                ? complaint.getSolutionNote()
                                                                : null)
                                .solutionImageUrl(
                                                complaint.getStatus() == IssueStatus.RESOLVED
                                                                ? complaint.getSolutionImageUrl()
                                                                : null)
                                .communityDetail(communityInteractionService.getDetail(complaint))
                                .subComplaints(subComplaintDTOs)
                                .build();
        }

        // ---------------------------------------------------------------------------
        // STATISTICS FOR USER DASHBOARD
        // ---------------------------------------------------------------------------
        public ComplaintStatisticsDTO getUserStatistics(
                        UserPrincipal principal, Date from, Date to) {

                Users user = usersRepository.findByMobileNumber(principal.getUsername())
                                .orElseThrow(() -> new UserNotFoundException("User not found"));

                Specification<Complaint> spec = Specification.unrestricted();
                spec = spec.and(ComplaintSpecification.hasRaisedBy(user))
                                .and(ComplaintSpecification.hasDate(from, to));

                long total = complaintRepository.count(spec);
                long open = complaintRepository.count(spec.and(ComplaintSpecification.hasStatus(IssueStatus.OPEN)));
                long assigned = complaintRepository
                                .count(spec.and(ComplaintSpecification.hasStatus(IssueStatus.ASSIGNED)));
                long resolved = complaintRepository
                                .count(spec.and(ComplaintSpecification.hasStatus(IssueStatus.RESOLVED)));
                long closed = complaintRepository.count(spec.and(ComplaintSpecification.hasStatus(IssueStatus.CLOSED)));

                return ComplaintStatisticsDTO.builder()
                                .totalComplaints(total)
                                .openCount(open)
                                .assignedCount(assigned)
                                .resolvedCount(resolved)
                                .closedCount(closed)
                                .build();
        }

        private void validateCategory(Category c, SubCategory s) {
                if (!s.getCategory().equals(c)) {
                        throw new IllegalArgumentException("Invalid subcategory for category");
                }
        }

        private Point createPoint(double lat, double lon) {
                try {
                        return GeoUtils.toPoint(geometryFactory, lat, lon);
                } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid coordinates");
                }
        }

        private void handleAudioUpload(MultipartFile audioFile, Complaint complaint, Users user) throws IOException {
                if (audioFile == null)
                        return;

                String audioUrl = s3Service.uploadAudio(audioFile, user.getId());
                ComplaintAudio audio = ComplaintAudio.builder()
                                .complaint(complaint)
                                .audioUrl(audioUrl)
                                .build();

                audioRepository.save(audio);
        }
}
