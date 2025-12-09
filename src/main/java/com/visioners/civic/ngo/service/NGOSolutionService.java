package com.visioners.civic.ngo.service;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.aws.S3Service;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.exception.EntityNotFoundException;
import com.visioners.civic.ngo.dto.NGOSolutionDTO;
import com.visioners.civic.ngo.dto.SubmitSolutionDTO;
import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.ngo.entity.NGOProposal;
import com.visioners.civic.ngo.entity.NGOSolution;
import com.visioners.civic.ngo.model.ProposalStatus;
import com.visioners.civic.ngo.model.SolutionStatus;
import com.visioners.civic.ngo.repository.NGOProposalRepository;
import com.visioners.civic.ngo.repository.NGORepository;
import com.visioners.civic.ngo.repository.NGOSolutionRepository;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing NGO solutions
 * NGO submits solution with image -> Officer approves/rejects
 * If rejected, NGO can resubmit new solution
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NGOSolutionService {

    private final NGORepository ngoRepository;
    private final ComplaintRepository complaintRepository;
    private final NGOProposalRepository ngoProposalRepository;
    private final NGOSolutionRepository ngoSolutionRepository;
    private final StaffRepository staffRepository;
    private final S3Service s3Service;

    /**
     * NGO submits solution for a complaint
     * Proposal must be APPROVED first
     */
    @Transactional
    public NGOSolutionDTO submitSolution(UserPrincipal principal, String proposalId,
            SubmitSolutionDTO solutionDTO, MultipartFile imageFile) throws IOException {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        NGOProposal proposal = ngoProposalRepository.findByProposalId(proposalId)
                .orElseThrow(() -> new EntityNotFoundException("Proposal not found: " + proposalId));

        // Verify proposal belongs to this NGO
        if (!proposal.getNgo().getId().equals(ngo.getId())) {
            throw new IllegalStateException("This proposal does not belong to your NGO");
        }

        // Verify proposal is approved
        if (!proposal.getStatus().equals(ProposalStatus.APPROVED)) {
            throw new IllegalStateException("Proposal must be APPROVED to submit solution. Current status: " + proposal.getStatus());
        }

        Complaint complaint = proposal.getComplaint();

        // Upload solution image to S3 using NGO ID
        String solutionImageUrl = s3Service.uploadFile(imageFile, ngo.getId());

        String solutionId = generateSolutionId(complaint.getComplaintId());

        NGOSolution solution = NGOSolution.builder()
                .solutionId(solutionId)
                .complaint(complaint)
                .ngoProposal(proposal)
                .ngo(ngo)
                .solutionImageUrl(solutionImageUrl)
                .solutionNote(solutionDTO.getSolutionNote())
                .latitude(solutionDTO.getLatitude())
                .longitude(solutionDTO.getLongitude())
                .status(SolutionStatus.COMPLETED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        solution = ngoSolutionRepository.save(solution);
        log.info("NGO {} submitted solution {} for complaint {}", ngo.getName(), solutionId, complaint.getComplaintId());

        return mapToDTO(solution);
    }

    /**
     * Get all solutions submitted by authenticated NGO
     */
    public Page<NGOSolutionDTO> getMySolutions(UserPrincipal principal, Pageable pageable) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Page<NGOSolution> solutions = ngoSolutionRepository.findByNgo(ngo, pageable);
        return solutions.map(this::mapToDTO);
    }

    /**
     * Get solutions by status
     */
    public Page<NGOSolutionDTO> getSolutionsByStatus(UserPrincipal principal, SolutionStatus status, Pageable pageable) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Page<NGOSolution> solutions = ngoSolutionRepository.findByNgoAndStatus(ngo, status, pageable);
        return solutions.map(this::mapToDTO);
    }

    /**
     * Get solution detail
     */
    public NGOSolutionDTO getSolutionDetail(UserPrincipal principal, String solutionId) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        NGOSolution solution = ngoSolutionRepository.findBySolutionId(solutionId)
                .orElseThrow(() -> new EntityNotFoundException("Solution not found: " + solutionId));

        // Verify this solution belongs to the authenticated NGO
        if (!solution.getNgo().getId().equals(ngo.getId())) {
            throw new IllegalStateException("You don't have access to this solution");
        }

        return mapToDTO(solution);
    }

    /**
     * Officer approves NGO solution
     */
    @Transactional
    public NGOSolutionDTO approveSolution(UserPrincipal principal, String solutionId, String decisionNote) {
        
        Staff officer = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("Officer not found for user: " + principal.getUsername()));

        NGOSolution solution = ngoSolutionRepository.findBySolutionId(solutionId)
                .orElseThrow(() -> new EntityNotFoundException("Solution not found: " + solutionId));

        if (!solution.getStatus().equals(SolutionStatus.PENDING)) {
            throw new IllegalStateException("Solution status must be PENDING to approve. Current status: " + solution.getStatus());
        }

        solution.setStatus(SolutionStatus.COMPLETED);
        solution.setDecisionNote(decisionNote);
        solution.setDecidedBy(officer);
        solution.setDecidedAt(Instant.now());
        solution.setUpdatedAt(Instant.now());

        solution = ngoSolutionRepository.save(solution);
        
        // Update complaint status if needed
        Complaint complaint = solution.getComplaint();
        complaint.setStatus(com.visioners.civic.complaint.model.IssueStatus.RESOLVED);
        complaint.setActionedBy(officer);
        complaint.setActionedAt(Instant.now());
        complaintRepository.save(complaint);

        log.info("Officer {} approved solution {} for NGO {}", officer.getUser().getUsername(), solutionId, solution.getNgo().getName());

        return mapToDTO(solution);
    }

    /**
     * Officer rejects NGO solution
     * NGO can resubmit a new solution
     */
    @Transactional
    public NGOSolutionDTO rejectSolution(UserPrincipal principal, String solutionId, String decisionNote) {
        
        Staff officer = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("Officer not found for user: " + principal.getUsername()));

        NGOSolution solution = ngoSolutionRepository.findBySolutionId(solutionId)
                .orElseThrow(() -> new EntityNotFoundException("Solution not found: " + solutionId));

        if (!solution.getStatus().equals(SolutionStatus.PENDING)) {
            throw new IllegalStateException("Solution status must be PENDING to reject. Current status: " + solution.getStatus());
        }

        solution.setStatus(SolutionStatus.REJECTED);
        solution.setDecisionNote(decisionNote);
        solution.setDecidedBy(officer);
        solution.setDecidedAt(Instant.now());
        solution.setUpdatedAt(Instant.now());

        solution = ngoSolutionRepository.save(solution);
        log.info("Officer {} rejected solution {} for NGO {}", officer.getUser().getUsername(), solutionId, solution.getNgo().getName());

        return mapToDTO(solution);
    }

    /**
     * Get solutions for a specific complaint (Officer view)
     */
    public Page<NGOSolutionDTO> getSolutionsForComplaint(String complaintId, Pageable pageable) {
        
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found: " + complaintId));

        Page<NGOSolution> solutions = ngoSolutionRepository.findByComplaint(complaint, pageable);
        return solutions.map(this::mapToDTO);
    }

    private String generateSolutionId(String complaintId) {
        return complaintId + "_NGO_SOL_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private NGOSolutionDTO mapToDTO(NGOSolution solution) {
        String decidedByName = solution.getDecidedBy() != null ? solution.getDecidedBy().getUser().getUsername() : null;
        
        return NGOSolutionDTO.builder()
                .solutionId(solution.getSolutionId())
                .complaintId(solution.getComplaint().getComplaintId())
                .proposalId(solution.getNgoProposal().getProposalId())
                .ngoName(solution.getNgo().getName())
                .solutionImageUrl(solution.getSolutionImageUrl())
                .solutionNote(solution.getSolutionNote())
                .latitude(solution.getLatitude())
                .longitude(solution.getLongitude())
                .status(solution.getStatus())
                .decisionNote(solution.getDecisionNote())
                .decidedByName(decidedByName)
                .decidedAt(solution.getDecidedAt())
                .createdAt(solution.getCreatedAt())
                .build();
    }
}
