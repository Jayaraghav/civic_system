package com.visioners.civic.data_analysis_ba.repository;

import com.visioners.civic.data_analysis_ba.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.visioners.civic.complaint.entity.Complaint;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DataAnalysisRepository extends JpaRepository<Complaint, Long> {

    /**
     * Query 1: Block Statistics Overview
     */
    @Query(value = """
        SELECT 
            COUNT(c.id) as totalComplaints,
            SUM(CASE WHEN c.status IN ('OPEN', 'PENDING', 'ASSIGNED') THEN 1 ELSE 0 END) as openComplaints,
            SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedComplaints,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.created_at))/3600)::numeric, 2) as avgResolutionTimeHours,
            ROUND(AVG(cf.rating)::numeric, 2) as avgFeedbackRating,
            ROUND((COUNT(DISTINCT rc.parent_complaint_id)::numeric / NULLIF(COUNT(DISTINCT c.id), 0) * 100), 2) as reopenRatePercentage,
            COUNT(DISTINCT sc.id) as subComplaintCount
        FROM complaint c
        LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id AND cf.created_at BETWEEN :startDate AND :endDate
        LEFT JOIN reopen_complaint rc ON c.id = rc.parent_complaint_id AND rc.created_at BETWEEN :startDate AND :endDate
        LEFT JOIN sub_complaint sc ON c.id = sc.parent_complaint_id AND sc.created_at BETWEEN :startDate AND :endDate
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        """, nativeQuery = true)
    Optional<BlockStatsDto> getBlockStats(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 2: Daily Complaint Trend
     */
    @Query(value = """
        SELECT 
            DATE(c.created_at) as date,
            COUNT(c.id) as totalComplaints,
            SUM(CASE WHEN c.status = 'OPEN' THEN 1 ELSE 0 END) as openCount,
            SUM(CASE WHEN c.status = 'ASSIGNED' THEN 1 ELSE 0 END) as assignedCount,
            SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedCount,
            SUM(CASE WHEN c.status = 'CLOSED' THEN 1 ELSE 0 END) as closedCount
        FROM complaint c
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY DATE(c.created_at)
        ORDER BY date
        """, nativeQuery = true)
    List<ComplaintTrendDto> getComplaintTrends(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 3: Category Distribution with Severity
     */
    @Query(value = """
        SELECT 
            c.category,
            COUNT(c.id) as totalComplaints,
            SUM(CASE WHEN c.severity = 'LOW' THEN 1 ELSE 0 END) as lowSeverity,
            SUM(CASE WHEN c.severity = 'MEDIUM' THEN 1 ELSE 0 END) as mediumSeverity,
            SUM(CASE WHEN c.severity = 'HIGH' THEN 1 ELSE 0 END) as highSeverity,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.created_at))/3600)::numeric, 2) as avgResolutionHours
        FROM complaint c
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY c.category
        ORDER BY totalComplaints DESC
        """, nativeQuery = true)
    List<CategoryStatsDto> getCategoryStats(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 4: Sub-Category Performance Matrix
     */
    @Query(value = """
        SELECT 
            c.category,
            c.sub_category as subCategory,
            COUNT(c.id) as complaintCount,
            ROUND(AVG(EXTRACT(EPOCH FROM (COALESCE(c.resolved_at, NOW()) - c.created_at))/3600)::numeric, 2) as avgResolutionHours,
            ROUND((SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric / NULLIF(COUNT(c.id), 0) * 100), 2) as resolutionRatePercentage
        FROM complaint c
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY c.category, c.sub_category
        ORDER BY complaintCount DESC
        """, nativeQuery = true)
    List<SubCategoryPerformanceDto> getSubCategoryPerformance(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 5: Department Performance
     */
    @Query(value = """
        SELECT 
            d.name as departmentName,
            COUNT(c.id) as assignedComplaints,
            SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedComplaints,
            ROUND((SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric / NULLIF(COUNT(c.id), 0) * 100), 2) as resolutionRate,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at))/3600)::numeric, 2) as avgResolutionHours,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.assigned_at - c.created_at))/3600)::numeric, 2) as avgAssignmentTimeHours
        FROM complaint c
        JOIN department d ON c.department_id = d.id
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate AND c.department_id IS NOT NULL
        GROUP BY d.name
        ORDER BY resolvedComplaints DESC
        """, nativeQuery = true)
    List<DepartmentPerformanceDto> getDepartmentPerformance(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 6: Reopen Analysis by Category
     */
    @Query(value = """
        SELECT 
            c.category,
            COUNT(DISTINCT c.id) as totalComplaints,
            COUNT(DISTINCT rc.parent_complaint_id) as reopenedComplaints,
            ROUND((COUNT(DISTINCT rc.parent_complaint_id)::numeric / NULLIF(COUNT(DISTINCT c.id), 0) * 100), 2) as reopenRate,
            ROUND(AVG(c.reopen_count)::numeric, 2) as avgReopenCount,
            SUM(CASE WHEN c.reopen_blocked = true THEN 1 ELSE 0 END) as reopenBlockedCount
        FROM complaint c
        LEFT JOIN reopen_complaint rc ON c.id = rc.parent_complaint_id AND rc.created_at BETWEEN :startDate AND :endDate
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY c.category
        ORDER BY reopenRate DESC
        """, nativeQuery = true)
    List<ReopenAnalysisByCategoryDto> getReopenAnalysisByCategory(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 7: Reopen Status Distribution
     */
    @Query(value = """
        SELECT 
            rc.status,
            COUNT(rc.id) as count,
            ROUND((COUNT(rc.id)::numeric / SUM(COUNT(rc.id)) OVER () * 100), 2) as percentage
        FROM reopen_complaint rc
        JOIN complaint c ON rc.parent_complaint_id = c.id
        WHERE c.block_id = :blockId AND rc.created_at BETWEEN :startDate AND :endDate
        GROUP BY rc.status
        ORDER BY count DESC
        """, nativeQuery = true)
    List<ReopenStatusDistributionDto> getReopenStatusDistribution(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 8: Feedback Rating Distribution
     */
    @Query(value = """
        SELECT 
            CASE 
                WHEN cf.rating >= 4.5 THEN '4.5-5.0 (Excellent)'
                WHEN cf.rating >= 3.5 THEN '3.5-4.5 (Good)'
                WHEN cf.rating >= 2.5 THEN '2.5-3.5 (Average)'
                WHEN cf.rating >= 1.5 THEN '1.5-2.5 (Poor)'
                ELSE '1.0-1.5 (Very Poor)'
            END as ratingRange,
            COUNT(cf.id) as count,
            ROUND((COUNT(cf.id)::numeric / SUM(COUNT(cf.id)) OVER () * 100), 2) as percentage,
            ROUND(AVG(cf.rating)::numeric, 2) as avgRatingInRange
        FROM complaint_feedback cf
        JOIN complaint c ON cf.complaint_id = c.id
        WHERE c.block_id = :blockId AND cf.created_at BETWEEN :startDate AND :endDate
        GROUP BY ratingRange
        ORDER BY avgRatingInRange DESC
        """, nativeQuery = true)
    List<FeedbackRatingDistributionDto> getFeedbackRatingDistribution(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 9: Category-wise Feedback Analysis
     */
    @Query(value = """
        SELECT 
            c.category,
            ROUND(AVG(cf.rating)::numeric, 2) as avgRating,
            PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY cf.rating) as medianRating,
            ROUND(STDDEV(cf.rating)::numeric, 2) as stdDev,
            MIN(cf.rating) as minRating,
            MAX(cf.rating) as maxRating,
            COUNT(cf.id) as feedbackCount
        FROM complaint_feedback cf
        JOIN complaint c ON cf.complaint_id = c.id
        WHERE c.block_id = :blockId AND cf.created_at BETWEEN :startDate AND :endDate
        GROUP BY c.category
        HAVING COUNT(cf.id) >= 3
        ORDER BY avgRating DESC
        """, nativeQuery = true)
    List<CategoryFeedbackAnalysisDto> getCategoryFeedbackAnalysis(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 10: Sub-Complaint Origin Analysis
     */
    @Query(value = """
        SELECT 
            d.name as originDepartment,
            COUNT(sc.id) as totalSubComplaints,
            SUM(CASE WHEN sc.status = 'OPEN' THEN 1 ELSE 0 END) as openCount,
            SUM(CASE WHEN sc.status = 'IN_PROGRESS' THEN 1 ELSE 0 END) as inProgressCount,
            SUM(CASE WHEN sc.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedCount,
            SUM(CASE WHEN sc.status = 'CLOSED' THEN 1 ELSE 0 END) as closedCount
        FROM sub_complaint sc
        JOIN department d ON sc.origin_department_id = d.id
        JOIN complaint c ON sc.parent_complaint_id = c.id
        WHERE c.block_id = :blockId AND sc.created_at BETWEEN :startDate AND :endDate
        GROUP BY d.name
        ORDER BY totalSubComplaints DESC
        """, nativeQuery = true)
    List<SubComplaintOriginAnalysisDto> getSubComplaintOriginAnalysis(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 11: Sub-Complaint Assignment Response Time
     */
    @Query(value = """
        SELECT 
            d.name as targetDepartment,
            ROUND(AVG(EXTRACT(EPOCH FROM (sca.assigned_at - sca.created_at))/3600)::numeric, 2) as avgAssignmentTimeHours,
            PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY EXTRACT(EPOCH FROM (sca.assigned_at - sca.created_at))/3600) as medianAssignmentTimeHours,
            COUNT(sca.id) as totalAssignments,
            SUM(CASE WHEN EXTRACT(EPOCH FROM (sca.assigned_at - sca.created_at))/3600 <= 24 THEN 1 ELSE 0 END) as assignmentsWithin24h,
            SUM(CASE WHEN EXTRACT(EPOCH FROM (sca.assigned_at - sca.created_at))/3600 <= 48 THEN 1 ELSE 0 END) as assignmentsWithin48h
        FROM sub_complaint_assignment sca
        JOIN department d ON sca.target_department_id = d.id
        JOIN sub_complaint sc ON sca.sub_complaint_id = sc.id
        JOIN complaint c ON sc.parent_complaint_id = c.id
        WHERE c.block_id = :blockId AND sca.created_at BETWEEN :startDate AND :endDate AND sca.assigned_at IS NOT NULL
        GROUP BY d.name
        HAVING COUNT(sca.id) >= 1
        ORDER BY avgAssignmentTimeHours
        """, nativeQuery = true)
    List<SubComplaintAssignmentResponseDto> getSubComplaintAssignmentResponse(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 15: Workload Intensity Heatmap
     */
    @Query(value = """
        SELECT 
            TO_CHAR(c.created_at, 'Day') as dayOfWeek,
            EXTRACT(DOW FROM c.created_at) as dayNumber,
            EXTRACT(HOUR FROM c.created_at) as hourOfDay,
            COUNT(c.id) as complaintCount
        FROM complaint c
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY dayOfWeek, dayNumber, hourOfDay
        ORDER BY dayNumber, hourOfDay
        """, nativeQuery = true)
    List<WorkloadIntensityDto> getWorkloadIntensity(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 16: Staff Performance Distribution
     */
    @Query(value = """
        SELECT 
            u.username as staffName,
            COUNT(c.id) as assignedCount,
            SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedCount,
            ROUND((SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric / NULLIF(COUNT(c.id), 0) * 100), 2) as resolutionRate,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at))/3600)::numeric, 2) as avgResolutionHours,
            ROUND(AVG(EXTRACT(EPOCH FROM (c.assigned_at - c.created_at))/3600)::numeric, 2) as avgAssignmentTime
        FROM complaint c
        JOIN staff s ON c.assigned_to_id = s.id
        JOIN users u ON s.user_id = u.id
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate AND c.assigned_to_id IS NOT NULL
        GROUP BY u.username
        HAVING COUNT(c.id) >= 3
        ORDER BY resolutionRate DESC
        """, nativeQuery = true)
    List<StaffPerformanceDto> getStaffPerformance(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 17: Complaint Status Funnel
     */
    @Query(value = """
        WITH funnel AS (
            SELECT 'Total Complaints' as stage, COUNT(c.id) as count, 1 as sort_order
            FROM complaint c
            WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
            UNION ALL
            SELECT 'Assigned', COUNT(c.id), 2
            FROM complaint c
            WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate AND c.status IN ('ASSIGNED', 'RESOLVED', 'CLOSED')
            UNION ALL
            SELECT 'Resolved', COUNT(c.id), 3
            FROM complaint c
            WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate AND c.status IN ('RESOLVED', 'CLOSED')
            UNION ALL
            SELECT 'Closed', COUNT(c.id), 4
            FROM complaint c
            WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate AND c.status = 'CLOSED'
            UNION ALL
            SELECT 'With Feedback', COUNT(DISTINCT cf.complaint_id), 5
            FROM complaint_feedback cf
            JOIN complaint c ON cf.complaint_id = c.id
            WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        )
        SELECT 
            stage,
            count,
            ROUND((count::numeric / FIRST_VALUE(count) OVER (ORDER BY sort_order) * 100), 2) as percentage,
            ROUND((count::numeric / LAG(count) OVER (ORDER BY sort_order) * 100), 2) as conversionRate
        FROM funnel
        ORDER BY sort_order
        """, nativeQuery = true)
    List<ComplaintStatusFunnelDto> getComplaintStatusFunnel(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 18: Severity Escalation Pattern
     */
    @Query(value = """
        SELECT 
            COALESCE(c.severity, 'UNASSIGNED') as initialSeverity,
            c.status as currentStatus,
            COUNT(c.id) as count,
            ROUND((COUNT(c.id)::numeric / SUM(COUNT(c.id)) OVER () * 100), 2) as flowPercentage
        FROM complaint c
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        GROUP BY c.severity, c.status
        ORDER BY initialSeverity, currentStatus
        """, nativeQuery = true)
    List<SeverityEscalationPatternDto> getSeverityEscalationPattern(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 19: Inter-Department Collaboration Matrix
     */
    @Query(value = """
        SELECT 
            d1.name as originDepartment,
            d2.name as targetDepartment,
            COUNT(sca.id) as subComplaintCount,
            ROUND(AVG(EXTRACT(EPOCH FROM (sca.resolved_at - sca.created_at))/3600)::numeric, 2) as avgResolutionHours
        FROM sub_complaint_assignment sca
        JOIN sub_complaint sc ON sca.sub_complaint_id = sc.id
        JOIN department d1 ON sc.origin_department_id = d1.id
        JOIN department d2 ON sca.target_department_id = d2.id
        JOIN complaint c ON sc.parent_complaint_id = c.id
        WHERE c.block_id = :blockId AND sca.created_at BETWEEN :startDate AND :endDate
        GROUP BY d1.name, d2.name
        HAVING COUNT(sca.id) >= 1
        ORDER BY subComplaintCount DESC
        """, nativeQuery = true)
    List<InterDepartmentCollaborationDto> getInterDepartmentCollaboration(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Query 20: Predictive Performance Indicators
     */
    @Query(value = """
        SELECT 
            ROUND(CAST((COUNT(c.id)::numeric / NULLIF(DATE_PART('day', CAST(:endDate AS timestamp) - CAST(:startDate AS timestamp)) + 1, 0)) AS numeric), 2) as avgNewComplaintsPerDay,
            ROUND(CAST((SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric / NULLIF(COUNT(c.id), 0) * 100) AS numeric), 2) as avgResolutionRate,
            ROUND(CAST((COUNT(DISTINCT rc.parent_complaint_id)::numeric / NULLIF(COUNT(DISTINCT c.id), 0) * 100) AS numeric), 2) as avgReopenRate,
            ROUND(CAST(AVG(cf.rating) AS numeric), 2) as avgFeedbackScore,
            ROUND(CAST((COUNT(c.id)::numeric / NULLIF((SELECT COUNT(DISTINCT s.id) FROM staff s WHERE s.block_id = :blockId), 0)) AS numeric), 2) as workloadPerStaff,
            ROUND(CAST((SUM(CASE WHEN c.assigned_to_id IS NULL THEN 1 ELSE 0 END)::numeric / NULLIF(COUNT(c.id), 0) * 100) AS numeric), 2) as unassignedComplaintRatio
        FROM complaint c
        LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id AND cf.created_at BETWEEN :startDate AND :endDate
        LEFT JOIN reopen_complaint rc ON c.id = rc.parent_complaint_id AND rc.created_at BETWEEN :startDate AND :endDate
        WHERE c.block_id = :blockId AND c.created_at BETWEEN :startDate AND :endDate
        """, nativeQuery = true)
    Optional<PredictivePerformanceIndicatorsDto> getPredictivePerformanceIndicators(
        @Param("blockId") Long blockId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
