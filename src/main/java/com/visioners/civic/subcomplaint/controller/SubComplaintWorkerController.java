package com.visioners.civic.subcomplaint.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;
import com.visioners.civic.subcomplaint.dto.ResolveSubComplaintAssignmentRequest;
import com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentDetail;
import com.visioners.civic.subcomplaint.dto.SubComplaintAssignmentSummary;
import com.visioners.civic.subcomplaint.service.SubComplaintWorkerService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controller for worker operations on sub-complaint assignments
 * Pattern matches FieldWorkerComplaintController and WorkerReopenController
 */
@RestController
@RequestMapping("/api/workers/sub-complaints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('FIELD_WORKER')")
@Slf4j
public class SubComplaintWorkerController {

    private final SubComplaintWorkerService workerService;
    private final StaffRepository staffRepository;
    private final ObjectMapper objectMapper;

    /**
     * GET /api/workers/sub-complaints/assignments
     * Get all sub-complaint assignments assigned to the authenticated worker
     * 
     * @param userDetails - Authenticated worker
     * @return List of assignment summaries
     */
    @GetMapping("/assignments")
    public ResponseEntity<List<SubComplaintAssignmentSummary>> getWorkerAssignments(
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to get sub-complaint assignments for worker: {}", userDetails.getUsername());
        
        Staff worker = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        List<SubComplaintAssignmentSummary> assignments = workerService.getWorkerAssignments(worker.getId());
        
        return ResponseEntity.ok(assignments);
    }

    /**
     * GET /api/workers/sub-complaints/assignments/by-sub-complaint/{subComplaintId}
     * Get detailed view of a specific assignment by sub-complaint ID
     * 
     * @param subComplaintId - Sub-complaint ID (e.g., C09H2_SUB_COM_5)
     * @param userDetails - Authenticated worker
     * @return Assignment details including parent complaint location, image, assigned by info, and note
     */
    @GetMapping("/assignments/by-sub-complaint/{subComplaintId}")
    public ResponseEntity<SubComplaintAssignmentDetail> getAssignmentBySubComplaintId(
            @PathVariable String subComplaintId,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to get assignment detail for sub-complaint ID: {} by worker: {}", 
                subComplaintId, userDetails.getUsername());
        
        Staff worker = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        SubComplaintAssignmentDetail detail = workerService.getAssignmentDetailBySubComplaintId(subComplaintId, worker.getId());
        
        return ResponseEntity.ok(detail);
    }

    /**
     * GET /api/workers/sub-complaints/assignments/by-parent/{parentComplaintId}
     * Get all sub-complaint assignments for a worker by parent complaint ID
     * 
     * @param parentComplaintId - Parent complaint ID (e.g., JH-DHA-DHA-bx)
     * @param userDetails - Authenticated worker
     * @return List of assignment details
     */
    @GetMapping("/assignments/by-parent/{parentComplaintId}")
    public ResponseEntity<List<SubComplaintAssignmentDetail>> getAssignmentsByParent(
            @PathVariable String parentComplaintId,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to get assignments for parent complaint ID: {} by worker: {}", 
                parentComplaintId, userDetails.getUsername());
        
        Staff worker = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        List<SubComplaintAssignmentDetail> details = workerService.getAssignmentsByParentComplaintId(parentComplaintId, worker.getId());
        
        return ResponseEntity.ok(details);
    }

    /**
     * GET /api/workers/sub-complaints/assignments/{assignmentId}
     * Get detailed view of a specific assignment (deprecated - use by-sub-complaint endpoint)
     * 
     * @param assignmentId - Assignment ID
     * @param userDetails - Authenticated worker
     * @return Assignment details
     */
    @Deprecated
    @GetMapping("/assignments/{assignmentId}")
    public ResponseEntity<SubComplaintAssignmentDetail> getAssignmentDetail(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal UserPrincipal userDetails) {
        
        log.info("Request to get assignment detail for ID: {} by worker: {}", 
                assignmentId, userDetails.getUsername());
        
        Staff worker = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        SubComplaintAssignmentDetail detail = workerService.getAssignmentDetail(assignmentId, worker.getId());
        
        return ResponseEntity.ok(detail);
    }

    /**
     * POST /api/workers/sub-complaints/assignments/resolve
     * Resolve a sub-complaint assignment with solution image and coordinates
     * Pattern matches /api/workers/complaints/resolve
     * 
     * @param dataJson - JSON string with resolution details
     * @param imageFile - Solution image file
     * @param userDetails - Authenticated worker
     * @return Updated assignment details
     */
    @PostMapping(value = "/assignments/resolve", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubComplaintAssignmentDetail> resolveAssignment(
            @RequestPart("data") String dataJson,
            @RequestPart("image") MultipartFile imageFile,
            @AuthenticationPrincipal UserPrincipal userDetails) throws IOException {
        
        log.info("Request to resolve sub-complaint assignment by worker: {}", userDetails.getUsername());
        
        // Parse JSON data
        ResolveSubComplaintAssignmentRequest request = objectMapper.readValue(
                dataJson, ResolveSubComplaintAssignmentRequest.class);
        
        Staff worker = staffRepository.findByUser(userDetails.getUser())
                .orElseThrow(() -> new IllegalStateException("Staff not found for user: " + userDetails.getUsername()));
        
        SubComplaintAssignmentDetail detail = workerService.resolveAssignment(
                request, imageFile, worker.getId());
        
        return ResponseEntity.ok(detail);
    }
}
