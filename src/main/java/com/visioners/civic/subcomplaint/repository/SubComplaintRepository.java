package com.visioners.civic.subcomplaint.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.visioners.civic.subcomplaint.entity.SubComplaint;

@Repository
public interface SubComplaintRepository extends JpaRepository<SubComplaint, Long> {
    
    Optional<SubComplaint> findBySubComplaintId(String subComplaintId);
    
    List<SubComplaint> findByParentComplaintId(Long parentComplaintId);
    
    @Query("SELECT sc FROM SubComplaint sc WHERE sc.parentComplaint.complaintId = :complaintId")
    List<SubComplaint> findByParentComplaintComplaintId(@Param("complaintId") String complaintId);
    
    @Query("SELECT sc FROM SubComplaint sc WHERE sc.originDepartment.id = :departmentId")
    List<SubComplaint> findByOriginDepartmentId(@Param("departmentId") Long departmentId);
    
    @Query("SELECT CASE WHEN COUNT(sc) > 0 THEN true ELSE false END FROM SubComplaint sc " +
           "WHERE sc.parentComplaint.id = :complaintId")
    boolean existsByParentComplaintId(@Param("complaintId") Long complaintId);
}
