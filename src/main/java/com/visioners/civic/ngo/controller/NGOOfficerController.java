package com.visioners.civic.ngo.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Sort;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.ngo.dto.NGOProposalDTO;
import com.visioners.civic.ngo.dto.NGOSolutionDTO;
import com.visioners.civic.ngo.service.NGOProposalService;
import com.visioners.civic.ngo.service.NGOSolutionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for Officers to manage NGO proposals and solutions
 * Officers can:
 * - View proposals for complaints
 * - Approve/reject proposals
 * - View and approve/reject solutions
 */
@RestController
@RequestMapping("/api/officers/ngo")
@RequiredArgsConstructor
@PreAuthorize("hasRole('OFFICER')")
@Slf4j
public class NGOOfficerController {

    private final NGOProposalService proposalService;
    private final NGOSolutionService solutionService;

    // ==================== PROPOSAL MANAGEMENT ====================

    /**
     * GET /api/officers/ngo/proposals/complaint/{complaintId}
     * Get all NGO proposals for a specific complaint
     */
    @GetMapping("/proposals/complaint/{complaintId}")
    public ResponseEntity<Page<NGOProposalDTO>> getProposalsForComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String complaintId,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("Officer {} viewing proposals for complaint: {}", principal.getUsername(), complaintId);
        Page<NGOProposalDTO> proposals = proposalService.getProposalsForComplaint(complaintId, pageable);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/officers/ngo/proposals/complaint/{complaintId}/approved
     * Get approved proposals for a complaint
     */
    @GetMapping("/proposals/complaint/{complaintId}/approved")
    public ResponseEntity<List<NGOProposalDTO>> getApprovedProposalsForComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String complaintId) {
        
        log.info("Officer {} viewing approved proposals for complaint: {}", principal.getUsername(), complaintId);
        List<NGOProposalDTO> proposals = proposalService.getApprovedProposalsForComplaint(complaintId);
        return ResponseEntity.ok(proposals);
    }

    /**
     * GET /api/officers/ngo/complaints-with-proposals
     * Get all complaints that have NGO proposals
     */
    @GetMapping("/complaints-with-proposals")
    public ResponseEntity<List<NGOProposalDTO>> getNGOComplaintsWithProposals(
            @AuthenticationPrincipal UserPrincipal principal) {
        
        log.info("Officer {} viewing all NGO complaints with proposals", principal.getUsername());
        List<NGOProposalDTO> complaints = proposalService.getNGOComplaintsWithProposals();
        return ResponseEntity.ok(complaints);
    }

    /**
     * POST /api/officers/ngo/proposals/{proposalId}/approve
     * Officer approves an NGO proposal
     */
    @PostMapping("/proposals/{proposalId}/approve")
    public ResponseEntity<NGOProposalDTO> approveProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String proposalId,
            @RequestParam(required = false, defaultValue = "") String decisionNote) {
        
        log.info("Officer {} approving proposal: {}", principal.getUsername(), proposalId);
        NGOProposalDTO proposal = proposalService.approveProposal(principal, proposalId, decisionNote);
        return ResponseEntity.ok(proposal);
    }

    /**
     * POST /api/officers/ngo/proposals/{proposalId}/reject
     * Officer rejects an NGO proposal
     */
    @PostMapping("/proposals/{proposalId}/reject")
    public ResponseEntity<NGOProposalDTO> rejectProposal(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String proposalId,
            @RequestParam(required = false, defaultValue = "") String decisionNote) {
        
        log.info("Officer {} rejecting proposal: {}", principal.getUsername(), proposalId);
        NGOProposalDTO proposal = proposalService.rejectProposal(principal, proposalId, decisionNote);
        return ResponseEntity.ok(proposal);
    }

    // ==================== SOLUTION MANAGEMENT ====================

    /**
     * GET /api/officers/ngo/solutions/complaint/{complaintId}
     * Get all NGO solutions for a specific complaint
     */
    @GetMapping("/solutions/complaint/{complaintId}")
    public ResponseEntity<Page<NGOSolutionDTO>> getSolutionsForComplaint(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String complaintId,
            @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        log.info("Officer {} viewing solutions for complaint: {}", principal.getUsername(), complaintId);
        Page<NGOSolutionDTO> solutions = solutionService.getSolutionsForComplaint(complaintId, pageable);
        return ResponseEntity.ok(solutions);
    }

    /**
     * POST /api/officers/ngo/solutions/{solutionId}/approve
     * Officer approves an NGO solution (closes complaint)
     */
    @PostMapping("/solutions/{solutionId}/approve")
    public ResponseEntity<NGOSolutionDTO> approveSolution(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String solutionId,
            @RequestParam(required = false, defaultValue = "") String decisionNote) {
        
        log.info("Officer {} approving solution: {}", principal.getUsername(), solutionId);
        NGOSolutionDTO solution = solutionService.approveSolution(principal, solutionId, decisionNote);
        return ResponseEntity.ok(solution);
    }

    /**
     * POST /api/officers/ngo/solutions/{solutionId}/reject
     * Officer rejects an NGO solution (NGO needs to resubmit)
     */
    @PostMapping("/solutions/{solutionId}/reject")
    public ResponseEntity<NGOSolutionDTO> rejectSolution(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String solutionId,
            @RequestParam(required = false, defaultValue = "") String decisionNote) {
        
        log.info("Officer {} rejecting solution: {}", principal.getUsername(), solutionId);
        NGOSolutionDTO solution = solutionService.rejectSolution(principal, solutionId, decisionNote);
        return ResponseEntity.ok(solution);
    }
}
