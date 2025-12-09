package com.visioners.civic.ngo.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.exception.EntityNotFoundException;
import com.visioners.civic.ngo.dto.NGOProposalDTO;
import com.visioners.civic.ngo.dto.ProposalRequestDTO;
import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.ngo.entity.NGOProposal;
import com.visioners.civic.ngo.model.ProposalStatus;
import com.visioners.civic.ngo.repository.NGOProposalRepository;
import com.visioners.civic.ngo.repository.NGORepository;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.repository.StaffRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing NGO proposals
 * NGO submits proposal -> Officer approves/rejects
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NGOProposalService {

    private final NGORepository ngoRepository;
    private final ComplaintRepository complaintRepository;
    private final NGOProposalRepository ngoProposalRepository;
    private final StaffRepository staffRepository;

    /**
     * NGO submits a proposal to handle a complaint
     */
    @Transactional
    public NGOProposalDTO submitProposal(UserPrincipal principal, ProposalRequestDTO request) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Complaint complaint = complaintRepository.findByComplaintId(request.getComplaintId())
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found: " + request.getComplaintId()));

        // Check if NGO already has a proposal for this complaint
        if (ngoProposalRepository.findByComplaintAndNgo(complaint, ngo).isPresent()) {
            throw new IllegalStateException("NGO already has a proposal for this complaint");
        }

        String proposalId = generateProposalId(complaint.getComplaintId());

        NGOProposal proposal = NGOProposal.builder()
                .proposalId(proposalId)
                .complaint(complaint)
                .ngo(ngo)
                .proposalNote(request.getProposalNote())
                .status(ProposalStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        proposal = ngoProposalRepository.save(proposal);
        log.info("NGO {} submitted proposal {} for complaint {}", ngo.getName(), proposalId, complaint.getComplaintId());

        return mapToDTO(proposal);
    }

    /**
     * Get all proposals for authenticated NGO
     */
    public Page<NGOProposalDTO> getMyProposals(UserPrincipal principal, Pageable pageable) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Page<NGOProposal> proposals = ngoProposalRepository.findByNgo(ngo, pageable);
        return proposals.map(this::mapToDTO);
    }

    /**
     * Get proposals for a specific status (PENDING, APPROVED, REJECTED)
     */
    public Page<NGOProposalDTO> getProposalsByStatus(UserPrincipal principal, ProposalStatus status, Pageable pageable) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Page<NGOProposal> proposals = ngoProposalRepository.findByNgoAndStatus(ngo, status, pageable);
        return proposals.map(this::mapToDTO);
    }

    /**
     * Get proposal detail
     */
    public NGOProposalDTO getProposalDetail(UserPrincipal principal, String proposalId) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        NGOProposal proposal = ngoProposalRepository.findByProposalId(proposalId)
                .orElseThrow(() -> new EntityNotFoundException("Proposal not found: " + proposalId));

        // Verify this proposal belongs to the authenticated NGO
        if (!proposal.getNgo().getId().equals(ngo.getId())) {
            throw new IllegalStateException("You don't have access to this proposal");
        }

        return mapToDTO(proposal);
    }

    /**
     * Officer approves NGO proposal
     */
    @Transactional
    public NGOProposalDTO approveProposal(UserPrincipal principal, String proposalId, String decisionNote) {
        
        Staff officer = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("Officer not found for user: " + principal.getUsername()));

        NGOProposal proposal = ngoProposalRepository.findByProposalId(proposalId)
                .orElseThrow(() -> new EntityNotFoundException("Proposal not found: " + proposalId));

        if (!proposal.getStatus().equals(ProposalStatus.PENDING)) {
            throw new IllegalStateException("Proposal status must be PENDING to approve. Current status: " + proposal.getStatus());
        }

        proposal.setStatus(ProposalStatus.APPROVED);
        proposal.setDecisionNote(decisionNote);
        proposal.setDecidedBy(officer);
        proposal.setDecidedAt(Instant.now());
        proposal.setUpdatedAt(Instant.now());

        proposal = ngoProposalRepository.save(proposal);
        log.info("Officer {} approved proposal {} for NGO {}", officer.getUser().getUsername(), proposalId, proposal.getNgo().getName());

        return mapToDTO(proposal);
    }

    /**
     * Officer rejects NGO proposal
     */
    @Transactional
    public NGOProposalDTO rejectProposal(UserPrincipal principal, String proposalId, String decisionNote) {
        
        Staff officer = staffRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("Officer not found for user: " + principal.getUsername()));

        NGOProposal proposal = ngoProposalRepository.findByProposalId(proposalId)
                .orElseThrow(() -> new EntityNotFoundException("Proposal not found: " + proposalId));

        if (!proposal.getStatus().equals(ProposalStatus.PENDING)) {
            throw new IllegalStateException("Proposal status must be PENDING to reject. Current status: " + proposal.getStatus());
        }

        proposal.setStatus(ProposalStatus.REJECTED);
        proposal.setDecisionNote(decisionNote);
        proposal.setDecidedBy(officer);
        proposal.setDecidedAt(Instant.now());
        proposal.setUpdatedAt(Instant.now());

        proposal = ngoProposalRepository.save(proposal);
        log.info("Officer {} rejected proposal {} for NGO {}", officer.getUser().getUsername(), proposalId, proposal.getNgo().getName());

        return mapToDTO(proposal);
    }

    /**
     * Get proposals for a specific complaint (Officer view)
     */
    public Page<NGOProposalDTO> getProposalsForComplaint(String complaintId, Pageable pageable) {
        
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found: " + complaintId));

        Page<NGOProposal> proposals = ngoProposalRepository.findByComplaint(complaint, pageable);
        return proposals.map(this::mapToDTO);
    }

    /**
     * Get approved proposals for a complaint
     */
    public List<NGOProposalDTO> getApprovedProposalsForComplaint(String complaintId) {
        
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found: " + complaintId));

        List<NGOProposal> proposals = ngoProposalRepository.findByComplaintAndStatus(complaint, ProposalStatus.APPROVED);
        return proposals.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    /**
     * Get all complaints that have NGO proposals (for officer dashboard)
     */
    public List<NGOProposalDTO> getNGOComplaintsWithProposals() {
        List<Complaint> complaints = ngoProposalRepository.findDistinctComplaintWithProposals();
        
        List<NGOProposalDTO> result = new java.util.ArrayList<>();
        for (Complaint complaint : complaints) {
            // Get all proposals for this complaint
            List<NGOProposal> proposals = ngoProposalRepository.findByComplaint(complaint, org.springframework.data.domain.Pageable.unpaged()).getContent();
            for (NGOProposal proposal : proposals) {
                result.add(mapToDTO(proposal));
            }
        }
        return result;
    }

    private String generateProposalId(String complaintId) {
        return complaintId + "_NGO_PROP_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private NGOProposalDTO mapToDTO(NGOProposal proposal) {
        String decidedByName = proposal.getDecidedBy() != null ? proposal.getDecidedBy().getUser().getUsername() : null;
        
        return NGOProposalDTO.builder()
                .proposalId(proposal.getProposalId())
                .complaintId(proposal.getComplaint().getComplaintId())
                .ngoName(proposal.getNgo().getName())
                .proposalNote(proposal.getProposalNote())
                .status(proposal.getStatus())
                .decisionNote(proposal.getDecisionNote())
                .decidedByName(decidedByName)
                .decidedAt(proposal.getDecidedAt())
                .createdAt(proposal.getCreatedAt())
                .build();
    }
}
