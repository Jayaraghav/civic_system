package com.visioners.civic.complaint.repository;

import com.visioners.civic.complaint.entity.Complaint;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.visioners.civic.complaint.model.Category;
import com.visioners.civic.complaint.model.SubCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {
    
    @SuppressWarnings("null")
    Page<Complaint> findAll(Specification<Complaint> specification,
    @PageableDefault(page = 0, size = 10) 
    @SortDefault(sort="createdAt", direction = Sort.Direction.DESC) 
    Pageable page);
    Optional<Complaint> findByComplaintId(String complaintId);   

    @Query(value = """
                SELECT ST_DWithin(
                    location_point,
                    ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
                    :radius
                )
                FROM complaint
                WHERE complaint_id = :complaintId
            """, nativeQuery = true)
    boolean isWorkerWithinDistance(@Param("complaintId") String complaintId,
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radius") double radius);
    
    @Query("""
        SELECT c FROM Complaint c
        WHERE c.block.id = :blockId
        AND c.status = com.visioners.civic.complaint.model.IssueStatus.PENDING
        ORDER BY c.createdAt DESC
    """)
    Page<Complaint> findMLUnknownComplaints(Long blockId, Pageable pageable);


    @Query("""
        SELECT c FROM Complaint c 
        WHERE c.block.id = :blockId
        AND c.reopenCount >= 2
        ORDER BY c.createdAt DESC
    """)
    Page<Complaint> findReopenedComplaints(Long blockId, Pageable pageable);

    @Query(
            value = """
        SELECT *
        FROM complaint c
        WHERE c.category = :category
          AND c.sub_category = :subCategory
          AND c.district_id = :districtId
          AND c.block_id = :blockId
          AND (:departmentId IS NULL OR c.department_id = :departmentId)
          AND c.status IN ('OPEN', 'ASSIGNED')
          AND c.representative_id IS NULL
          AND ST_DWithin(
                c.location_point::geography,
                ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
                :radius
          )
    """,
            nativeQuery = true
    )
    List<Complaint> findPossibleMergeComplaints(
            @Param("category") String category,
            @Param("subCategory") String subCategory,
            @Param("districtId") Long districtId,
            @Param("blockId") Long blockId,
            @Param("departmentId") Long departmentId,
            @Param("lon") double lon,
            @Param("lat") double lat,
            @Param("radius") double radius
    );

    List<Complaint> findByRepresentativeId(String representativeId);
    @Query(value = """
        SELECT 
            c.complaint_id as complaintId,
            COALESCE(COUNT(cs.id), 0) as supportCount,
            ST_X(c.location_point::geometry) as longitude,
            ST_Y(c.location_point::geometry) as latitude
        FROM complaint c
        LEFT JOIN community_support cs ON cs.complaint_id = c.id
        WHERE c.block_id = :blockId
        AND (CAST(:startDate AS timestamp) IS NULL OR c.created_at >= CAST(:startDate AS timestamp))
        AND (CAST(:endDate AS timestamp) IS NULL OR c.created_at <= CAST(:endDate AS timestamp))
        GROUP BY c.id, c.complaint_id, c.location_point
        ORDER BY c.created_at DESC
    """, nativeQuery = true)
    List<Object[]> findBlockComplaintsForHeatmap(
        @Param("blockId") Long blockId,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate);
}
