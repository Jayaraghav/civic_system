package com.visioners.civic.textcomplaint.service;

import java.io.IOException;
import java.time.Instant;

import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.complaint.entity.Block;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.entity.Department;
import com.visioners.civic.complaint.entity.District;
import com.visioners.civic.complaint.model.Category;
import com.visioners.civic.complaint.model.IssueSeverity;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.model.SubCategory;
import com.visioners.civic.complaint.repository.BlockRepository;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.complaint.repository.DepartmentRepository;
import com.visioners.civic.complaint.repository.DistrictRepository;
import com.visioners.civic.complaint.service.ComplaintAuditService;
import com.visioners.civic.complaint.service.LuceneComplaintIndexService;
import com.visioners.civic.exception.UserNotFoundException;
import com.visioners.civic.ml.MLService;
import com.visioners.civic.notification.ComplaintNotificationService;
import com.visioners.civic.textcomplaint.dto.TextComplaintRequest;
import com.visioners.civic.textcomplaint.dto.TextComplaintResponse;
import com.visioners.civic.user.entity.Users;
import com.visioners.civic.user.repository.UsersRepository;
import com.visioners.civic.util.ComplaintIdGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TextComplaintService {

    private final ComplaintRepository complaintRepository;
    private final DistrictRepository districtRepository;
    private final BlockRepository blockRepository;
    private final DepartmentRepository departmentRepository;
    private final UsersRepository usersRepository;
    private final GeometryFactory geometryFactory;
    private final ComplaintIdGenerator complaintIdGenerator;
    private final ComplaintNotificationService notificationService;
    private final ComplaintAuditService auditService;
    private final MLService mlService;
    private final LuceneComplaintIndexService luceneService;

    @Transactional
    public TextComplaintResponse raiseTextComplaint(TextComplaintRequest request, UserPrincipal principal) throws IOException {
        
        // 1️⃣ USER VALIDATION
        Users user = usersRepository.findByMobileNumber(principal.getUsername())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // 2️⃣ PARSE LOCATION - Use user-provided coordinates and location details
        Double latitude = request.latitude();
        Double longitude = request.longitude();
        Point point = createPoint(latitude, longitude);

        // Find district and block from request
        District district = districtRepository.findByName(request.district())
                .orElseThrow(() -> new IllegalArgumentException("District not found: " + request.district()));
        Block block = blockRepository.findByDistrictId(district.getId()).stream()
                .filter(b -> b.getName().equals(request.block()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Block not found: " + request.block() + " in district: " + request.district()));

        // 3️⃣ ML DEPARTMENT PREDICTION
        var mlResponse = mlService.validateAndRouteImage(null, request.description());
                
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
                
        // 4️⃣ GENERATE COMPLAINT ID
        com.visioners.civic.complaint.model.Location location = com.visioners.civic.complaint.model.Location.builder()
                .latitude(latitude)
                .longitude(longitude)
                .district(district.getName())
                .block(block.getName())
                .state("Jharkhand") // Default state since District entity doesn't have state field
                .build();
        String complaintId = complaintIdGenerator.generateComplaintId(location);

        // 5️⃣ CREATE ENTITY - For text complaints, no image is required, set as null
        String imageUrl = null;

        Complaint complaint = Complaint.builder()
                .complaintId(complaintId)
                .description(request.description())
                .severity(IssueSeverity.MEDIUM)
                .locationPoint(point)
                .imageUrl(imageUrl)
                .category(request.category() != null ? request.category() : Category.PUBLIC_SAFETY) // Default category
                .subCategory(request.subcategory() != null ? request.subcategory() : getDefaultSubCategory(request.category()))
                .status(mlUnknown ? IssueStatus.PENDING : IssueStatus.OPEN)
                .raisedBy(user)
                .district(district)
                .block(block)
                .department(department)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        // 6️⃣ SAVE COMPLAINT
        complaint = complaintRepository.save(complaint);

        // 7️⃣ AUDIT LOGGING
        try {
            auditService.log(
                complaint.getId(),
                1, // First cycle
                com.visioners.civic.complaint.model.ActionType.CREATED,
                com.visioners.civic.complaint.model.ActorType.USER,
                user.getId(),
                null, // No old status
                complaint.getStatus().toString(),
                "Text complaint raised by user",
                null, // No solution image
                imageUrl, // Image URL (null for text complaints)
                latitude,
                longitude
            );
        } catch (Exception e) {
            // Log but don't fail the transaction
        }

        // 8️⃣ NOTIFICATIONS & WEBSOCKET
        log.info("Sending WebSocket notifications for text complaint: {}", complaint.getComplaintId());
        try {
            if (department != null) {
                log.info("Sending WebSocket notification to department {} for complaint {}", department.getId(), complaint.getComplaintId());
                // Send WebSocket notification to department
                notificationService.notifyDepartmentOfficer(
                    complaint.getComplaintId(), 
                    department.getId(), 
                    com.visioners.civic.complaint.model.NotificationType.NEW_COMPLAINT
                );
                log.info("Successfully sent WebSocket notification to department {}", department.getId());
            } else {
                log.info("Sending WebSocket notification to block admin {} for complaint {}", block.getId(), complaint.getComplaintId());
                // Send WebSocket notification to block admin for routing
                notificationService.notifyBlockAdmin(
                    complaint.getComplaintId(), 
                    block.getId(), 
                    com.visioners.civic.complaint.model.NotificationType.FOR_ROUTING
                );
                log.info("Successfully sent WebSocket notification to block admin {}", block.getId());
            }
        } catch (Exception e) {
            log.error("Error sending WebSocket notification for complaint {}: {}", complaint.getComplaintId(), e.getMessage(), e);
        }

        // 9️⃣ COMMUNITY INTERACTION SETUP
        // Text complaints are automatically available for community interaction

        // 🔟 SEARCH INDEX
        try {
            luceneService.indexComplaint(complaint);
        } catch (Exception e) {
            // Log but don't fail the transaction
        }

        return new TextComplaintResponse(
                complaint.getComplaintId(),
                complaint.getDescription(),
                complaint.getBlock().getName(),
                complaint.getDistrict().getName(),
                complaint.getStatus(),
                complaint.getCreatedAt(),
                "Text complaint successfully raised and being processed"
        );
    }

    private Point createPoint(Double latitude, Double longitude) {
        return geometryFactory.createPoint(new org.locationtech.jts.geom.Coordinate(longitude, latitude));
    }

    private SubCategory getDefaultSubCategory(Category category) {
        if (category == null) {
            return SubCategory.PUBLIC_SAFETY_OTHERS;
        }
        
        return switch (category) {
            case ROADS -> SubCategory.ROADS_OTHERS;
            case STREET_LIGHTS -> SubCategory.STREET_LIGHTS_OTHERS;
            case GARBAGE -> SubCategory.GARBAGE_OTHERS;
            case WATER_SUPPLY -> SubCategory.WATER_SUPPLY_OTHERS;
            case DRAINAGE -> SubCategory.DRAINAGE_OTHERS;
            case PUBLIC_SAFETY -> SubCategory.PUBLIC_SAFETY_OTHERS;
            case PARKS_PUBLIC_SPACES -> SubCategory.PARKS_PUBLIC_SPACES_OTHERS;
            case POLLUTION -> SubCategory.POLLUTION_OTHERS;
            default -> SubCategory.PUBLIC_SAFETY_OTHERS;
        };
    }
}