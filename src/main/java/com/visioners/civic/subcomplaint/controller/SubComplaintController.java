package com.visioners.civic.subcomplaint.controller;

import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import com.visioners.civic.subcomplaint.dto.CreateSubComplaintRequest;
import com.visioners.civic.subcomplaint.dto.DepartmentInfoDTO;
import com.visioners.civic.subcomplaint.dto.SubComplaintResponse;
import com.visioners.civic.subcomplaint.service.SubComplaintService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/sub-complaints")
@RequiredArgsConstructor
@Slf4j
public class SubComplaintController {

    private final SubComplaintService subComplaintService;
    private final com.visioners.civic.subcomplaint.service.SubComplaintWorkerService workerService;
    private final StaffRepository staffRepository;

    /**
     * GET /api/sub-complaints/available-departments
     * Get list of departments available in the officer's block for requesting help
     * 
     * @param userDetails - Authenticated user details
     * @return List of departments with ID and name
     */
    @GetMapping("/available-departments")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<List<DepartmentInfoDTO>> getAvailableDepartments(
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to get available departments by user: {}", userDetails.getUsername());
        
        // Get staff ID from authenticated user
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        List<DepartmentInfoDTO> departments = subComplaintService.getAvailableDepartments(staff.getId());
        
        return ResponseEntity.ok(departments);
    }

    /**
     * POST /api/sub-complaints
     * Create a new sub-complaint requesting help from other departments
     * 
     * @param request - Contains complaint ID and list of department assignments with notes
     * @param userDetails - Authenticated user details
     * @return Created sub-complaint details
     */
    @PostMapping
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<SubComplaintResponse> createSubComplaint(
            @Valid @RequestBody CreateSubComplaintRequest request,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to create sub-complaint for complaint ID: {} by user: {}", 
                request.getComplaintId(), userDetails.getUsername());
        
        // Get staff ID from authenticated user
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        SubComplaintResponse response = subComplaintService.createSubComplaint(request, staff.getId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/sub-complaints/{subComplaintId}
     * Get sub-complaint details by string ID (e.g., C09H2_SUB_COM_5)
     * 
     * @param subComplaintId - Sub-complaint string ID
     * @return Sub-complaint details
     */
    @GetMapping("/{subComplaintId}")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<SubComplaintResponse> getSubComplaintById(
            @NotNull @PathVariable("subComplaintId") String subComplaintId) {
        
        log.info("Request to get sub-complaint by ID: {}", subComplaintId);
        
        SubComplaintResponse response = subComplaintService.getSubComplaintByStringId(subComplaintId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/sub-complaints/by-parent/{parentComplaintId}
     * Get all sub-complaints for a parent complaint
     * 
     * @param parentComplaintId - Parent complaint ID (String, e.g., C09H2)
     * @return List of sub-complaints
     */
    @GetMapping("/by-parent/{parentComplaintId}")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<List<SubComplaintResponse>> getSubComplaintsByParent(
            @NotNull @PathVariable("parentComplaintId") String parentComplaintId) {
        
        log.info("Request to get sub-complaints for parent complaint ID: {}", parentComplaintId);
        
        List<SubComplaintResponse> responses = subComplaintService.getSubComplaintsByParentComplaint(parentComplaintId);
        
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/sub-complaints/by-origin-department
     * Get all sub-complaints created by the authenticated user's department
     * 
     * @param userDetails - Authenticated user details
     * @param from - Optional start date filter (format: yyyy-MM-dd)
     * @param to - Optional end date filter (format: yyyy-MM-dd)
     * @return List of sub-complaints
     */
    @GetMapping("/by-origin-department")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<org.springframework.data.domain.Page<SubComplaintResponse>> getSubComplaintsByOriginDepartment(
            @AuthenticationPrincipal UserPrincipal userDetails,
            @org.springframework.data.web.SortDefault(sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) org.springframework.data.domain.Pageable pageable,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date to) {
        
        log.info("Request to get sub-complaints by origin department for user: {} with date filters from: {}, to: {}", 
                userDetails.getUsername(), from, to);
        
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        if (staff.getDepartment() == null) {
            throw new IllegalStateException("Staff member does not have a department assigned");
        }
        
        org.springframework.data.domain.Page<SubComplaintResponse> responses = subComplaintService.getSubComplaintsByOriginDepartment(
                staff.getDepartment().getId(), from, to, pageable);
        
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/sub-complaints/assignments/by-target-department
     * Get all assignments where the authenticated user's department is the target (needs to help)
     * 
     * @param userDetails - Authenticated user details
     * @return List of assignments
     */
    @GetMapping("/assignments/by-target-department")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<org.springframework.data.domain.Page<SubComplaintResponse.AssignmentInfo>> getAssignmentsForMyDepartment(
            @AuthenticationPrincipal UserPrincipal userDetails,
            @org.springframework.data.web.SortDefault(sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) org.springframework.data.domain.Pageable pageable) {
        
        log.info("Request to get assignments for target department by user: {}", userDetails.getUsername());
        
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        if (staff.getDepartment() == null) {
            throw new IllegalStateException("Staff member does not have a department assigned");
        }
        
        org.springframework.data.domain.Page<SubComplaintResponse.AssignmentInfo> assignments = subComplaintService.getAssignmentsForDepartment(
                staff.getDepartment().getId(), pageable);
        
        return ResponseEntity.ok(assignments);
    }

    /**
     * POST /api/sub-complaints/assignments/assign
     * Assign a worker to a sub-complaint assignment
     * 
     * @param request - Contains assignment ID and worker ID
     * @param userDetails - Authenticated officer
     * @return Updated sub-complaint details
     */
    @PostMapping("/assignments/assign")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<SubComplaintResponse> assignWorkerToAssignment(
            @Valid @RequestBody com.visioners.civic.subcomplaint.dto.AssignWorkerRequest request,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to assign worker ID: {} to sub-complaint ID: {} by user: {}", 
                request.getWorkerId(), request.getSubComplaintId(), userDetails.getUsername());
        
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        SubComplaintResponse response = subComplaintService.assignWorkerToAssignment(
                request.getSubComplaintId(), 
                request.getWorkerId(), 
                staff.getId());
        
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/sub-complaints/assignments/{subComplaintId}/approve
     * Approve a resolved assignment
     * 
     * @param subComplaintId - Sub-complaint string ID (e.g., C09H2_SUB_COM_3)
     * @param userDetails - Authenticated officer
     * @return Updated assignment details
     */
    @PostMapping("/assignments/{subComplaintId}/approve")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail> approveAssignment(
            @PathVariable String subComplaintId,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to approve sub-complaint ID: {} by user: {}", subComplaintId, userDetails.getUsername());
        
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail response = 
                workerService.approveAssignment(subComplaintId, staff.getId());
        
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/sub-complaints/assignments/reject
     * Reject a resolved assignment with rejection note
     * 
     * @param request - Contains assignment ID and rejection note
     * @param userDetails - Authenticated officer
     * @return Updated assignment details
     */
    @PostMapping("/assignments/reject")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail> rejectAssignment(
            @Valid @RequestBody com.visioners.civic.subcomplaint.dto.RejectSubComplaintAssignmentRequest request,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to reject sub-complaint ID: {} by user: {}", 
                request.getSubComplaintId(), userDetails.getUsername());
        
        Staff staff = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail response = 
                workerService.rejectAssignment(request, staff.getId());
        
        return ResponseEntity.ok(response);
    }
}
