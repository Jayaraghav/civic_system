package com.visioners.civic.complaint.service;

import org.springframework.stereotype.Service;

import com.visioners.civic.community.service.CommunityInteractionService;
import com.visioners.civic.complaint.dto.ComplaintView;
import com.visioners.civic.complaint.dto.departmentcomplaintdtos.AssignedSubDepartmentDTO;
import com.visioners.civic.complaint.dto.departmentcomplaintdtos.ComplaintViewDTO;
import com.visioners.civic.complaint.dto.departmentcomplaintdtos.DeptComplaintsSummaryDTO;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.entity.ComplaintFeedback;
import com.visioners.civic.complaint.model.Location;
import com.visioners.civic.complaint.dto.feedback.ViewFeedbackDTO;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.exception.ComplaintNotFoundException;
import com.visioners.civic.subcomplaint.entity.SubComplaint;
import com.visioners.civic.subcomplaint.entity.SubComplaintAssignment;
import com.visioners.civic.subcomplaint.repository.SubComplaintRepository;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintFeedbackService complaintFeedbackService;
    private final CommunityInteractionService communityInteractionService;
    private final SubComplaintRepository subComplaintRepository;

    public Complaint getComplaintByComplaintId(String complaintId){
        return complaintRepository.findByComplaintId(complaintId)
            .orElseThrow(() -> new  ComplaintNotFoundException ("no complaint exists with id: " + complaintId));
    }   

    //helper methods
    public static ComplaintView getComplaintView(Complaint complaint){
        return ComplaintView.builder()
                    .complaintId(complaint.getComplaintId())
                    .raidedBy(complaint.getRaisedBy().getMobileNumber())
                    .imageUrl(complaint.getImageUrl())
                    .assignedBy(complaint.getAssignedBy().getUser().getUsername())
                    .assignedTo(complaint.getAssignedTo().getUser().getUsername())
                    .severity(complaint.getSeverity())
                    .status(complaint.getStatus())
                    .solutionImageUrl(complaint.getSolutionImageUrl())
                    .solutionNote(complaint.getSolutionNote())
                    .criticalTags(complaint.getCriticalTags())
                    .proximityScore(complaint.getProximityScore())
                    .location(convertToLocation(complaint))
                    .build();
    }

    public DeptComplaintsSummaryDTO  mapToComplaintSummaryDTO(Complaint complaint) {
        if (complaint == null) {
            return null;
        }

        return DeptComplaintsSummaryDTO.builder()
                .complaintId(complaint.getComplaintId())
                .description(complaint.getDescription())
                .severity(complaint.getSeverity() != null ? complaint.getSeverity() : null)
                .location(convertToLocation(complaint))
                .assignedBy(
                    complaint.getAssignedBy() != null 
                        ? complaint.getAssignedBy().getUser().getUsername()
                        : null
                )
                .assignedTo(
                    complaint.getAssignedTo() != null 
                        ? complaint.getAssignedTo().getUser().getUsername()
                        : null
                )
                .category(complaint.getCategory().name())
                .subCategory(complaint.getSubCategory().name())
                .imageUrl(complaint.getImageUrl())
                .createdAt(complaint.getCreatedAt())
                .assignedAt(complaint.getAssignedAt())
                .resolvedAt(complaint.getResolvedAt())
                .solutionImageUrl(complaint.getSolutionImageUrl())
                .commentCount(communityInteractionService.getCommentCount(complaint))
                .supportCount(communityInteractionService.getSupportCount(complaint))
                .mergeCount(complaint.getMergeCount())
                .criticalStatus(complaint.getCriticalTags())
                .proximityScore(complaint.getProximityScore())
                .build();
    }

    public ComplaintViewDTO mapToComplaintViewDTO(Complaint complaint) {
        if (complaint == null) {
            return null;
        }

        // -------------------------
        // 1. FEEDBACK
        // -------------------------
        ComplaintFeedback fb = complaintFeedbackService
                .getFeedbacks(complaint.getRaisedBy(), complaint)
                .orElse(null);

        ViewFeedbackDTO fbDto = fb == null ? null : new ViewFeedbackDTO(
                fb.getComment(),
                fb.getRating(),
                fb.getCreatedAt()
        );


        // -------------------------
        // 2. SUB-COMPLAINTS (NO CHANGE)
        // -------------------------
        List<AssignedSubDepartmentDTO> assignedSubDepartments = null;

        List<SubComplaint> subComplaints = subComplaintRepository
                .findByParentComplaintId(complaint.getId());

        if (!subComplaints.isEmpty()) {
            assignedSubDepartments = new ArrayList<>();

            for (SubComplaint subComplaint : subComplaints) {
                List<AssignedSubDepartmentDTO.TargetDepartmentDTO> targetDepartments = new ArrayList<>();

                for (SubComplaintAssignment assignment : subComplaint.getAssignments()) {

                    AssignedSubDepartmentDTO.WorkerDetailsDTO workerDetails = null;

                    if (assignment.getAssignedTo() != null) {
                        workerDetails = AssignedSubDepartmentDTO.WorkerDetailsDTO.builder()
                                .workerName(assignment.getAssignedTo().getUser().getUsername())
                                .assignedByName(
                                        assignment.getAssignedBy() != null
                                                ? assignment.getAssignedBy().getUser().getUsername()
                                                : null)
                                .build();
                    }

                    targetDepartments.add(
                            AssignedSubDepartmentDTO.TargetDepartmentDTO.builder()
                                    .targetDepartmentId(assignment.getTargetDepartment().getId())
                                    .targetDepartmentName(assignment.getTargetDepartment().getName())
                                    .status(assignment.getStatus())
                                    .workerDetails(workerDetails)
                                    .assignedAt(assignment.getAssignedAt())
                                    .resolvedAt(assignment.getResolvedAt())
                                    .resolutionNote(assignment.getResolutionNote())
                                    .solutionImageUrl(assignment.getSolutionImageUrl())
                                    .build()
                    );
                }

                assignedSubDepartments.add(
                        AssignedSubDepartmentDTO.builder()
                                .subComplaintId(subComplaint.getSubComplaintId())
                                .targetDepartments(targetDepartments)
                                .build()
                );
            }
        }


        // ---------------------------------------------------------------------
        // 3. MERGE-COMPLAINT LOGIC (NEW + SAFE)
        // ---------------------------------------------------------------------

        // 3.1 find representative (root)
        Complaint representative = getRootRepresentative(complaint);

        boolean isRepresentative = (complaint.getRepresentativeId() == null);

        // 3.2 fetch children only if this is representative
        List<Complaint> childList = getClusterMembers(representative);

        // Convert children to summary DTOs
        List<DeptComplaintsSummaryDTO> mergedSummaries = childList.stream()
                .map(this::mapToComplaintSummaryDTO)
                .toList();


        // ---------------------------------------------------------------------
        // 4. BUILD FINAL DTO  (everything else unchanged)
        // ---------------------------------------------------------------------
        return ComplaintViewDTO.builder()
                .complaintId(complaint.getComplaintId())
                .description(complaint.getDescription())
                .status(complaint.getStatus())
                .severity(complaint.getSeverity())
                .location(convertToLocation(complaint))
                .assignedBy(
                        complaint.getAssignedBy() != null
                                ? complaint.getAssignedBy().getUser().getUsername()
                                : null
                )
                .assignedTo(
                        complaint.getAssignedTo() != null
                                ? complaint.getAssignedTo().getUser().getUsername()
                                : null
                )
                .imageUrl(complaint.getImageUrl())
                .createdAt(complaint.getCreatedAt())
                .assignedAt(complaint.getAssignedAt())
                .resolvedAt(complaint.getResolvedAt())
                .solutionNote(complaint.getSolutionNote())
                .solutionImageUrl(complaint.getSolutionImageUrl())
                .rejectionNote(complaint.getRejectionNote())
                .feedback(fbDto)
                .category(complaint.getCategory().name())
                .subCategory(complaint.getSubCategory().name())
                .communityDetails(communityInteractionService.getDetail(complaint))
                .assignedSubDepartments(assignedSubDepartments)

                // -----------------------
                // NEW MERGE FIELDS
                // -----------------------
                .isRepresentative(isRepresentative)
                .mergeCount(representative.getMergeCount())
                .mergedComplaints(mergedSummaries)
                .criticalStatus(complaint.getCriticalTags())
                .proximityScore(complaint.getProximityScore())

                .build();
    }

    public static Location convertToLocation(Complaint complaint){

        return Location.builder()
                        .block(complaint.getBlock().getName())
                        .district(complaint.getDistrict().getName())
                            .department(complaint.getDepartment() == null ? null : complaint.getDepartment().getName())
                            .departmentId(complaint.getDepartment() == null ? null : complaint.getDepartment().getId())
                        .latitude(complaint.getLocationPoint().getY())
                        .longitude(complaint.getLocationPoint().getX())
                        .build();
    }

    public Complaint getRepresentative(Complaint c) {
        if (c.getRepresentativeId() == null) return c; // itself representative
        return complaintRepository.findByComplaintId(c.getRepresentativeId())
                .orElseThrow(() -> new ComplaintNotFoundException("Representative complaint not found"));
    }

    public Complaint getRootRepresentative(Complaint c) {
        if (c.getRepresentativeId() == null) return c;
        Complaint rep = complaintRepository.findByComplaintId(c.getRepresentativeId())
                .orElseThrow(() -> new ComplaintNotFoundException("Representative not found"));
        return getRootRepresentative(rep); // recursion flattening
    }

    public List<Complaint> getClusterMembers(Complaint rep) {
        return complaintRepository.findByRepresentativeId(rep.getComplaintId());
    }
}
