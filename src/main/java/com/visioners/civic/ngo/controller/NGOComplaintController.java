package com.visioners.civic.ngo.controller;

import java.io.IOException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Sort;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.ngo.dto.NGOComplaintDTO;
import com.visioners.civic.ngo.dto.NGOProposalDTO;
import com.visioners.civic.ngo.dto.NGOSolutionDTO;
import com.visioners.civic.ngo.dto.ProposalRequestDTO;
import com.visioners.civic.ngo.dto.SubmitSolutionDTO;
import com.visioners.civic.ngo.model.ProposalStatus;
import com.visioners.civic.ngo.model.SolutionStatus;
import com.visioners.civic.ngo.service.NGOComplaintService;
import com.visioners.civic.ngo.service.NGOProposalService;
import com.visioners.civic.ngo.service.NGOSolutionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for NGO operations
 * Endpoints for:
 * - Viewing nearby complaints (within 20km radius)
 * - Submitting proposals to handle complaints
 * - Uploading solutions
 * - Viewing proposal and solution status
 */
@RestController
@RequestMapping("/api/ngo/complaints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('NGO')")
@Slf4j
public class NGOComplaintController {

    private final NGOComplaintService complaintService;
    private final NGOProposalService proposalService;
    private final NGOSolutionService solutionService;

    /**
     * GET /api/ngo/complaints
     * Get all complaints within NGO's operating radius (20km by default)
     */
    @GetMapping
    public ResponseEntity<Page<NGOComplaintDTO>> getNearbyComplaints(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting nearby complaints", principal.getUsername());
        Page<NGOComplaintDTO> complaints = complaintService.getNearbyComplaints(principal, pageable);
        return ResponseEntity.ok(complaints);
    }

    /**
     * GET /api/ngo/complaints/{complaintId}
     * Get detailed view of a specific complaint
     */

    // ==================== PROPOSAL ENDPOINTS ====================

