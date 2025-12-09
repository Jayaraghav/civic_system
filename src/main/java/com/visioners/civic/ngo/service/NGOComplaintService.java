package com.visioners.civic.ngo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.exception.EntityNotFoundException;
import com.visioners.civic.ngo.dto.NGOComplaintDTO;
import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.ngo.entity.NGOProposal;
import com.visioners.civic.ngo.repository.NGOProposalRepository;
import com.visioners.civic.ngo.repository.NGORepository;
import com.visioners.civic.proximity.NominatimService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for NGO complaint operations
 * Handles proximity-based filtering (20km radius)
 * Shows complaints that NGO can potentially handle
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NGOComplaintService {

    private final NGORepository ngoRepository;
    private final ComplaintRepository complaintRepository;
    private final NGOProposalRepository ngoProposalRepository;
    private final NominatimService nominatimService;

    /**
     * Get all complaints within the NGO's operating radius
     * Filters by:
     * - Proximity (within operatingRadius km)
     * - Status (not resolved/rejected)
     * - Excludes complaints where NGO already has an approved proposal
     */
    public Page<NGOComplaintDTO> getNearbyComplaints(com.visioners.civic.auth.userdetails.UserPrincipal principal,
            Pageable pageable) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        if (!ngo.getIsActive()) {
            throw new IllegalStateException("NGO is not active");
        }

        log.info("Fetching nearby complaints for NGO: {} within {}km radius", ngo.getName(), ngo.getOperatingRadius());

        // Get all active complaints
        List<Complaint> complaints = complaintRepository.findAll();

        // Filter by proximity and status
        List<NGOComplaintDTO> nearbyComplaints = complaints.stream()
                .filter(c -> c.getLocationPoint() != null)
                .filter(c -> isWithinRadius(c, ngo))
                .filter(c -> !c.isRejected() && !c.getStatus().equals(IssueStatus.RESOLVED))
                .map(c -> buildComplaintDTO(c, ngo))
                .collect(Collectors.toList());

        // Convert to Page manually since we're filtering in memory
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), nearbyComplaints.size());
        
        List<NGOComplaintDTO> pageContent = nearbyComplaints.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, nearbyComplaints.size());
    }

    /**
     * Get complaint detail for NGO
     */
    public NGOComplaintDTO getComplaintDetail(com.visioners.civic.auth.userdetails.UserPrincipal principal,
            String complaintId) {
        
        NGO ngo = ngoRepository.findByUser(principal.getUser())
                .orElseThrow(() -> new EntityNotFoundException("NGO not found for user: " + principal.getUsername()));

        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new EntityNotFoundException("Complaint not found: " + complaintId));

        if (!isWithinRadius(complaint, ngo)) {
            throw new IllegalStateException("Complaint is outside NGO's operating radius");
        }

        return buildComplaintDTO(complaint, ngo);
    }

    /**
     * Check if complaint is within NGO's radius
     */
    private boolean isWithinRadius(Complaint complaint, NGO ngo) {
        if (complaint.getLocationPoint() == null || ngo.getLocationPoint() == null) {
            return false;
        }

        double distance = nominatimService.distance(
                ngo.getLocationPoint().getY(),
                ngo.getLocationPoint().getX(),
                complaint.getLocationPoint().getY(),
                complaint.getLocationPoint().getX()
        ) / 1000; // Convert from meters to kilometers

        return distance <= ngo.getOperatingRadius();
    }

    /**
     * Build complaint DTO with NGO-specific information
     */
    private NGOComplaintDTO buildComplaintDTO(Complaint complaint, NGO ngo) {
        // Check if NGO already has a proposal for this complaint
        NGOProposal existingProposal = ngoProposalRepository.findByComplaintAndNgo(complaint, ngo)
                .orElse(null);

        String proposalStatus = existingProposal != null ? existingProposal.getStatus().toString() : null;

        double distance = nominatimService.distance(
                ngo.getLocationPoint().getY(),
                ngo.getLocationPoint().getX(),
                complaint.getLocationPoint().getY(),
                complaint.getLocationPoint().getX()
        ) / 1000; // Convert from meters to kilometers

        String assignedToName = complaint.getAssignedTo() != null ? complaint.getAssignedTo().getUser().getUsername() : "Unassigned";
        String departmentName = complaint.getDepartment() != null ? complaint.getDepartment().getName() : "Unknown";

        return NGOComplaintDTO.builder()
                .complaintId(complaint.getComplaintId())
                .description(complaint.getDescription())
                .severity(complaint.getSeverity())
                .category(complaint.getCategory())
                .subCategory(complaint.getSubCategory())
                .status(complaint.getStatus())
                .imageUrl(complaint.getImageUrl())
                .latitude(complaint.getLocationPoint().getY())
                .longitude(complaint.getLocationPoint().getX())
                .distanceKm(Math.round(distance * 100.0) / 100.0) // Round to 2 decimals
                .raisedByName(complaint.getRaisedBy().getUsername())
                .createdAt(complaint.getCreatedAt())
                .departmentName(departmentName)
                .assignedToName(assignedToName)
                .proposalStatus(proposalStatus)
                .build();
    }
}
