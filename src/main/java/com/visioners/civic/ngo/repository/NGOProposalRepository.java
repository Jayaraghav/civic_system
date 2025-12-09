package com.visioners.civic.ngo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.ngo.entity.NGOProposal;
import com.visioners.civic.ngo.model.ProposalStatus;

@Repository
public interface NGOProposalRepository extends JpaRepository<NGOProposal, Long> {
    Optional<NGOProposal> findByProposalId(String proposalId);
    
    Optional<NGOProposal> findByComplaintAndNgo(Complaint complaint, NGO ngo);
    
    Page<NGOProposal> findByNgo(NGO ngo, Pageable pageable);
    
    Page<NGOProposal> findByNgoAndStatus(NGO ngo, ProposalStatus status, Pageable pageable);
    
    Page<NGOProposal> findByComplaint(Complaint complaint, Pageable pageable);
    
    Page<NGOProposal> findByComplaintAndStatus(Complaint complaint, ProposalStatus status, Pageable pageable);
    
    List<NGOProposal> findByComplaintAndStatus(Complaint complaint, ProposalStatus status);
    
    /**
     * Get all distinct complaints that have at least one NGO proposal
     */
    @Query("SELECT DISTINCT p.complaint FROM NGOProposal p ORDER BY p.complaint.createdAt DESC")
    List<Complaint> findDistinctComplaintWithProposals();
}
