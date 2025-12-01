package com.visioners.civic.subcomplaint.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.visioners.civic.subcomplaint.entity.SubComplaintAssignment;

@Repository
public interface SubComplaintAssignmentRepository extends JpaRepository<SubComplaintAssignment, Long> {
    
    // Find by internal sub-complaint ID
    List<SubComplaintAssignment> findBySubComplaintId(Long subComplaintId);
    
    // Find by string sub-complaint ID (e.g., C09H2_SUB_COM_5)
    @Query("SELECT sca FROM SubComplaintAssignment sca " +
           "WHERE sca.subComplaint.subComplaintId = :subComplaintId")
    List<SubComplaintAssignment> findBySubComplaintStringId(@Param("subComplaintId") String subComplaintId);
    
    @Query("SELECT sca FROM SubComplaintAssignment sca " +
           "WHERE sca.targetDepartment.id = :departmentId")
    List<SubComplaintAssignment> findByTargetDepartmentId(@Param("departmentId") Long departmentId);
    
    @Query("SELECT sca FROM SubComplaintAssignment sca " +
           "WHERE sca.assignedTo.id = :staffId")
    List<SubComplaintAssignment> findByAssignedToStaffId(@Param("staffId") Long staffId);
    
    // Find assignments by assigned worker, ordered by assigned date
    List<SubComplaintAssignment> findByAssignedToOrderByAssignedAtDesc(com.visioners.civic.staff.entity.Staff staff);
    
    // Find assignments by target department and status
    List<SubComplaintAssignment> findByTargetDepartmentIdAndStatus(Long departmentId, com.visioners.civic.subcomplaint.model.SubComplaintStatus status);
}
