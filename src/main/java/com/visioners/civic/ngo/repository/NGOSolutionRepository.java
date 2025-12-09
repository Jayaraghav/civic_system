package com.visioners.civic.ngo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.ngo.entity.NGO;
import com.visioners.civic.ngo.entity.NGOProposal;
import com.visioners.civic.ngo.entity.NGOSolution;
import com.visioners.civic.ngo.model.SolutionStatus;

@Repository
public interface NGOSolutionRepository extends JpaRepository<NGOSolution, Long> {
    Optional<NGOSolution> findBySolutionId(String solutionId);
    
    Page<NGOSolution> findByNgo(NGO ngo, Pageable pageable);
    
    Page<NGOSolution> findByNgoAndStatus(NGO ngo, SolutionStatus status, Pageable pageable);
    
    Page<NGOSolution> findByComplaint(Complaint complaint, Pageable pageable);
    
    Page<NGOSolution> findByComplaintAndStatus(Complaint complaint, SolutionStatus status, Pageable pageable);
    
    Optional<NGOSolution> findByComplaintAndNgo(Complaint complaint, NGO ngo);
    
    List<NGOSolution> findByNgoProposal(NGOProposal proposal);
    
    List<NGOSolution> findByComplaintAndStatus(Complaint complaint, SolutionStatus status);
}
