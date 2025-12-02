package com.visioners.civic.da_analysis.service;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class AnalyticsQueryRegistry {

    private final Map<String, String> queries = new HashMap<>();

    public AnalyticsQueryRegistry() {
        initializeQueries();
    }

    private void initializeQueries() {
        // Query 1: District KPI Metrics - FIXED
        queries.put("district_kpi_metrics", """
            SELECT 
                COUNT(*) AS total_complaints,
                SUM(CASE WHEN status = 'OPEN' THEN 1 ELSE 0 END) AS open_complaints,
                SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_complaints,
                SUM(CASE WHEN status = 'ASSIGNED' THEN 1 ELSE 0 END) AS in_progress_complaints,
                CAST(ROUND(CAST(COALESCE(
                    SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric * 100.0 
                    / NULLIF(COUNT(CASE WHEN status IN ('RESOLVED', 'ASSIGNED', 'CLOSED') THEN 1 END), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS resolution_rate,
                CAST(ROUND(CAST(COALESCE(
                    AVG(EXTRACT(EPOCH FROM (resolved_at - assigned_at)) / 3600) FILTER (WHERE status = 'RESOLVED'), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                CAST(ROUND(CAST(COALESCE(
                    AVG(EXTRACT(EPOCH FROM (assigned_at - created_at)) / 3600) FILTER (WHERE assigned_at IS NOT NULL), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_assignment_hours,
                COALESCE(SUM(reopen_count), 0) AS total_reopens,
                COALESCE(COUNT(DISTINCT CASE WHEN reopen_count > 0 THEN id END), 0) AS complaints_reopened,
                CAST(ROUND(CAST(COALESCE(
                    (SELECT AVG(rating) FROM complaint_feedback cf 
                     JOIN complaint c2 ON cf.complaint_id = c2.id
                     WHERE c2.district_id = ? AND cf.created_at BETWEEN ? AND ?), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_feedback_rating,
                COUNT(CASE WHEN severity = 'HIGH' THEN 1 END) AS high_severity,
                COUNT(CASE WHEN severity = 'MEDIUM' THEN 1 END) AS medium_severity,
                COUNT(CASE WHEN severity = 'LOW' THEN 1 END) AS low_severity
            FROM complaint c
            WHERE district_id = ? AND created_at BETWEEN ? AND ?
            """);

        // Query 2: Department Performance Comparison - FIXED with CTE
        queries.put("department_performance_comparison", """
            WITH dept_complaints AS (
                SELECT 
                    d.id AS dept_id,
                    d.name AS department_name,
                    b.name AS block_name,
                    COUNT(c.id) AS total_complaints,
                    SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_complaints,
                    SUM(CASE WHEN c.status = 'OPEN' THEN 1 ELSE 0 END) AS pending_complaints,
                    COUNT(CASE WHEN c.status IN ('RESOLVED', 'ASSIGNED', 'CLOSED') THEN 1 END) AS actionable_complaints,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED') AS avg_resolution_hours_raw,
                    COALESCE(SUM(c.reopen_count), 0) AS total_reopens,
                    COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity_count
                FROM complaint c
                JOIN department d ON c.department_id = d.id
                JOIN block b ON d.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ? AND c.department_id IS NOT NULL
                GROUP BY d.id, d.name, b.name
            ),
            dept_feedback AS (
                SELECT 
                    c2.department_id,
                    AVG(cf.rating) AS avg_rating
                FROM complaint_feedback cf
                JOIN complaint c2 ON cf.complaint_id = c2.id
                JOIN block b2 ON c2.block_id = b2.id
                WHERE b2.district_id = ? AND cf.created_at BETWEEN ? AND ?
                GROUP BY c2.department_id
            ),
            dept_sub_complaints AS (
                SELECT 
                    sc.origin_department_id,
                    COUNT(DISTINCT sc.id) AS sub_complaints_originated
                FROM sub_complaint sc
                JOIN department d ON sc.origin_department_id = d.id
                JOIN block b ON d.block_id = b.id
                WHERE b.district_id = ?
                GROUP BY sc.origin_department_id
            )
            SELECT 
                dc.department_name,
                dc.block_name,
                dc.total_complaints,
                dc.resolved_complaints,
                dc.pending_complaints,
                CAST(ROUND(CAST(COALESCE(
                    dc.resolved_complaints::numeric * 100.0 / NULLIF(dc.actionable_complaints, 0), 0
                ) AS numeric), 2) AS numeric) AS resolution_rate,
                CAST(ROUND(CAST(COALESCE(dc.avg_resolution_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                CAST(ROUND(CAST(COALESCE(df.avg_rating, 0) AS numeric), 2) AS numeric) AS avg_feedback_rating,
                CAST(ROUND(CAST(COALESCE(
                    dc.total_reopens::numeric * 100.0 / NULLIF(dc.total_complaints, 0), 0
                ) AS numeric), 2) AS numeric) AS reopen_rate_percentage,
                dc.total_reopens,
                COALESCE(dsc.sub_complaints_originated, 0) AS sub_complaints_originated,
                dc.high_severity_count
            FROM dept_complaints dc
            LEFT JOIN dept_feedback df ON dc.dept_id = df.department_id
            LEFT JOIN dept_sub_complaints dsc ON dc.dept_id = dsc.origin_department_id
            ORDER BY resolution_rate DESC, total_complaints DESC
            """);
        // Query 3: Block-wise Analysis - FIXED with CTE
        queries.put("block_wise_analysis", """
            WITH block_dept_complaints AS (
                SELECT 
                    b.id AS block_id,
                    b.name AS block_name,
                    d.id AS dept_id,
                    d.name AS department_name,
                    COUNT(c.id) AS complaint_count,
                    SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_count,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED') AS avg_resolution_hours_raw,
                    COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity_count,
                    COALESCE(SUM(c.reopen_count), 0) AS total_reopens
                FROM complaint c
                JOIN department d ON c.department_id = d.id
                JOIN block b ON d.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY b.id, b.name, d.id, d.name
            ),
            block_dept_feedback AS (
                SELECT 
                    c2.department_id,
                    AVG(cf.rating) AS avg_rating
                FROM complaint_feedback cf
                JOIN complaint c2 ON cf.complaint_id = c2.id
                JOIN block b2 ON c2.block_id = b2.id
                WHERE b2.district_id = ? AND cf.created_at BETWEEN ? AND ?
                GROUP BY c2.department_id
            )
            SELECT 
                bdc.block_name,
                bdc.department_name,
                bdc.complaint_count,
                bdc.resolved_count,
                CAST(ROUND(CAST(COALESCE(
                    bdc.resolved_count::numeric * 100.0 / NULLIF(bdc.complaint_count, 0), 0
                ) AS numeric), 2) AS numeric) AS resolution_rate,
                CAST(ROUND(CAST(COALESCE(bdc.avg_resolution_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                bdc.high_severity_count,
                bdc.total_reopens,
                CAST(ROUND(CAST(COALESCE(bdf.avg_rating, 0) AS numeric), 2) AS numeric) AS avg_feedback
            FROM block_dept_complaints bdc
            LEFT JOIN block_dept_feedback bdf ON bdc.dept_id = bdf.department_id
            ORDER BY bdc.block_name, bdc.complaint_count DESC
            """);

        // Query 4: Category-wise Analysis - FIXED
        queries.put("complaint_category_analysis", """
            WITH total_count AS (
                SELECT COUNT(*) AS total FROM complaint c2 
                JOIN block b2 ON c2.block_id = b2.id 
                WHERE b2.district_id = ? AND c2.created_at BETWEEN ? AND ?
            )
            SELECT 
                c.category,
                c.sub_category,
                COUNT(c.id) AS complaint_count,
                CAST(ROUND(CAST(COALESCE(
                    COUNT(c.id)::numeric * 100.0 / NULLIF((SELECT total FROM total_count), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS percentage_of_total,
                SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_count,
                CAST(ROUND(CAST(COALESCE(
                    SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric * 100.0 
                    / NULLIF(COUNT(c.id), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS resolution_rate,
                CAST(ROUND(CAST(COALESCE(
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                    FILTER (WHERE c.status = 'RESOLVED'), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity_count,
                COALESCE(SUM(c.reopen_count), 0) AS total_reopens
            FROM complaint c
            JOIN block b ON c.block_id = b.id
            WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
            GROUP BY c.category, c.sub_category
            ORDER BY complaint_count DESC
            """);

        // Query 5: Daily Trend Analysis - FIXED
        queries.put("daily_trend_analysis", """
            SELECT 
                DATE(c.created_at) AS complaint_date,
                TO_CHAR(c.created_at, 'Day') AS day_of_week,
                COUNT(*) AS total_complaints,
                SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS resolved_count,
                SUM(CASE WHEN c.status = 'OPEN' THEN 1 ELSE 0 END) AS open_count,
                CAST(ROUND(CAST(COALESCE(
                    SUM(CASE WHEN c.status = 'RESOLVED' THEN 1 ELSE 0 END)::numeric * 100.0 
                    / NULLIF(COUNT(*), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS daily_resolution_rate,
                COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity,
                CAST(ROUND(CAST(COALESCE(
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                    FILTER (WHERE c.status = 'RESOLVED'), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_resolution_hours
            FROM complaint c
            JOIN block b ON c.block_id = b.id
            WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
            GROUP BY DATE(c.created_at), TO_CHAR(c.created_at, 'Day')
            ORDER BY complaint_date
            """);

        // Query 6: Reopen Analysis - FIXED (using note instead of reason)
        queries.put("reopen_analysis", """
            WITH reopen_stats AS (
                SELECT 
                    COALESCE(d.name, 'No Department') AS department_name,
                    COUNT(DISTINCT c.id) AS total_complaints,
                    COUNT(DISTINCT CASE WHEN c.reopen_count > 0 THEN c.id END) AS reopened_complaints,
                    COALESCE(SUM(c.reopen_count), 0) AS total_reopen_instances,
                    STRING_AGG(DISTINCT CASE WHEN rc.note IS NOT NULL THEN LEFT(rc.note, 50) END, '; ') AS common_reasons
                FROM complaint c
                LEFT JOIN reopen_complaint rc ON c.id = rc.parent_complaint_id
                LEFT JOIN department d ON c.department_id = d.id
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY d.id, d.name
            )
            SELECT 
                department_name,
                total_complaints,
                reopened_complaints,
                total_reopen_instances,
                CAST(ROUND(CAST(COALESCE(
                    reopened_complaints::numeric * 100.0 / NULLIF(total_complaints, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS percentage_reopened,
                CAST(ROUND(CAST(COALESCE(
                    total_reopen_instances::numeric / NULLIF(reopened_complaints, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_reopens_per_complaint,
                common_reasons
            FROM reopen_stats
            ORDER BY total_reopen_instances DESC, percentage_reopened DESC
            """);

        // Query 7: Feedback Analysis - FIXED
        queries.put("feedback_analysis", """
            WITH feedback_stats AS (
                SELECT 
                    COALESCE(d.name, 'No Department') AS department_name,
                    COUNT(DISTINCT cf.id) AS total_feedbacks,
                    AVG(cf.rating) AS avg_rating_raw,
                    COUNT(DISTINCT CASE WHEN cf.rating >= 4 THEN cf.id END) AS positive_feedbacks,
                    COUNT(DISTINCT CASE WHEN cf.rating <= 2 THEN cf.id END) AS negative_feedbacks
                FROM complaint_feedback cf
                JOIN complaint c ON cf.complaint_id = c.id
                LEFT JOIN department d ON c.department_id = d.id
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND cf.created_at BETWEEN ? AND ?
                GROUP BY d.id, d.name
            )
            SELECT 
                department_name,
                COALESCE(total_feedbacks, 0) AS total_feedbacks,
                CAST(ROUND(CAST(COALESCE(avg_rating_raw, 0) AS numeric), 2) AS numeric) AS avg_rating,
                COALESCE(positive_feedbacks, 0) AS positive_feedbacks,
                COALESCE(negative_feedbacks, 0) AS negative_feedbacks,
                CAST(ROUND(CAST(COALESCE(
                    positive_feedbacks::numeric * 100.0 / NULLIF(total_feedbacks, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS positive_percentage,
                CAST(ROUND(CAST(COALESCE(
                    negative_feedbacks::numeric * 100.0 / NULLIF(total_feedbacks, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS negative_percentage
            FROM feedback_stats
            ORDER BY avg_rating DESC, total_feedbacks DESC
            """);

        // Query 8: Sub-complaint Analysis - FIXED (corrected column names)
        queries.put("sub_complaint_analysis", """
            WITH sub_complaint_stats AS (
                SELECT 
                    d.name AS origin_department,
                    COUNT(DISTINCT sc.id) AS sub_complaints_created,
                    COUNT(DISTINCT CASE WHEN sc.status IN ('RESOLVED', 'CLOSED') THEN sc.id END) AS sub_complaints_resolved,
                    COUNT(DISTINCT sca.target_department_id) AS departments_involved,
                    AVG(EXTRACT(EPOCH FROM (sca.resolved_at - sca.assigned_at)) / 3600) 
                        FILTER (WHERE sca.status = 'RESOLVED') AS avg_resolution_hours_raw
                FROM sub_complaint sc
                JOIN department d ON sc.origin_department_id = d.id
                LEFT JOIN sub_complaint_assignment sca ON sc.id = sca.sub_complaint_id
                JOIN block b ON d.block_id = b.id
                WHERE b.district_id = ? AND sc.created_at BETWEEN ? AND ?
                GROUP BY d.id, d.name
            )
            SELECT 
                origin_department,
                COALESCE(sub_complaints_created, 0) AS sub_complaints_created,
                COALESCE(sub_complaints_resolved, 0) AS sub_complaints_resolved,
                COALESCE(departments_involved, 0) AS departments_involved,
                CAST(ROUND(CAST(COALESCE(
                    sub_complaints_resolved::numeric * 100.0 / NULLIF(sub_complaints_created, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS resolution_rate,
                CAST(ROUND(CAST(COALESCE(avg_resolution_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_hours
            FROM sub_complaint_stats
            ORDER BY sub_complaints_created DESC
            """);

        // Query 9: Response Time Analysis - FIXED
        queries.put("response_time_analysis", """
            WITH time_stats AS (
                SELECT 
                    d.name AS department_name,
                    EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600 AS resolution_hours,
                    c.severity
                FROM complaint c
                JOIN department d ON c.department_id = d.id
                JOIN block b ON d.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ? 
                      AND c.status = 'RESOLVED' AND c.resolved_at IS NOT NULL AND c.assigned_at IS NOT NULL
            )
            SELECT 
                department_name,
                COUNT(*) AS total_resolved,
                CAST(ROUND(CAST(COALESCE(AVG(resolution_hours), 0) AS numeric), 2) AS numeric) AS mean_resolution_hours,
                CAST(ROUND(CAST(COALESCE(
                    PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY resolution_hours), 
                    0
                ) AS numeric), 2) AS numeric) AS median_resolution_hours,
                CAST(ROUND(CAST(COALESCE(
                    PERCENTILE_CONT(0.25) WITHIN GROUP (ORDER BY resolution_hours), 
                    0
                ) AS numeric), 2) AS numeric) AS q1_resolution_hours,
                CAST(ROUND(CAST(COALESCE(
                    PERCENTILE_CONT(0.75) WITHIN GROUP (ORDER BY resolution_hours), 
                    0
                ) AS numeric), 2) AS numeric) AS q3_resolution_hours,
                CAST(ROUND(CAST(COALESCE(MIN(resolution_hours), 0) AS numeric), 2) AS numeric) AS min_resolution_hours,
                CAST(ROUND(CAST(COALESCE(MAX(resolution_hours), 0) AS numeric), 2) AS numeric) AS max_resolution_hours
            FROM time_stats
            GROUP BY department_name
            ORDER BY mean_resolution_hours
            """);

        // Query 10: Community Engagement Analysis - FIXED
        queries.put("community_engagement_analysis", """
            SELECT 
                c.complaint_id,
                LEFT(COALESCE(c.description, ''), 100) AS description_summary,
                COALESCE(d.name, 'Unassigned') AS department_name,
                b.name AS block_name,
                c.status,
                COUNT(DISTINCT cs.user_id) AS total_supporters,
                COUNT(DISTINCT cc.id) AS total_comments,
                CAST(ROUND(CAST(COALESCE(cf.rating, 0) AS numeric), 2) AS numeric) AS feedback_rating
            FROM complaint c
            LEFT JOIN community_support cs ON c.id = cs.complaint_id
            LEFT JOIN community_comment cc ON c.id = cc.complaint_id
            LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id
            LEFT JOIN department d ON c.department_id = d.id
            JOIN block b ON c.block_id = b.id
            WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
            GROUP BY c.id, c.complaint_id, c.description, d.name, b.name, c.status, cf.rating
            HAVING COUNT(DISTINCT cs.user_id) > 0 OR COUNT(DISTINCT cc.id) > 0
            ORDER BY total_supporters DESC, total_comments DESC
            """);

        // Query 11: Staff Workload Analysis - FIXED
        // Query 11: Staff Workload Analysis - COMPLETELY REWRITTEN
        queries.put("staff_workload_analysis", """
            WITH staff_complaints AS (
                SELECT 
                    s.id AS staff_id,
                    s.user_id,
                    d.name AS department_name,
                    b.name AS block_name,
                    COUNT(DISTINCT c.id) AS assigned_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'RESOLVED' THEN c.id END) AS resolved_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'ASSIGNED' THEN c.id END) AS active_complaints,
                    COUNT(DISTINCT CASE WHEN c.severity = 'HIGH' THEN c.id END) AS high_severity_assigned,
                    COUNT(DISTINCT CASE WHEN c.severity = 'MEDIUM' THEN c.id END) AS medium_severity_assigned,
                    COUNT(DISTINCT CASE WHEN c.severity = 'LOW' THEN c.id END) AS low_severity_assigned,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED') AS avg_resolution_time_hours_raw
                FROM staff s
                LEFT JOIN complaint c ON s.id = c.assigned_to_id 
                    AND c.created_at BETWEEN ? AND ?
                LEFT JOIN department d ON s.department_id = d.id
                LEFT JOIN block b ON (s.block_id IS NOT NULL AND s.block_id = b.id) 
                    OR (s.block_id IS NULL AND d.block_id = b.id)
                WHERE s.district_id = ?
                GROUP BY s.id, s.user_id, d.name, b.name
            ),
            staff_sub_complaints AS (
                SELECT 
                    sca.assigned_to_staff_id AS staff_id,
                    COUNT(DISTINCT sca.id) AS assigned_sub_complaints,
                    COUNT(DISTINCT CASE WHEN sca.status IN ('RESOLVED', 'CLOSED') THEN sca.id END) AS resolved_sub_complaints
                FROM sub_complaint_assignment sca
                JOIN sub_complaint sc ON sca.sub_complaint_id = sc.id
                WHERE sc.created_at BETWEEN ? AND ?
                GROUP BY sca.assigned_to_staff_id
            ),
            user_info AS (
                SELECT 
                    u.id AS user_id,
                    u.username AS staff_name
                FROM users u
            )
            SELECT 
                COALESCE(ui.staff_name, 'Unknown') AS staff_name,
                COALESCE(sc.department_name, 'No Department') AS department_name,
                COALESCE(sc.block_name, 'Unknown') AS block_name,
                COALESCE(sc.assigned_complaints, 0) AS assigned_complaints,
                COALESCE(sc.resolved_complaints, 0) AS resolved_complaints,
                COALESCE(sc.active_complaints, 0) AS active_complaints,
                CAST(ROUND(CAST(COALESCE(
                    CASE 
                        WHEN sc.assigned_complaints > 0 
                        THEN sc.resolved_complaints::numeric * 100.0 / sc.assigned_complaints
                        ELSE 0 
                    END, 0
                ) AS numeric), 2) AS numeric) AS personal_resolution_rate,
                CAST(ROUND(CAST(COALESCE(sc.avg_resolution_time_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_time_hours,
                COALESCE(ssc.assigned_sub_complaints, 0) AS assigned_sub_complaints,
                COALESCE(ssc.resolved_sub_complaints, 0) AS resolved_sub_complaints,
                CAST(ROUND(CAST(COALESCE(
                    (COALESCE(sc.assigned_complaints, 0) * 0.4 + 
                     COALESCE(ssc.assigned_sub_complaints, 0) * 0.3 + 
                     COALESCE(sc.high_severity_assigned, 0) * 0.3) / 
                    GREATEST(COALESCE(sc.assigned_complaints, 0) + COALESCE(ssc.assigned_sub_complaints, 0), 1)
                ) AS numeric), 2) AS numeric) AS workload_score,
                COALESCE(sc.high_severity_assigned, 0) AS high_severity_assigned,
                COALESCE(sc.medium_severity_assigned, 0) AS medium_severity_assigned,
                COALESCE(sc.low_severity_assigned, 0) AS low_severity_assigned
            FROM staff_complaints sc
            LEFT JOIN staff_sub_complaints ssc ON sc.staff_id = ssc.staff_id
            LEFT JOIN user_info ui ON sc.user_id = ui.user_id
            WHERE sc.assigned_complaints > 0 OR ssc.assigned_sub_complaints > 0
            ORDER BY workload_score DESC, assigned_complaints DESC
            """);
        initializeFinalQueries();
    }

    private void initializeFinalQueries() {
        // Query 12: Severity Trend Analysis - FIXED
        queries.put("severity_trend_analysis", """
            WITH severity_stats AS (
                SELECT 
                    DATE(c.created_at) AS date,
                    TO_CHAR(c.created_at, 'Day') AS day_of_week,
                    COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity_count,
                    COUNT(CASE WHEN c.severity = 'MEDIUM' THEN 1 END) AS medium_severity_count,
                    COUNT(CASE WHEN c.severity = 'LOW' THEN 1 END) AS low_severity_count,
                    COUNT(*) AS total_complaints,
                    SUM(CASE 
                        WHEN c.severity = 'HIGH' THEN 3
                        WHEN c.severity = 'MEDIUM' THEN 2
                        WHEN c.severity = 'LOW' THEN 1
                        ELSE 0
                    END) AS severity_weight_sum,
                    SUM(CASE WHEN c.severity = 'HIGH' AND c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS high_resolved,
                    SUM(CASE WHEN c.severity = 'MEDIUM' AND c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS medium_resolved,
                    SUM(CASE WHEN c.severity = 'LOW' AND c.status = 'RESOLVED' THEN 1 ELSE 0 END) AS low_resolved
                FROM complaint c
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY DATE(c.created_at), TO_CHAR(c.created_at, 'Day')
            )
            SELECT 
                date,
                TRIM(day_of_week) AS day_of_week,
                high_severity_count,
                medium_severity_count,
                low_severity_count,
                total_complaints,
                CAST(ROUND(CAST(COALESCE(
                    severity_weight_sum::numeric / NULLIF(total_complaints, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS daily_severity_index,
                CAST(ROUND(CAST(COALESCE(
                    high_resolved::numeric * 100.0 / NULLIF(high_severity_count, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS high_severity_resolution_rate,
                CAST(ROUND(CAST(COALESCE(
                    medium_resolved::numeric * 100.0 / NULLIF(medium_severity_count, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS medium_severity_resolution_rate,
                CAST(ROUND(CAST(COALESCE(
                    low_resolved::numeric * 100.0 / NULLIF(low_severity_count, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS low_severity_resolution_rate
            FROM severity_stats
            ORDER BY date
            """);

        // Query 13: Cross Department Comparison - FIXED (reduced parameters)
        queries.put("cross_department_comparison", """
            WITH department_stats AS (
                SELECT 
                    d.id AS department_id,
                    d.name AS department_name,
                    b.name AS block_name,
                    COUNT(DISTINCT CASE WHEN c.created_at BETWEEN ? AND ? THEN c.id END) AS total_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'RESOLVED' AND c.created_at BETWEEN ? AND ? THEN c.id END) AS resolved_complaints,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED' AND c.created_at BETWEEN ? AND ?) AS avg_resolution_hours_raw,
                    AVG(cf.rating) FILTER (WHERE cf.created_at BETWEEN ? AND ?) AS avg_feedback_rating_raw,
                    COALESCE(SUM(CASE WHEN c.created_at BETWEEN ? AND ? THEN c.reopen_count ELSE 0 END), 0) AS total_reopens,
                    COUNT(DISTINCT CASE WHEN sc.created_at BETWEEN ? AND ? THEN sc.id END) AS sub_complaints_originated
                FROM department d
                JOIN block b ON d.block_id = b.id
                LEFT JOIN complaint c ON d.id = c.department_id
                LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id
                LEFT JOIN sub_complaint sc ON d.id = sc.origin_department_id
                WHERE b.district_id = ?
                GROUP BY d.id, d.name, b.name
            )
            SELECT 
                department_name,
                block_name,
                COALESCE(total_complaints, 0) AS total_complaints,
                COALESCE(resolved_complaints, 0) AS resolved_complaints,
                CAST(ROUND(CAST(COALESCE(
                    (COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0)) * 0.3 +
                    (CASE WHEN avg_resolution_hours_raw IS NOT NULL THEN 
                        GREATEST(0, 100 - (avg_resolution_hours_raw * 2)) 
                     ELSE 50 END) * 0.25 +
                    COALESCE(avg_feedback_rating_raw * 20, 50) * 0.25 +
                    (CASE WHEN COALESCE(total_reopens, 0) > 0 THEN 
                        GREATEST(0, 100 - (COALESCE(total_reopens, 0) * 10))
                     ELSE 100 END) * 0.1 +
                    (CASE WHEN COALESCE(sub_complaints_originated, 0) > 0 THEN 30 ELSE 70 END) * 0.1, 
                    0
                ) AS numeric), 2) AS numeric) AS overall_performance_score,
                CAST(ROUND(CAST(COALESCE(
                    COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS resolution_score,
                CAST(ROUND(CAST(COALESCE(
                    CASE WHEN avg_resolution_hours_raw IS NOT NULL THEN 
                        GREATEST(0, 100 - (avg_resolution_hours_raw * 2)) 
                    ELSE 50 END, 
                    50
                ) AS numeric), 2) AS numeric) AS efficiency_score,
                CAST(ROUND(CAST(COALESCE(COALESCE(avg_feedback_rating_raw, 0) * 20, 50) AS numeric), 2) AS numeric) AS quality_score,
                CAST(ROUND(CAST(COALESCE(
                    CASE WHEN COALESCE(total_reopens, 0) > 0 THEN 
                        GREATEST(0, 100 - (COALESCE(total_reopens, 0) * 10))
                    ELSE 100 END, 
                    100
                ) AS numeric), 2) AS numeric) AS sustainability_score,
                CASE 
                    WHEN CAST(ROUND(CAST(COALESCE(
                        COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0), 
                        0
                    ) AS numeric), 2) AS numeric) >= 80 THEN 'Excellent'
                    WHEN CAST(ROUND(CAST(COALESCE(
                        COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0), 
                        0
                    ) AS numeric), 2) AS numeric) >= 60 THEN 'Good'
                    WHEN CAST(ROUND(CAST(COALESCE(
                        COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0), 
                        0
                    ) AS numeric), 2) AS numeric) >= 40 THEN 'Average'
                    ELSE 'Needs Improvement'
                END AS performance_category
            FROM department_stats
            WHERE COALESCE(total_complaints, 0) > 0
            ORDER BY overall_performance_score DESC
            """);

        initializeComplexQueries();
    }

            private void initializeComplexQueries() {
        // Query 19: Complaint Escalation Analysis - FIXED
        queries.put("complaint_escalation_analysis", """
            WITH complaint_hierarchy AS (
                SELECT 
                    c.id,
                    c.category,
                    c.severity,
                    c.status,
                    d.name AS primary_department,
                    COUNT(DISTINCT sc.id) AS sub_complaint_count,
                    COUNT(DISTINCT rc.id) AS reopen_count,
                    COUNT(DISTINCT cs.user_id) AS community_support_count,
                    COUNT(DISTINCT cc.id) AS comment_count,
                    COUNT(DISTINCT cf.id) AS feedback_count,
                    CASE 
                        WHEN COUNT(DISTINCT sc.id) > 0 OR COUNT(DISTINCT rc.id) > 0 
                        THEN 'Escalated'
                        ELSE 'Simple'
                    END AS escalation_level,
                    EXTRACT(EPOCH FROM (c.resolved_at - c.created_at)) / 3600 AS total_resolution_hours_raw
                FROM complaint c
                LEFT JOIN sub_complaint sc ON c.id = sc.parent_complaint_id
                LEFT JOIN reopen_complaint rc ON c.id = rc.parent_complaint_id
                LEFT JOIN community_support cs ON c.id = cs.complaint_id
                LEFT JOIN community_comment cc ON c.id = cc.complaint_id
                LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id
                LEFT JOIN department d ON c.department_id = d.id
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY c.id, c.category, c.severity, c.status, d.name, c.resolved_at, c.created_at
            )
            SELECT 
                category,
                severity,
                escalation_level,
                COALESCE(primary_department, 'Unassigned') AS primary_department,
                COUNT(*) AS complaint_count,
                SUM(sub_complaint_count) AS total_sub_complaints,
                SUM(reopen_count) AS total_reopens,
                SUM(community_support_count) AS total_supporters,
                SUM(comment_count) AS total_comments,
                SUM(feedback_count) AS total_feedbacks,
                CAST(ROUND(CAST(COALESCE(
                    SUM(sub_complaint_count)::numeric / NULLIF(COUNT(*), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_sub_complaints_per_case,
                CAST(ROUND(CAST(COALESCE(
                    SUM(reopen_count)::numeric / NULLIF(COUNT(*), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_reopens_per_case,
                CAST(ROUND(CAST(COALESCE(
                    AVG(total_resolution_hours_raw) FILTER (WHERE status = 'RESOLVED'), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                CAST(ROUND(CAST(COALESCE(
                    SUM(community_support_count)::numeric / NULLIF(COUNT(*), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_supporters_per_case,
                CAST(ROUND(CAST(COALESCE(
                    (SUM(sub_complaint_count) * 0.4 + 
                     SUM(reopen_count) * 0.3 + 
                     (CASE WHEN severity = 'HIGH' THEN COUNT(*) * 0.3 ELSE 0 END))::numeric 
                    / NULLIF(COUNT(*), 0), 
                    0
                ) AS numeric), 2) AS numeric) AS avg_complexity_score
            FROM complaint_hierarchy
            GROUP BY category, severity, escalation_level, primary_department
            ORDER BY complaint_count DESC, avg_complexity_score DESC
            """);

        // Query 20: Predictive Trend Analysis - FIXED
        queries.put("predictive_trend_analysis", """
            WITH daily_trends AS (
                SELECT 
                    DATE(c.created_at) AS complaint_date,
                    COUNT(*) AS daily_complaints,
                    COUNT(CASE WHEN severity = 'HIGH' THEN 1 END) AS high_severity_daily,
                    COUNT(CASE WHEN category = 'ROADS' THEN 1 END) AS road_complaints,
                    COUNT(CASE WHEN category = 'GARBAGE' THEN 1 END) AS garbage_complaints,
                    COUNT(CASE WHEN category = 'WATER_SUPPLY' THEN 1 END) AS water_complaints,
                    AVG(EXTRACT(EPOCH FROM (resolved_at - created_at)) / 3600) 
                        FILTER (WHERE status = 'RESOLVED') AS avg_resolution_hours_raw
                FROM complaint c
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY DATE(c.created_at)
            ),
            moving_averages AS (
                SELECT 
                    complaint_date,
                    daily_complaints,
                    high_severity_daily,
                    road_complaints,
                    garbage_complaints,
                    water_complaints,
                    AVG(daily_complaints) OVER (
                        ORDER BY complaint_date 
                        ROWS BETWEEN 6 PRECEDING AND CURRENT ROW
                    ) AS seven_day_ma_raw,
                    AVG(daily_complaints) OVER (
                        ORDER BY complaint_date 
                        ROWS BETWEEN 13 PRECEDING AND CURRENT ROW
                    ) AS fourteen_day_ma_raw,
                    CASE 
                        WHEN daily_complaints > COALESCE(
                            LAG(daily_complaints, 7) OVER (ORDER BY complaint_date), 
                            daily_complaints
                        ) THEN 'Increasing'
                        WHEN daily_complaints < COALESCE(
                            LAG(daily_complaints, 7) OVER (ORDER BY complaint_date), 
                            daily_complaints
                        ) THEN 'Decreasing'
                        ELSE 'Stable'
                    END AS weekly_trend,
                    EXTRACT(DOW FROM complaint_date) AS day_of_week
                FROM daily_trends
            )
            SELECT 
                complaint_date,
                EXTRACT(DOW FROM complaint_date) AS day_of_week_num,
                TO_CHAR(complaint_date, 'Day') AS day_of_week_name,
                daily_complaints,
                high_severity_daily,
                road_complaints,
                garbage_complaints,
                water_complaints,
                CAST(ROUND(CAST(COALESCE(seven_day_ma_raw, 0) AS numeric), 2) AS numeric) AS seven_day_moving_avg,
                CAST(ROUND(CAST(COALESCE(fourteen_day_ma_raw, 0) AS numeric), 2) AS numeric) AS fourteen_day_moving_avg,
                weekly_trend,
                CAST(ROUND(CAST(COALESCE(
                    ((daily_complaints - COALESCE(
                        LAG(daily_complaints, 7) OVER (ORDER BY complaint_date), 
                        daily_complaints
                    ))::numeric * 100.0 / 
                    NULLIF(COALESCE(
                        LAG(daily_complaints, 7) OVER (ORDER BY complaint_date), 
                        daily_complaints
                    ), 0)), 
                    0
                ) AS numeric), 2) AS numeric) AS weekly_growth_rate,
                CAST(ROUND(CAST(COALESCE(
                    (seven_day_ma_raw * 1.1), 
                    0
                ) AS numeric), 0) AS integer) AS projected_next_week,
                CAST(ROUND(CAST(COALESCE(
                    road_complaints::numeric * 100.0 / NULLIF(daily_complaints, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS road_complaints_percentage,
                CAST(ROUND(CAST(COALESCE(
                    garbage_complaints::numeric * 100.0 / NULLIF(daily_complaints, 0), 
                    0
                ) AS numeric), 2) AS numeric) AS garbage_complaints_percentage
            FROM moving_averages
            ORDER BY complaint_date
            """);

        // Query 22: Cost-Benefit Analysis - FIXED
        // Query 22: Cost-Benefit Analysis - SIMPLIFIED
        queries.put("cost_benefit_analysis", """
            WITH dept_stats AS (
                SELECT 
                    d.id AS department_id,
                    d.name AS department_name,
                    b.name AS block_name,
                    COUNT(DISTINCT c.id) AS total_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'RESOLVED' THEN c.id END) AS resolved_complaints,
                    COALESCE(SUM(c.reopen_count), 0) AS total_reopens,
                    COUNT(DISTINCT s.id) AS total_staff,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED') AS avg_resolution_hours_raw,
                    AVG(cf.rating) AS avg_feedback_rating_raw
                FROM department d
                JOIN block b ON d.block_id = b.id
                LEFT JOIN complaint c ON d.id = c.department_id 
                    AND c.created_at BETWEEN ? AND ?
                LEFT JOIN staff s ON d.id = s.department_id
                LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id 
                    AND cf.created_at BETWEEN ? AND ?
                WHERE b.district_id = ?
                GROUP BY d.id, d.name, b.id, b.name
            )
            SELECT 
                department_name,
                block_name,
                COALESCE(total_complaints, 0) AS total_complaints,
                COALESCE(total_staff, 0) AS total_staff,
                COALESCE(resolved_complaints, 0) AS resolved_complaints,
                COALESCE(total_reopens, 0) AS total_reopens,
                CAST(ROUND(CAST(COALESCE(avg_resolution_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                CAST(ROUND(CAST(COALESCE(avg_feedback_rating_raw, 0) AS numeric), 2) AS numeric) AS avg_feedback_rating,
                COALESCE(total_staff, 0) * COALESCE(total_complaints, 0) AS resource_cost_index,
                COALESCE(resolved_complaints, 0) * COALESCE(avg_feedback_rating_raw, 3) AS benefit_index,
                CAST(ROUND(CAST(COALESCE(
                    CASE 
                        WHEN COALESCE(total_staff, 0) * COALESCE(total_complaints, 0) > 0
                        THEN (COALESCE(resolved_complaints, 0) * COALESCE(avg_feedback_rating_raw, 3))::numeric / 
                             (COALESCE(total_staff, 0) * COALESCE(total_complaints, 0))
                        ELSE 0
                    END, 0
                ) AS numeric), 4) AS numeric) AS cost_benefit_ratio,
                CASE 
                    WHEN COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0) >= 80 
                    AND COALESCE(avg_resolution_hours_raw, 999) <= 48 
                    THEN 'Highly Efficient'
                    WHEN COALESCE(resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(total_complaints, 0), 0) >= 60 
                    AND COALESCE(avg_resolution_hours_raw, 999) <= 72 
                    THEN 'Moderately Efficient'
                    ELSE 'Needs Improvement'
                END AS efficiency_category,
                CAST(ROUND(CAST(COALESCE(
                    COALESCE(resolved_complaints, 0)::numeric / NULLIF(COALESCE(total_staff, 0), 0), 0
                ) AS numeric), 2) AS numeric) AS complaints_per_staff,
                CASE 
                    WHEN COALESCE(avg_resolution_hours_raw, 999) <= 24 
                    AND COALESCE(avg_feedback_rating_raw, 0) >= 4 THEN 'Fast & High Quality'
                    WHEN COALESCE(avg_resolution_hours_raw, 999) <= 24 
                    AND COALESCE(avg_feedback_rating_raw, 0) < 4 THEN 'Fast but Low Quality'
                    WHEN COALESCE(avg_resolution_hours_raw, 999) > 24 
                    AND COALESCE(avg_feedback_rating_raw, 0) >= 4 THEN 'Slow but High Quality'
                    ELSE 'Slow & Low Quality'
                END AS performance_quadrant
            FROM dept_stats
            WHERE COALESCE(total_complaints, 0) > 0
            ORDER BY cost_benefit_ratio DESC
            """);        // Query 23: Risk Assessment Matrix - FIXED
        queries.put("risk_assessment_matrix", """
            WITH risk_indicators AS (
                SELECT 
                    b.name AS block_name,
                    COALESCE(d.name, 'Unassigned') AS department_name,
                    c.category,
                    COUNT(*) AS complaint_count,
                    COUNT(CASE WHEN c.severity = 'HIGH' THEN 1 END) AS high_severity_count,
                    COUNT(CASE WHEN c.status = 'OPEN' THEN 1 END) AS open_count,
                    COUNT(CASE WHEN c.reopen_count > 0 THEN c.id END) AS reopened_count,
                    AVG(c.reopen_count) AS avg_reopen_count_raw,
                    AVG(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - c.created_at)) / 86400) 
                        FILTER (WHERE c.status = 'OPEN') AS avg_days_open_raw,
                    COUNT(DISTINCT CASE WHEN c.severity = 'HIGH' AND c.status = 'OPEN' THEN c.id END) 
                        AS high_severity_open_count
                FROM complaint c
                LEFT JOIN department d ON c.department_id = d.id
                JOIN block b ON c.block_id = b.id
                WHERE b.district_id = ? AND c.created_at BETWEEN ? AND ?
                GROUP BY b.id, b.name, d.id, d.name, c.category
            ),
            risk_calculation AS (
                SELECT 
                    block_name,
                    department_name,
                    category,
                    complaint_count,
                    high_severity_count,
                    open_count,
                    reopened_count,
                    CAST(ROUND(CAST(COALESCE(avg_reopen_count_raw, 0) AS numeric), 2) AS numeric) AS avg_reopen_count,
                    CAST(ROUND(CAST(COALESCE(avg_days_open_raw, 0) AS numeric), 2) AS numeric) AS avg_days_open,
                    high_severity_open_count,
                    CAST(ROUND(CAST(COALESCE(
                        (high_severity_count * 30 + 
                         open_count * 25 + 
                         reopened_count * 20 + 
                         COALESCE(avg_days_open_raw, 0) * 15 + 
                         high_severity_open_count * 10)::numeric 
                        / NULLIF(complaint_count, 0), 
                        0
                    ) AS numeric), 2) AS numeric) AS risk_score,
                    CAST(ROUND(CAST(COALESCE(
                        (high_severity_count * 3 + 
                         complaint_count * 1)::numeric, 
                        0
                    ) AS numeric), 2) AS numeric) AS impact_score,
                    CAST(ROUND(CAST(COALESCE(
                        (complaint_count * 0.5 + 
                         reopened_count * 0.5)::numeric, 
                        0
                    ) AS numeric), 2) AS numeric) AS probability_score
                FROM risk_indicators
                WHERE complaint_count > 0
            )
            SELECT 
                block_name,
                department_name,
                category,
                complaint_count,
                high_severity_count,
                open_count,
                reopened_count,
                avg_reopen_count,
                avg_days_open,
                high_severity_open_count,
                risk_score,
                impact_score,
                probability_score,
                CASE 
                    WHEN risk_score >= 70 THEN 'Critical Risk'
                    WHEN risk_score >= 50 THEN 'High Risk'
                    WHEN risk_score >= 30 THEN 'Medium Risk'
                    ELSE 'Low Risk'
                END AS risk_category,
                CASE 
                    WHEN high_severity_open_count > 0 AND avg_days_open > 7 THEN 'Immediate Attention'
                    WHEN high_severity_open_count > 0 THEN 'High Priority'
                    WHEN open_count > 5 AND avg_days_open > 14 THEN 'Medium Priority'
                    ELSE 'Regular Priority'
                END AS priority_level,
                CASE 
                    WHEN reopened_count > complaint_count * 0.3 THEN 'Improve Resolution Quality'
                    WHEN avg_days_open > 30 THEN 'Expedite Resolution Process'
                    WHEN high_severity_count > complaint_count * 0.4 THEN 'Increase Monitoring Frequency'
                    ELSE 'Maintain Current Process'
                END AS mitigation_recommendation
            FROM risk_calculation
            ORDER BY risk_score DESC, impact_score DESC
            """);

        // Query 24: Block Benchmarking Analysis - FIXED
        queries.put("block_benchmarking_analysis", """
            WITH block_performance AS (
                SELECT 
                    b.name AS block_name,
                    COUNT(DISTINCT CASE WHEN c.created_at BETWEEN ? AND ? THEN c.id END) AS total_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'RESOLVED' AND c.created_at BETWEEN ? AND ? THEN c.id END) AS resolved_complaints,
                    COUNT(DISTINCT CASE WHEN c.status = 'OPEN' AND c.created_at BETWEEN ? AND ? THEN c.id END) AS open_complaints,
                    AVG(EXTRACT(EPOCH FROM (c.resolved_at - c.assigned_at)) / 3600) 
                        FILTER (WHERE c.status = 'RESOLVED' AND c.created_at BETWEEN ? AND ?) AS avg_resolution_hours_raw,
                    AVG(cf.rating) FILTER (WHERE cf.created_at BETWEEN ? AND ?) AS avg_feedback_rating_raw,
                    COALESCE(SUM(CASE WHEN c.created_at BETWEEN ? AND ? THEN c.reopen_count ELSE 0 END), 0) AS total_reopens,
                    COUNT(DISTINCT CASE WHEN c.severity = 'HIGH' AND c.created_at BETWEEN ? AND ? THEN c.id END) AS high_severity_complaints,
                    COUNT(DISTINCT s.id) AS total_staff,
                    COUNT(DISTINCT CASE WHEN c.created_at BETWEEN ? AND ? THEN u.id END) AS active_citizens
                FROM block b
                LEFT JOIN complaint c ON b.id = c.block_id
                LEFT JOIN complaint_feedback cf ON c.id = cf.complaint_id
                LEFT JOIN staff s ON b.id = s.block_id
                LEFT JOIN users u ON c.raised_by_id = u.id
                WHERE b.district_id = ?
                GROUP BY b.id, b.name
            ),
            district_averages AS (
                SELECT 
                    AVG(COALESCE(total_complaints, 0)) AS district_avg_complaints,
                    AVG(COALESCE(resolved_complaints, 0)) AS district_avg_resolved,
                    AVG(COALESCE(open_complaints, 0)) AS district_avg_open,
                    AVG(COALESCE(avg_resolution_hours_raw, 0)) AS district_avg_resolution_hours,
                    AVG(COALESCE(avg_feedback_rating_raw, 0)) AS district_avg_rating,
                    AVG(COALESCE(total_reopens, 0)) AS district_avg_reopens
                FROM block_performance
            )
            SELECT 
                bp.block_name,
                COALESCE(bp.total_complaints, 0) AS total_complaints,
                COALESCE(bp.resolved_complaints, 0) AS resolved_complaints,
                COALESCE(bp.open_complaints, 0) AS open_complaints,
                CAST(ROUND(CAST(COALESCE(bp.avg_resolution_hours_raw, 0) AS numeric), 2) AS numeric) AS avg_resolution_hours,
                CAST(ROUND(CAST(COALESCE(bp.avg_feedback_rating_raw, 0) AS numeric), 2) AS numeric) AS avg_feedback_rating,
                bp.total_reopens,
                COALESCE(bp.high_severity_complaints, 0) AS high_severity_complaints,
                COALESCE(bp.total_staff, 0) AS total_staff,
                COALESCE(bp.active_citizens, 0) AS active_citizens,
                CAST(ROUND(CAST(COALESCE(
                    COALESCE(bp.total_complaints, 0)::numeric * 100.0 / NULLIF(da.district_avg_complaints, 0), 
                    100
                ) AS numeric), 2) AS numeric) AS complaint_volume_index,
                CAST(ROUND(CAST(COALESCE(
                    COALESCE(bp.resolved_complaints, 0)::numeric * 100.0 / NULLIF(da.district_avg_resolved, 0), 
                    100
                ) AS numeric), 2) AS numeric) AS resolution_performance_index,
                CAST(ROUND(CAST(COALESCE(
                    COALESCE(bp.avg_feedback_rating_raw, 0)::numeric * 100.0 / NULLIF(da.district_avg_rating, 0), 
                    100
                ) AS numeric), 2) AS numeric) AS quality_index,
                CAST(ROUND(CAST(COALESCE(
                    (COALESCE(bp.resolved_complaints, 0)::numeric * 50.0 / NULLIF(COALESCE(bp.total_staff, 0), 0) + 
                     COALESCE(bp.avg_feedback_rating_raw, 0) * 30 + 
                     (100 - COALESCE(bp.avg_resolution_hours_raw, 0) * 2))::numeric / 3, 
                    0
                ) AS numeric), 2) AS numeric) AS overall_efficiency_score,
                RANK() OVER (ORDER BY COALESCE(
                    COALESCE(bp.resolved_complaints, 0)::numeric * 100.0 / NULLIF(COALESCE(bp.total_complaints, 0), 0), 
                    0
                ) DESC) AS resolution_rank,
                RANK() OVER (ORDER BY COALESCE(bp.avg_feedback_rating_raw, 0) DESC) AS quality_rank,
                RANK() OVER (ORDER BY COALESCE(bp.avg_resolution_hours_raw, 0) ASC) AS speed_rank,
                CASE 
                    WHEN COALESCE(bp.avg_resolution_hours_raw, 0) < da.district_avg_resolution_hours 
                    AND COALESCE(bp.avg_feedback_rating_raw, 0) > da.district_avg_rating THEN 'Best Performer'
                    WHEN COALESCE(bp.avg_resolution_hours_raw, 0) > da.district_avg_resolution_hours * 1.5 
                    THEN 'Needs Improvement'
                    ELSE 'Average Performer'
                END AS performance_category
            FROM block_performance bp
            CROSS JOIN district_averages da
            WHERE COALESCE(bp.total_complaints, 0) > 0
            ORDER BY overall_efficiency_score DESC
            """);
    }

    // Getter methods
    public Map<String, String> getAllQueries() {
        return new HashMap<>(queries);
    }

    public String getQuery(String queryName) {
        return queries.get(queryName);
    }

    public Map<String, String> getGraphTypes() {
        Map<String, String> graphTypes = new HashMap<>();
        
        // Define graph types for visualization
        graphTypes.put("district_kpi_metrics", "KPI_CARDS");
        graphTypes.put("department_performance_comparison", "HORIZONTAL_BAR_CHART");
        graphTypes.put("block_wise_analysis", "GROUPED_BAR_CHART");
        graphTypes.put("complaint_category_analysis", "PIE_CHART");
        graphTypes.put("daily_trend_analysis", "MULTI_LINE_CHART");
        graphTypes.put("reopen_analysis", "TABLE");
        graphTypes.put("feedback_analysis", "RADAR_CHART");
        graphTypes.put("sub_complaint_analysis", "TABLE");
        graphTypes.put("response_time_analysis", "BOX_WHISKER_PLOT");
        graphTypes.put("community_engagement_analysis", "TABLE");
        graphTypes.put("staff_workload_analysis", "HEATMAP");
        graphTypes.put("severity_trend_analysis", "STACKED_AREA_CHART");
        graphTypes.put("cross_department_comparison", "BUBBLE_CHART");
        graphTypes.put("complaint_escalation_analysis", "TREE_MAP");
        graphTypes.put("predictive_trend_analysis", "FORECAST_LINE_CHART");
        graphTypes.put("cost_benefit_analysis", "SCATTER_PLOT");
        graphTypes.put("risk_assessment_matrix", "RISK_MATRIX");
        graphTypes.put("block_benchmarking_analysis", "BENCHMARK_CHART");
        
        return graphTypes;
    }
}