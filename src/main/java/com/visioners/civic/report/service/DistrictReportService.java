package com.visioners.civic.report.service;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.da_analysis.dto.AnalyticsResponseDTO;
import com.visioners.civic.da_analysis.service.DistrictAnalyticsService;
import com.visioners.civic.report.dto.ReportDataDTO;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("unchecked")
public class DistrictReportService {

    private final DistrictAnalyticsService districtAnalyticsService;
    private final StaffService staffService;

    public ReportDataDTO generateDistrictReport(UserPrincipal principal, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating district report for user: {}", principal.getUsername());

        // Get staff details to retrieve district information
        Staff staff = staffService.getStaff(principal.getUser());
        Long districtId = staff.getDistrict().getId();
        String districtName = staff.getDistrict().getName();

        log.info("District ID: {}, District Name: {}", districtId, districtName);

        // Get analytics data
        AnalyticsResponseDTO analyticsData = districtAnalyticsService.executeAllAnalytics(
                districtId, startDate, endDate
        );

        // Build report data
        ReportDataDTO reportData = ReportDataDTO.builder()
                .reportTitle("District Administrative Report")
                .reportType("DISTRICT")
                .locationName(districtName)
                .locationId(districtId)
                .startDate(startDate)
                .endDate(endDate)
                .generatedAt(LocalDateTime.now())
                .generatedBy(principal.getUsername())
                .summaryMetrics(buildSummaryMetrics(analyticsData))
                .detailedData(buildDetailedData(analyticsData))
                .build();

        return reportData;
    }

    private Map<String, Object> buildSummaryMetrics(AnalyticsResponseDTO data) {
        Map<String, Object> metrics = new LinkedHashMap<>();

        // Extract summary metrics from the analytics data
        Map<String, Object> analyticsData = data.getData();
        
        // District KPI Metrics query results
        if (analyticsData.containsKey("district_kpi_metrics")) {
            Map<String, Object> kpiMetrics = (Map<String, Object>) analyticsData.get("district_kpi_metrics");
            if (kpiMetrics.containsKey("data") && kpiMetrics.get("data") instanceof List) {
                List<Map<String, Object>> metricsList = (List<Map<String, Object>>) kpiMetrics.get("data");
                if (!metricsList.isEmpty()) {
                    Map<String, Object> stats = metricsList.get(0);
                    metrics.put("totalComplaints", stats.getOrDefault("total_complaints", 0));
                    metrics.put("resolvedComplaints", stats.getOrDefault("resolved_complaints", 0));
                    metrics.put("openComplaints", stats.getOrDefault("open_complaints", 0));
                    metrics.put("inProgressComplaints", stats.getOrDefault("in_progress_complaints", 0));
                    metrics.put("resolutionRate", stats.getOrDefault("resolution_rate", 0));
                    metrics.put("avgResolutionHours", stats.getOrDefault("avg_resolution_hours", 0));
                    metrics.put("avgAssignmentHours", stats.getOrDefault("avg_assignment_hours", 0));
                    metrics.put("totalReopens", stats.getOrDefault("total_reopens", 0));
                    metrics.put("complaintsReopened", stats.getOrDefault("complaints_reopened", 0));
                    metrics.put("avgFeedbackRating", stats.getOrDefault("avg_feedback_rating", 0));
                    metrics.put("highSeverity", stats.getOrDefault("high_severity", 0));
                    metrics.put("mediumSeverity", stats.getOrDefault("medium_severity", 0));
                    metrics.put("lowSeverity", stats.getOrDefault("low_severity", 0));
                }
            }
        }

        return metrics;
    }

    private Map<String, Object> buildDetailedData(AnalyticsResponseDTO data) {
        Map<String, Object> detailedData = new LinkedHashMap<>();

        // Add all query results to detailed data
        Map<String, Object> analyticsData = data.getData();
        
        for (Map.Entry<String, Object> entry : analyticsData.entrySet()) {
            String queryName = entry.getKey();
            Object queryResult = entry.getValue();
            
            if (queryResult instanceof Map) {
                Map<String, Object> resultMap = (Map<String, Object>) queryResult;
                if (resultMap.containsKey("data")) {
                    detailedData.put(queryName, resultMap.get("data"));
                }
            }
        }

        return detailedData;
    }
}
