package com.visioners.civic.subcomplaint.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.entity.Department;
import com.visioners.civic.complaint.model.ActionType;
import com.visioners.civic.complaint.model.ActorType;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.complaint.repository.DepartmentRepository;
import com.visioners.civic.complaint.service.ComplaintAuditService;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import com.visioners.civic.subcomplaint.dto.CreateSubComplaintRequest;
import com.visioners.civic.subcomplaint.dto.DepartmentInfoDTO;
import com.visioners.civic.subcomplaint.dto.SubComplaintResponse;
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
public class SubComplaintService {

    private final SubComplaintRepository subComplaintRepository;
    private final SubComplaintAssignmentRepository assignmentRepository;
    private final ComplaintRepository complaintRepository;
    private final DepartmentRepository departmentRepository;
    private final StaffRepository staffRepository;
    private final ComplaintAuditService auditService;

    /**
     * Get available departments in the same block as the officer
     * Excludes the officer's own department from the list
     * @param staffId - ID of the staff member requesting help
     * @return List of departments in the same block (excluding officer's department)
     */
    @Transactional(readOnly = true)
    public List<DepartmentInfoDTO> getAvailableDepartments(Long staffId) {
        log.info("Fetching available departments for staff ID: {}", staffId);
        
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found with ID: " + staffId));
        
        if (staff.getBlock() == null) {
            throw new IllegalStateException("Staff member does not have a block assigned");
        }
        
        if (staff.getDepartment() == null) {
            throw new IllegalStateException("Staff member does not have a department assigned");
        }
        
        Long officerDepartmentId = staff.getDepartment().getId();
        log.info("Officer's department ID: {} ({}), Block: {}", 
                officerDepartmentId, staff.getDepartment().getName(), staff.getBlock().getName());
        
        // Get all departments in the same block, excluding the officer's own department
        List<Department> allDepartmentsInBlock = departmentRepository.findByBlock(staff.getBlock());
        log.info("Total departments in block: {}", allDepartmentsInBlock.size());
        
        List<Department> availableDepartments = allDepartmentsInBlock.stream()
                .filter(dept -> !dept.getId().equals(officerDepartmentId))
                .collect(Collectors.toList());
        
        log.info("Available departments (excluding officer's department): {}", availableDepartments.size());
        
        return availableDepartments.stream()
                .map(dept -> DepartmentInfoDTO.builder()
                        .departmentId(dept.getId())
                        .departmentName(dept.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Create a new sub-complaint request for help from other departments
     * @param request - Contains complaint ID and list of department assignments with notes
     * @param createdByStaffId - ID of the staff member creating the request
     * @return Created sub-complaint details
     */
    @Transactional
    public SubComplaintResponse createSubComplaint(CreateSubComplaintRequest request, Long createdByStaffId) {
        log.info("Creating sub-complaint for complaint ID: {} by staff ID: {}", 
                request.getComplaintId(), createdByStaffId);
        
        // Validate that the complaint ID is not a sub-complaint ID
        if (request.getComplaintId().contains("_SUB_COM_")) {
            throw new IllegalArgumentException(
                    "Cannot create sub-complaint from another sub-complaint. Sub-complaints can only be created from regular complaints.");
        }
        
        // Validate complaint exists using the string complaint_id
        Complaint parentComplaint = complaintRepository.findByComplaintId(request.getComplaintId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Complaint not found with ID: " + request.getComplaintId()));
        
        // Validate staff exists
        Staff createdByStaff = staffRepository.findById(createdByStaffId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Staff not found with ID: " + createdByStaffId));
        
        if (createdByStaff.getDepartment() == null) {
            throw new IllegalStateException("Staff member does not have a department assigned");
        }
        
        // Generate sub-complaint ID: {parent_complaint_id}_SUB_COM_{origin_dept_id}
        // Use the parent's string complaint_id (e.g., C09H2_SUB_COM_5)
        String subComplaintId = String.format("%s_SUB_COM_%d", 
                parentComplaint.getComplaintId(), 
                createdByStaff.getDepartment().getId());
        
        // Create sub-complaint
        SubComplaint subComplaint = SubComplaint.builder()
                .subComplaintId(subComplaintId)
                .parentComplaint(parentComplaint)
                .originDepartment(createdByStaff.getDepartment())
                .createdBy(createdByStaff)
                .status(SubComplaintStatus.OPEN)
                .generalNote(request.getGeneralNote())
                .build();
        
        // Create assignments for each target department
        for (CreateSubComplaintRequest.DepartmentAssignmentRequest assignmentReq : request.getAssignments()) {
            Department targetDepartment = departmentRepository.findById(assignmentReq.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Department not found with ID: " + assignmentReq.getDepartmentId()));
            
            // Validate that target department is NOT the same as origin department
            if (targetDepartment.getId().equals(createdByStaff.getDepartment().getId())) {
                throw new IllegalArgumentException(
                        "Cannot assign sub-complaint to your own department. Please select a different department.");
            }
            
            // Validate that target department is in the same block
            if (!targetDepartment.getBlock().getId().equals(createdByStaff.getBlock().getId())) {
                throw new IllegalArgumentException(
                        "Target department must be in the same block as the requesting department");
            }
            
            SubComplaintAssignment assignment = SubComplaintAssignment.builder()
                    .targetDepartment(targetDepartment)
                    .note(assignmentReq.getNote())
                    .status(SubComplaintStatus.OPEN)
                    .imageUrl(parentComplaint.getImageUrl())
                    .build();
            
            subComplaint.addAssignment(assignment);
        }
        
        // Save sub-complaint (cascade will save assignments)
        SubComplaint savedSubComplaint = subComplaintRepository.save(subComplaint);
        
        log.info("Created sub-complaint with ID: {} with {} assignments", 
                savedSubComplaint.getSubComplaintId(), 
                savedSubComplaint.getAssignments().size());
        
        // Log in complaint_cycle
        auditService.log(
                parentComplaint.getId(),
                null, // auto-generate cycle number
                ActionType.SUB_COMPLAINT_CREATED,
                ActorType.OFFICER,
                createdByStaffId,
                null, // no status change
                null,
                String.format("Sub-complaint created: %s. Help requested from %d department(s)", 
                        subComplaintId, request.getAssignments().size()),
                null, // no solution image
                null, // no proof image
                null, // no coords
                null
        );
        
        return buildSubComplaintResponse(savedSubComplaint);
    }

    /**
     * Get sub-complaint details by string ID (e.g., C09H2_SUB_COM_5)
     */
    @Transactional(readOnly = true)
    public SubComplaintResponse getSubComplaintByStringId(String subComplaintId) {
        SubComplaint subComplaint = subComplaintRepository.findBySubComplaintId(subComplaintId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sub-complaint not found with ID: " + subComplaintId));
        
        return buildSubComplaintResponse(subComplaint);
    }

    /**
     * Get sub-complaint details by internal ID (for internal use)
     */
    @Transactional(readOnly = true)
    public SubComplaintResponse getSubComplaintById(Long subComplaintId) {
        SubComplaint subComplaint = subComplaintRepository.findById(subComplaintId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sub-complaint not found with internal ID: " + subComplaintId));
        
        return buildSubComplaintResponse(subComplaint);
    }

    /**
     * Get all sub-complaints for a parent complaint
     * @param parentComplaintId - String complaint ID (e.g., C09H2)
     */
    @Transactional(readOnly = true)
    public List<SubComplaintResponse> getSubComplaintsByParentComplaint(String parentComplaintId) {
        // Find complaint by string ID first
        Complaint complaint = complaintRepository.findByComplaintId(parentComplaintId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Complaint not found with ID: " + parentComplaintId));
        
        List<SubComplaint> subComplaints = subComplaintRepository.findByParentComplaintId(complaint.getId());
        
        return subComplaints.stream()
                .map(this::buildSubComplaintResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all sub-complaints where a department is the origin (requestor)
     * @param departmentId - The origin department ID
     * @param from - Optional start date filter
     * @param to - Optional end date filter
     * @param pageable - Pagination parameters
     */
    @Transactional(readOnly = true)
    public Page<SubComplaintResponse> getSubComplaintsByOriginDepartment(Long departmentId, java.util.Date from, java.util.Date to, Pageable pageable) {
        List<SubComplaint> subComplaints = subComplaintRepository.findByOriginDepartmentId(departmentId);
        
        List<SubComplaintResponse> filteredList = subComplaints.stream()
                .filter(sc -> {
                    // If no date filters provided, include all
                    if (from == null && to == null) {
                        return true;
                    }
                    
                    java.time.Instant createdAt = sc.getCreatedAt();
                    if (createdAt == null) {
                        return false;
                    }
                    
                    // Convert Date to Instant for comparison
                    java.time.Instant fromInstant = from != null ? from.toInstant() : null;
                    java.time.Instant toInstant = to != null ? to.toInstant() : null;
                    
                    // Check from date (start of day)
                    if (fromInstant != null && createdAt.isBefore(fromInstant)) {
                        return false;
                    }
                    
                    // Check to date (end of day)
                    if (toInstant != null) {
                        // Add 1 day to include the entire 'to' date
                        java.time.Instant endOfDay = toInstant.plus(1, java.time.temporal.ChronoUnit.DAYS);
                        if (createdAt.isAfter(endOfDay)) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .map(this::buildSubComplaintResponse)
                .collect(Collectors.toList());
        
        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredList.size());
        
        List<SubComplaintResponse> pageContent = start >= filteredList.size() ? 
                List.of() : filteredList.subList(start, end);
        
        return new PageImpl<>(pageContent, pageable, filteredList.size());
    }

    /**
     * Get all assignments for a target department (where they need to help) with pagination
     */
    @Transactional(readOnly = true)
    public Page<SubComplaintResponse.AssignmentInfo> getAssignmentsForDepartment(Long departmentId, Pageable pageable) {
        List<SubComplaintAssignment> assignments = assignmentRepository.findByTargetDepartmentId(departmentId);
        
        List<SubComplaintResponse.AssignmentInfo> assignmentInfos = assignments.stream()
                .map(this::buildAssignmentInfo)
                .collect(Collectors.toList());
        
        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), assignmentInfos.size());
        
        List<SubComplaintResponse.AssignmentInfo> pageContent = start >= assignmentInfos.size() ? 
                List.of() : assignmentInfos.subList(start, end);
        
        return new PageImpl<>(pageContent, pageable, assignmentInfos.size());
    }

    /**
     * Helper method to build response DTO
     */
    private SubComplaintResponse buildSubComplaintResponse(SubComplaint subComplaint) {
        List<SubComplaintResponse.AssignmentInfo> assignmentInfos = subComplaint.getAssignments().stream()
                .map(this::buildAssignmentInfo)
                .collect(Collectors.toList());
        
        return SubComplaintResponse.builder()
                .subComplaintId(subComplaint.getSubComplaintId())
                .parentComplaintId(subComplaint.getParentComplaint().getComplaintId())
                .originDepartmentName(subComplaint.getOriginDepartment().getName())
                .originDepartmentId(subComplaint.getOriginDepartment().getId())
                .status(subComplaint.getStatus())
                .generalNote(subComplaint.getGeneralNote())
                .assignments(assignmentInfos)
                .createdAt(subComplaint.getCreatedAt())
                .updatedAt(subComplaint.getUpdatedAt())
                .build();
    }

    /**
     * Helper method to build assignment info DTO
     */
    private SubComplaintResponse.AssignmentInfo buildAssignmentInfo(SubComplaintAssignment assignment) {
        // Include solution image URL only when status is RESOLVED or CLOSED
        String solutionUrl = null;
        SubComplaintStatus status = assignment.getStatus();
        if (status == SubComplaintStatus.RESOLVED || status == SubComplaintStatus.CLOSED) {
            solutionUrl = assignment.getSolutionImageUrl();
        }
        
        return SubComplaintResponse.AssignmentInfo.builder()
                .subComplaintId(assignment.getSubComplaint().getSubComplaintId())
                .targetDepartmentId(assignment.getTargetDepartment().getId())
                .targetDepartmentName(assignment.getTargetDepartment().getName())
                .note(assignment.getNote())
                .status(assignment.getStatus())
                .assignedToStaffName(assignment.getAssignedTo() != null 
                        ? assignment.getAssignedTo().getUser().getUsername() 
                        : null)
                .assignedToStaffId(assignment.getAssignedTo() != null 
                        ? assignment.getAssignedTo().getId() 
                        : null)
                .assignedAt(assignment.getAssignedAt())
                .resolutionNote(assignment.getResolutionNote())
                .resolvedAt(assignment.getResolvedAt())
                .imageUrl(assignment.getImageUrl())
                .solutionImageUrl(solutionUrl)
                .build();
    }

    /**
     * Assign a worker to a sub-complaint assignment
     * @param subComplaintId - String ID of the sub-complaint (e.g., C09H2_SUB_COM_3)
     * @param workerId - ID of the worker to assign
     * @param assignedByStaffId - ID of the officer assigning the worker
     * @return Updated sub-complaint response
     */
    @Transactional
    public SubComplaintResponse assignWorkerToAssignment(String subComplaintId, Long workerId, Long assignedByStaffId) {
        log.info("Assigning worker ID: {} to sub-complaint ID: {} by staff ID: {}", 
                workerId, subComplaintId, assignedByStaffId);
        
        List<SubComplaintAssignment> assignments = assignmentRepository.findBySubComplaintStringId(subComplaintId);
        if (assignments.isEmpty()) {
            throw new IllegalArgumentException("No assignment found for sub-complaint ID: " + subComplaintId);
        }
        
        Staff worker = staffRepository.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Worker not found with ID: " + workerId));
        
        Staff assignedBy = staffRepository.findById(assignedByStaffId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Staff not found with ID: " + assignedByStaffId));
        
        // Find the assignment that matches the officer's department
        SubComplaintAssignment assignment = assignments.stream()
                .filter(a -> a.getTargetDepartment() != null && 
                             assignedBy.getDepartment() != null && 
                             a.getTargetDepartment().getId().equals(assignedBy.getDepartment().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Only officers from the target department can assign workers to this sub-complaint. No assignment found for your department."));
        
        // Validate worker is from the target department
        if (!worker.getDepartment().getId().equals(assignment.getTargetDepartment().getId())) {
            throw new IllegalArgumentException(
                    "Worker must be from the target department: " + assignment.getTargetDepartment().getName());
        }
        
        // Update assignment
        assignment.setAssignedTo(worker);
        assignment.setAssignedBy(assignedBy);
        assignment.setAssignedAt(java.time.Instant.now());
        assignment.setStatus(SubComplaintStatus.IN_PROGRESS);
        
        assignmentRepository.save(assignment);
        
        // Update sub-complaint status to IN_PROGRESS if any assignment is in progress
        SubComplaint subComplaint = assignment.getSubComplaint();
        if (subComplaint.getStatus() == SubComplaintStatus.OPEN) {
            subComplaint.setStatus(SubComplaintStatus.IN_PROGRESS);
            subComplaintRepository.save(subComplaint);
        }
        
        // Log to complaint_cycle
        auditService.log(
                subComplaint.getParentComplaint().getId(),
                null,
                ActionType.SUB_COMPLAINT_ASSIGNED,
                ActorType.OFFICER,
                assignedBy.getId(),
                null,
                null,
                String.format("Sub-complaint assignment assigned to %s from %s department",
                        worker.getUser().getUsername(),
                        worker.getDepartment().getName()),
                null,
                null,
                null,
                null
        );
        
        log.info("Successfully assigned worker to sub-complaint ID: {}", subComplaintId);
        
        return buildSubComplaintResponse(assignment.getSubComplaint());
    }

    /**
     * Get all sub-complaint assignments for a specific worker
     * @param workerId - ID of the worker
     * @return List of assignments
     */
    @Transactional(readOnly = true)
    public List<SubComplaintResponse.AssignmentInfo> getAssignmentsForWorker(Long workerId) {
        log.info("Fetching assignments for worker ID: {}", workerId);
        
        Staff worker = staffRepository.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found with ID: " + workerId));
        
        List<SubComplaintAssignment> assignments = assignmentRepository
                .findByAssignedToOrderByAssignedAtDesc(worker);
        
        return assignments.stream()
                .map(this::buildAssignmentInfo)
                .collect(Collectors.toList());
    }
}