    /**
     * POST /api/ngo/complaints/proposals/submit
     * NGO submits proposal to handle a complaint
     */
    @PostMapping("/proposals/submit")
    public ResponseEntity<NGOProposalDTO> submitProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProposalRequestDTO request) {

        log.info("NGO {} submitting proposal for complaint: {}", principal.getUsername(), request.getComplaintId());
        NGOProposalDTO proposal = proposalService.submitProposal(principal, request);
        return ResponseEntity.ok(proposal);
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<NGOComplaintDTO> getComplaintDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String complaintId) {

        NGOComplaintDTO complaint = complaintService.getComplaintDetail(principal, complaintId);
        return ResponseEntity.ok(complaint);
    }

    /**
     * GET /api/ngo/complaints/proposals/my-proposals
     * Get all proposals submitted by authenticated NGO
     */
    @GetMapping("/proposals/my-proposals")
    public ResponseEntity<Page<NGOProposalDTO>> getMyProposals(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting their proposals", principal.getUsername());
        Page<NGOProposalDTO> proposals = proposalService.getMyProposals(principal, pageable);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/ngo/complaints/proposals/pending
     * Get pending proposals
     */
    @GetMapping("/proposals/pending")
    public ResponseEntity<Page<NGOProposalDTO>> getPendingProposals(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting pending proposals", principal.getUsername());
        Page<NGOProposalDTO> proposals = proposalService.getProposalsByStatus(principal, ProposalStatus.PENDING,
                pageable);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/ngo/complaints/proposals/approved
     * Get approved proposals
     */
    @GetMapping("/proposals/approved")
    public ResponseEntity<Page<NGOProposalDTO>> getApprovedProposals(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "decidedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting approved proposals", principal.getUsername());
        Page<NGOProposalDTO> proposals = proposalService.getProposalsByStatus(principal, ProposalStatus.APPROVED,
                pageable);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/ngo/complaints/proposals/rejected
     * Get rejected proposals
     */
    @GetMapping("/proposals/rejected")
    public ResponseEntity<Page<NGOProposalDTO>> getRejectedProposals(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "decidedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting rejected proposals", principal.getUsername());
        Page<NGOProposalDTO> proposals = proposalService.getProposalsByStatus(principal, ProposalStatus.REJECTED,
                pageable);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/ngo/complaints/proposals/{proposalId}
     * Get proposal detail
     */
    @GetMapping("/proposals/{proposalId}")
    public ResponseEntity<NGOProposalDTO> getProposalDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String proposalId) {

        log.info("NGO {} requesting detail for proposal: {}", principal.getUsername(), proposalId);
        NGOProposalDTO proposal = proposalService.getProposalDetail(principal, proposalId);
        return ResponseEntity.ok(proposal);
    }

    // ==================== SOLUTION ENDPOINTS ====================

    /**
     * POST /api/ngo/complaints/solutions/submit
     * NGO submits solution for an approved proposal
     */
    @PostMapping(value = "/solutions/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NGOSolutionDTO> submitSolution(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestPart("imageFile") MultipartFile imageFile,
            @RequestPart(value = "data") String data) throws IOException {

        SubmitSolutionDTO solutionDTO = new ObjectMapper().readValue(data, SubmitSolutionDTO.class);

        NGOSolutionDTO solution = solutionService.submitSolution(principal, solutionDTO.getProposalId(), solutionDTO, imageFile);
        return ResponseEntity.ok(solution);
    }

    /**
     * GET /api/ngo/complaints/solutions/my-solutions
     * Get all solutions submitted by authenticated NGO
     */
    @GetMapping("/solutions/my-solutions")
    public ResponseEntity<Page<NGOSolutionDTO>> getMySolutions(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting their solutions", principal.getUsername());
        Page<NGOSolutionDTO> solutions = solutionService.getMySolutions(principal, pageable);
        return ResponseEntity.ok(solutions);
    }

    /**
     * GET /api/ngo/complaints/solutions/pending
     * Get pending solutions
     */
    @GetMapping("/solutions/pending")
    public ResponseEntity<Page<NGOSolutionDTO>> getPendingSolutions(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting pending solutions", principal.getUsername());
        Page<NGOSolutionDTO> solutions = solutionService.getSolutionsByStatus(principal, SolutionStatus.PENDING,
                pageable);
        return ResponseEntity.ok(solutions);
    }

    /**
     * GET /api/ngo/complaints/solutions/approved
     * Get approved solutions
     */
    @GetMapping("/solutions/approved")
    public ResponseEntity<Page<NGOSolutionDTO>> getApprovedSolutions(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "decidedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting approved solutions", principal.getUsername());
        Page<NGOSolutionDTO> solutions = solutionService.getSolutionsByStatus(principal, SolutionStatus.COMPLETED,
                pageable);
        return ResponseEntity.ok(solutions);
    }

    /**
     * GET /api/ngo/complaints/solutions/rejected
     * Get rejected solutions (NGO needs to resubmit)
     */
    @GetMapping("/solutions/rejected")
    public ResponseEntity<Page<NGOSolutionDTO>> getRejectedSolutions(
            @AuthenticationPrincipal UserPrincipal principal,
            @SortDefault(sort = "decidedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        log.info("NGO {} requesting rejected solutions", principal.getUsername());
        Page<NGOSolutionDTO> solutions = solutionService.getSolutionsByStatus(principal, SolutionStatus.REJECTED,
                pageable);
        return ResponseEntity.ok(solutions);
    }

    /**
     * GET /api/ngo/complaints/solutions/{solutionId}
     * Get solution detail
     */
    @GetMapping("/solutions/{solutionId}")
    public ResponseEntity<NGOSolutionDTO> getSolutionDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String solutionId) {

        log.info("NGO {} requesting detail for solution: {}", principal.getUsername(), solutionId);
        NGOSolutionDTO solution = solutionService.getSolutionDetail(principal, solutionId);
        return ResponseEntity.ok(solution);
    }
}
