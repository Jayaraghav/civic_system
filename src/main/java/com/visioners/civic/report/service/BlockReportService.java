package com.visioners.civic.report.service;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.data_analysis_ba.dto.*;
import com.visioners.civic.data_analysis_ba.service.DataAnalysisService;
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
public class BlockReportService {

    private final DataAnalysisService dataAnalysisService;
    private final StaffService staffService;

    public ReportDataDTO generateBlockReport(UserPrincipal principal, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating block report for user: {}", principal.getUsername());

        // Get staff details to retrieve block information
        Staff staff = staffService.getStaff(principal.getUser());
        Long blockId = staff.getBlock().getId();
        String blockName = staff.getBlock().getName();

        log.info("Block ID: {}, Block Name: {}", blockId, blockName);

        // Get comprehensive analysis data
        DataAnalysisResponseDto analysisData = dataAnalysisService.getComprehensiveAnalysis(
                blockId, startDate, endDate
        );

        // Build report data
        ReportDataDTO reportData = ReportDataDTO.builder()
                .reportTitle("Block Administrative Report")
                .reportType("BLOCK")
                .locationName(blockName)
                .locationId(blockId)
                .startDate(startDate)
                .endDate(endDate)
                .generatedAt(LocalDateTime.now())
                .generatedBy(principal.getUsername())
                .summaryMetrics(buildSummaryMetrics(analysisData))
                .detailedData(buildDetailedData(analysisData))
                .build();

        return reportData;
    }

    private Map<String, Object> buildSummaryMetrics(DataAnalysisResponseDto data) {
        Map<String, Object> metrics = new LinkedHashMap<>();

        BlockStatsDto stats = data.getBlockStats();
        if (stats != null) {
            metrics.put("totalComplaints", stats.getTotalComplaints());
            metrics.put("resolvedComplaints", stats.getResolvedComplaints());
            metrics.put("openComplaints", stats.getOpenComplaints());
            metrics.put("avgResolutionTime", stats.getAvgResolutionTimeHours());
            metrics.put("avgFeedbackRating", stats.getAvgFeedbackRating());
            metrics.put("reopenRatePercentage", stats.getReopenRatePercentage());
            metrics.put("subComplaintCount", stats.getSubComplaintCount());
        }

        return metrics;
    }

    private Map<String, Object> buildDetailedData(DataAnalysisResponseDto data) {
        Map<String, Object> detailedData = new LinkedHashMap<>();

        // Category Statistics
        if (data.getCategoryStats() != null && !data.getCategoryStats().isEmpty()) {
            detailedData.put("categoryStats", data.getCategoryStats());
        }

        // Department Performance
        if (data.getDepartmentPerformance() != null && !data.getDepartmentPerformance().isEmpty()) {
            detailedData.put("departmentPerformance", data.getDepartmentPerformance());
        }

        // Complaint Trends
        if (data.getComplaintTrends() != null && !data.getComplaintTrends().isEmpty()) {
            detailedData.put("complaintTrends", data.getComplaintTrends());
        }

        // Sub-Category Performance
        if (data.getSubCategoryPerformance() != null && !data.getSubCategoryPerformance().isEmpty()) {
            detailedData.put("subCategoryPerformance", data.getSubCategoryPerformance());
        }

        // Staff Performance
        if (data.getStaffPerformance() != null && !data.getStaffPerformance().isEmpty()) {
            detailedData.put("staffPerformance", data.getStaffPerformance());
        }

        // Feedback Distribution
        if (data.getFeedbackRatingDistribution() != null && !data.getFeedbackRatingDistribution().isEmpty()) {
            detailedData.put("feedbackDistribution", data.getFeedbackRatingDistribution());
        }

        // Reopen Analysis
        if (data.getReopenAnalysisByCategory() != null && !data.getReopenAnalysisByCategory().isEmpty()) {
            detailedData.put("reopenAnalysis", data.getReopenAnalysisByCategory());
        }

        // Status Funnel
        if (data.getComplaintStatusFunnel() != null && !data.getComplaintStatusFunnel().isEmpty()) {
            detailedData.put("statusFunnel", data.getComplaintStatusFunnel());
        }

        // Workload Intensity
        if (data.getWorkloadIntensity() != null && !data.getWorkloadIntensity().isEmpty()) {
            detailedData.put("workloadIntensity", data.getWorkloadIntensity());
        }

        // Predictive Indicators
        if (data.getPredictivePerformanceIndicators() != null) {
            detailedData.put("predictiveIndicators", data.getPredictivePerformanceIndicators());
        }

        return detailedData;
    }
}
