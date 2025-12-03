package com.visioners.civic.subcomplaint.service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.visioners.civic.aws.S3Service;
import com.visioners.civic.complaint.model.ActionType;
import com.visioners.civic.complaint.model.ActorType;
import com.visioners.civic.complaint.service.ComplaintAuditService;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import com.visioners.civic.subcomplaint.dto.RejectSubComplaintAssignmentRequest;
import com.visioners.civic.subcomplaint.dto.ResolveSubComplaintAssignmentRequest;
import com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail;
import com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentSummary;
import com.visioners.civic.subcomplaint.entity.SubComplaint;
import com.visioners.civic.subcomplaint.entity.SubComplaintAssignment;
import com.visioners.civic.subcomplaint.model.SubComplaintStatus;
import com.visioners.civic.subcomplaint.repository.SubComplaintAssignmentRepository;
import com.visioners.civic.subcomplaint.repository.SubComplaintRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubComplaintWorkerService {

    private final SubComplaintAssignmentRepository assignmentRepository;
    private final SubComplaintRepository subComplaintRepository;
    private final StaffRepository staffRepository;
    private final S3Service s3Service;
    private final ComplaintAuditService auditService;

    /**
     * Get all sub-complaint assignments for a worker
     * @param workerId - ID of the worker
     * @return List of assignment summaries
     */
    @Transactional(readOnly = true)
    public List<SubComplaintAssignmentSummary> getWorkerAssignments(Long workerId) {
        log.info("Fetching sub-complaint assignments for worker ID: {}", workerId);
        
        Staff worker = staffRepository.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found with ID: " + workerId));
        
        List<SubComplaintAssignment> assignments = assignmentRepository
                .findByAssignedToOrderByAssignedAtDesc(worker);
        
        return assignments.stream()
                .map(this::buildAssignmentSummary)
                .collect(Collectors.toList());
    }

    /**
     * Get detailed view of a specific assignment by sub-complaint ID
     * @param subComplaintId - Sub-complaint string ID
     * @param workerId - ID of the worker
     * @return Assignment detail
     */
    @Transactional(readOnly = true)
    public SubComplaintAssignmentDetail getAssignmentDetailBySubComplaintId(String subComplaintId, Long workerId) {
        log.info("Fetching assignment detail for sub-complaint ID: {} by worker ID: {}", subComplaintId, workerId);
        
        List<SubComplaintAssignment> assignments = assignmentRepository.findBySubComplaintStringId(subComplaintId);
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignment found for sub-complaint ID: " + subComplaintId);
        }
        
        // Find the assignment for this worker
        SubComplaintAssignment assignment = assignments.stream()
                .filter(a -> a.getAssignedTo() != null && a.getAssignedTo().getId().equals(workerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Assignment not assigned to this worker"));
        
        return buildAssignmentDetail(assignment);
    }

    /**
     * Get all assignments for a worker by parent complaint ID
     * Only workers from the origin department (department that created the sub-complaint) can access
     * @param parentComplaintId - Parent complaint string ID
     * @param workerId - ID of the worker
     * @return List of assignment details
     */
    @Transactional(readOnly = true)
    public List<SubComplaintAssignmentDetail> getAssignmentsByParentComplaintId(String parentComplaintId, Long workerId) {
        log.info("Fetching assignments for parent complaint ID: {} by worker ID: {}", parentComplaintId, workerId);
        
        Staff worker = staffRepository.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found with ID: " + workerId));
        
        if (worker.getDepartment() == null) {
            throw new IllegalStateException("Worker does not have a department assigned");
        }
        
        // Get all sub-complaints for this parent
        List<SubComplaint> subComplaints = subComplaintRepository.findByParentComplaintComplaintId(parentComplaintId);
        
        if (subComplaints.isEmpty()) {
            throw new IllegalArgumentException("No sub-complaints found for parent complaint ID: " + parentComplaintId);
        }
        
        // Verify worker belongs to the origin department of at least one sub-complaint
        boolean isFromOriginDepartment = subComplaints.stream()
                .anyMatch(sc -> sc.getOriginDepartment() != null && 
                               sc.getOriginDepartment().getId().equals(worker.getDepartment().getId()));
        
        if (!isFromOriginDepartment) {
            throw new IllegalArgumentException(
                    "Access denied: Only workers from the origin department can view sub-complaints for this parent complaint");
        }
        
        // Get all assignments for this worker across all sub-complaints
        List<SubComplaintAssignmentDetail> assignments = subComplaints.stream()
                .flatMap(sc -> sc.getAssignments().stream())
                .filter(a -> a.getAssignedTo() != null && a.getAssignedTo().getId().equals(workerId))
                .map(this::buildAssignmentDetail)
                .collect(Collectors.toList());
        
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignments found for this worker under parent complaint: " + parentComplaintId);
        }
        
        return assignments;
    }

    /**
     * Get detailed view of a specific assignment (deprecated - use getAssignmentDetailBySubComplaintId)
     * @param assignmentId - ID of the assignment
     * @param workerId - ID of the worker requesting (for authorization)
     * @return Assignment details
     */
    @Deprecated
    @Transactional(readOnly = true)
    public SubComplaintAssignmentDetail getAssignmentDetail(Long assignmentId, Long workerId) {
        log.info("Fetching assignment detail for ID: {} by worker ID: {}", assignmentId, workerId);
        
        SubComplaintAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assignment not found with ID: " + assignmentId));
        
        // Verify worker is assigned to this
        if (assignment.getAssignedTo() == null || !assignment.getAssignedTo().getId().equals(workerId)) {
            throw new IllegalArgumentException("Assignment not assigned to this worker");
        }
        
        return buildAssignmentDetail(assignment);
    }

    /**
     * Worker resolves a sub-complaint assignment with solution image and coordinates
     * @param request - Resolution details (note, lat, lon)
     * @param imageFile - Solution image
     * @param workerId - ID of the worker resolving
     * @return Updated assignment detail
     */
    @Transactional
    public SubComplaintAssignmentDetail resolveAssignment(
            ResolveSubComplaintAssignmentRequest request,
            MultipartFile imageFile,
            Long workerId) throws IOException {
        
        log.info("Worker ID: {} resolving sub-complaint ID: {}", workerId, request.getSubComplaintId());
        
        List<SubComplaintAssignment> assignments = assignmentRepository.findBySubComplaintStringId(request.getSubComplaintId());
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignment found for sub-complaint ID: " + request.getSubComplaintId());
        }
        
        Staff worker = staffRepository.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found with ID: " + workerId));
        
        // Find the assignment that matches this worker
        SubComplaintAssignment assignment = assignments.stream()
                .filter(a -> a.getAssignedTo() != null && a.getAssignedTo().getId().equals(workerId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Assignment not assigned to this worker"));

        
        // Verify status is IN_PROGRESS
        if (assignment.getStatus() != SubComplaintStatus.IN_PROGRESS) {
            throw new IllegalStateException("Assignment must be in IN_PROGRESS status to resolve");
        }
        
        // Upload solution image to S3
        String imageUrl = s3Service.uploadFile(imageFile, worker.getUser().getId());
        
        // Update assignment with resolution
        assignment.setResolutionNote(request.getResolutionNote());
        assignment.setSolutionImageUrl(imageUrl);
        assignment.setSolutionLat(request.getLat());
        assignment.setSolutionLon(request.getLon());
        assignment.setStatus(SubComplaintStatus.RESOLVED);
        assignment.setResolvedAt(Instant.now());
        
        assignmentRepository.save(assignment);
        
        // Check if all assignments for this sub-complaint are resolved
        SubComplaint subComplaint = assignment.getSubComplaint();
        updateSubComplaintStatus(subComplaint);
        
        // Log to complaint_cycle
        auditService.log(
                subComplaint.getParentComplaint().getId(),
                null,
                ActionType.SUB_COMPLAINT_RESOLVED,
                ActorType.WORKER,
                worker.getId(),
                null,
                null,
                String.format("Assignment resolved by %s from %s department. Note: %s",
                        worker.getUser().getUsername(),
                        worker.getDepartment().getName(),
                        request.getResolutionNote()),
                imageUrl,
                null,
                request.getLat(),
                request.getLon()
        );
        
        log.info("Successfully resolved sub-complaint ID: {}", request.getSubComplaintId());
        
        return buildAssignmentDetail(assignment);
    }

    /**
     * Officer approves a resolved assignment
     * @param assignmentId - ID of the assignment
     * @param officerId - ID of the officer approving
     * @return Updated assignment detail
     */
    @Transactional
    public SubComplaintAssignmentDetail approveAssignment(String subComplaintId, Long officerId) {
        log.info("Officer ID: {} approving sub-complaint ID: {}", officerId, subComplaintId);
        
        List<SubComplaintAssignment> assignments = assignmentRepository.findBySubComplaintStringId(subComplaintId);
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignment found for sub-complaint ID: " + subComplaintId);
        }
        
        Staff officer = staffRepository.findById(officerId)
                .orElseThrow(() -> new IllegalArgumentException("Officer not found with ID: " + officerId));
        
        // Find the assignment that matches the officer's department
        SubComplaintAssignment assignment = assignments.stream()
                .filter(a -> a.getTargetDepartment() != null && 
                             officer.getDepartment() != null && 
                             a.getTargetDepartment().getId().equals(officer.getDepartment().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only officers from the target department can approve this assignment. No assignment found for your department."));
        
        // Verify assignment is resolved
        if (assignment.getStatus() != SubComplaintStatus.RESOLVED) {
            throw new IllegalStateException("Assignment must be in RESOLVED status to approve");
        }
        
        // Update to CLOSED
        assignment.setStatus(SubComplaintStatus.CLOSED);
        assignmentRepository.save(assignment);
        
        // Check if all assignments are closed to close sub-complaint
        SubComplaint subComplaint = assignment.getSubComplaint();
        updateSubComplaintStatus(subComplaint);
        
        // Log to complaint_cycle
        auditService.log(
                subComplaint.getParentComplaint().getId(),
                null,
                ActionType.SUB_COMPLAINT_CLOSED,
                ActorType.OFFICER,
                officer.getId(),
                null,
                null,
                String.format("Assignment approved and closed for %s department",
                        assignment.getTargetDepartment().getName()),
                null,
                null,
                null,
                null
        );
        
        log.info("Successfully approved sub-complaint ID: {}", subComplaintId);
        
        return buildAssignmentDetail(assignment);
    }

    /**
     * Officer rejects a resolved assignment
     * @param request - Rejection details with note
     * @param officerId - ID of the officer rejecting
     * @return Updated assignment detail
     */
    @Transactional
    public SubComplaintAssignmentDetail rejectAssignment(
            RejectSubComplaintAssignmentRequest request,
            Long officerId) {
        
        log.info("Officer ID: {} rejecting sub-complaint ID: {}", officerId, request.getSubComplaintId());
        
        List<SubComplaintAssignment> assignments = assignmentRepository.findBySubComplaintStringId(request.getSubComplaintId());
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignment found for sub-complaint ID: " + request.getSubComplaintId());
        }
        
        Staff officer = staffRepository.findById(officerId)
                .orElseThrow(() -> new IllegalArgumentException("Officer not found with ID: " + officerId));
        
        // Find the assignment that matches the officer's department
        SubComplaintAssignment assignment = assignments.stream()
                .filter(a -> a.getTargetDepartment() != null && 
                             officer.getDepartment() != null && 
                             a.getTargetDepartment().getId().equals(officer.getDepartment().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only officers from the target department can reject this assignment. No assignment found for your department."));
        
        // Verify assignment is resolved
        if (assignment.getStatus() != SubComplaintStatus.RESOLVED) {
            throw new IllegalStateException("Assignment must be in RESOLVED status to reject");
        }
        
        // Reset to IN_PROGRESS with rejection note
        assignment.setStatus(SubComplaintStatus.IN_PROGRESS);
        assignment.setResolutionNote(request.getRejectionNote());
        assignment.setSolutionImageUrl(null);
        assignment.setSolutionLat(null);
        assignment.setSolutionLon(null);
        assignment.setResolvedAt(null);
        
        assignmentRepository.save(assignment);
        
        // Update sub-complaint status
        SubComplaint subComplaint = assignment.getSubComplaint();
        updateSubComplaintStatus(subComplaint);
        
        // Log to complaint_cycle
        auditService.log(
                subComplaint.getParentComplaint().getId(),
                null,
                ActionType.SUB_COMPLAINT_ASSIGNED, // Back to assigned state
                ActorType.OFFICER,
                officer.getId(),
                null,
                null,
                String.format("Assignment rejected for %s department. Rejection note: %s",
                        assignment.getTargetDepartment().getName(),
                        request.getRejectionNote()),
                null,
                null,
                null,
                null
        );
        
        log.info("Successfully rejected sub-complaint ID: {}", request.getSubComplaintId());
        
        return buildAssignmentDetail(assignment);
    }

    /**
     * Update sub-complaint status based on all assignments status
     */
    private void updateSubComplaintStatus(SubComplaint subComplaint) {
        List<SubComplaintAssignment> allAssignments = subComplaint.getAssignments();
        
        boolean allResolved = allAssignments.stream()
                .allMatch(a -> a.getStatus() == SubComplaintStatus.RESOLVED || 
                               a.getStatus() == SubComplaintStatus.CLOSED);
        
        boolean allClosed = allAssignments.stream()
                .allMatch(a -> a.getStatus() == SubComplaintStatus.CLOSED);
        
        boolean anyInProgress = allAssignments.stream()
                .anyMatch(a -> a.getStatus() == SubComplaintStatus.IN_PROGRESS);
        
        if (allClosed) {
            subComplaint.setStatus(SubComplaintStatus.CLOSED);
        } else if (allResolved) {
            subComplaint.setStatus(SubComplaintStatus.RESOLVED);
        } else if (anyInProgress) {
            subComplaint.setStatus(SubComplaintStatus.IN_PROGRESS);
        } else {
            subComplaint.setStatus(SubComplaintStatus.OPEN);
        }
        
        subComplaintRepository.save(subComplaint);
    }

    /**
     * Build assignment summary DTO
     */
    private SubComplaintAssignmentSummary buildAssignmentSummary(SubComplaintAssignment assignment) {
        return SubComplaintAssignmentSummary.builder()
                .assignmentId(assignment.getId())
                .subComplaintId(assignment.getSubComplaint().getSubComplaintId())
                .parentComplaintId(assignment.getSubComplaint().getParentComplaint().getComplaintId())
                .originDepartmentName(assignment.getSubComplaint().getOriginDepartment().getName())
                .targetDepartmentName(assignment.getTargetDepartment().getName())
                .note(assignment.getNote())
                .status(assignment.getStatus())
                .assignedByName(assignment.getAssignedBy() != null 
                        ? assignment.getAssignedBy().getUser().getUsername() 
                        : null)
                .assignedAt(assignment.getAssignedAt())
                .createdAt(assignment.getCreatedAt())
                .parentCategory(assignment.getSubComplaint().getParentComplaint().getCategory().name())
                .parentSubCategory(assignment.getSubComplaint().getParentComplaint().getSubCategory().name())
                .parentDescription(assignment.getSubComplaint().getParentComplaint().getDescription())
                .parentLat(assignment.getSubComplaint().getParentComplaint().getLocationPoint() != null 
                        ? assignment.getSubComplaint().getParentComplaint().getLocationPoint().getY() 
                        : null)
                .parentLon(assignment.getSubComplaint().getParentComplaint().getLocationPoint() != null 
                        ? assignment.getSubComplaint().getParentComplaint().getLocationPoint().getX() 
                        : null)
                .build();
    }

    /**
     * Build assignment detail DTO
     */
    private SubComplaintAssignmentDetail buildAssignmentDetail(SubComplaintAssignment assignment) {
        // Include solution image URL only when status is RESOLVED or CLOSED
        String solutionUrl = null;
        SubComplaintStatus status = assignment.getStatus();
        if (status == SubComplaintStatus.RESOLVED || status == SubComplaintStatus.CLOSED) {
            solutionUrl = assignment.getSolutionImageUrl();
        }
        
        return SubComplaintAssignmentDetail.builder()
                .assignmentId(assignment.getId())
                .subComplaintId(assignment.getSubComplaint().getSubComplaintId())
                .parentComplaintId(assignment.getSubComplaint().getParentComplaint().getComplaintId())
                .originDepartmentName(assignment.getSubComplaint().getOriginDepartment().getName())
                .targetDepartmentId(assignment.getTargetDepartment().getId())
                .targetDepartmentName(assignment.getTargetDepartment().getName())
                .note(assignment.getNote())
                .status(assignment.getStatus())
                .assignedToStaffId(assignment.getAssignedTo() != null ? assignment.getAssignedTo().getId() : null)
                .assignedToStaffName(assignment.getAssignedTo() != null 
                        ? assignment.getAssignedTo().getUser().getUsername() 
                        : null)
                .assignedByStaffId(assignment.getAssignedBy() != null ? assignment.getAssignedBy().getId() : null)
                .assignedByStaffName(assignment.getAssignedBy() != null 
                        ? assignment.getAssignedBy().getUser().getUsername() 
                        : null)
                .assignedAt(assignment.getAssignedAt())
                .imageUrl(assignment.getImageUrl())
                .resolutionNote(assignment.getResolutionNote())
                .solutionImageUrl(solutionUrl)
                .solutionLat(assignment.getSolutionLat())
                .solutionLon(assignment.getSolutionLon())
                .resolvedAt(assignment.getResolvedAt())
                .createdAt(assignment.getCreatedAt())
                .updatedAt(assignment.getUpdatedAt())
                .parentCategory(assignment.getSubComplaint().getParentComplaint().getCategory().name())
                .parentSubCategory(assignment.getSubComplaint().getParentComplaint().getSubCategory().name())
                .parentDescription(assignment.getSubComplaint().getParentComplaint().getDescription())
                .parentImageUrl(assignment.getSubComplaint().getParentComplaint().getImageUrl())
                .parentStatus(assignment.getSubComplaint().getParentComplaint().getStatus().name())
                .parentLat(assignment.getSubComplaint().getParentComplaint().getLocationPoint() != null 
                        ? assignment.getSubComplaint().getParentComplaint().getLocationPoint().getY() 
                        : null)
                .parentLon(assignment.getSubComplaint().getParentComplaint().getLocationPoint() != null 
                        ? assignment.getSubComplaint().getParentComplaint().getLocationPoint().getX() 
                        : null)
                .build();
    }
}
