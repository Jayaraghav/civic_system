package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Comprehensive Data Analysis Response DTO
 * Contains all analytics data for block-level dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataAnalysisResponseDto {
    private Integer blockId;
    private String blockName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime generatedAt;
    
    // Query 1: Block Overview
    private BlockStatsDto blockStats;
    
    // Query 2: Daily Trends
    private List<ComplaintTrendDto> complaintTrends;
    
    // Query 3: Category Analysis
    private List<CategoryStatsDto> categoryStats;
    
    // Query 4: Sub-Category Performance
    private List<SubCategoryPerformanceDto> subCategoryPerformance;
    
    // Query 5: Department Performance
    private List<DepartmentPerformanceDto> departmentPerformance;
    
    // Query 6: Reopen Analysis
    private List<ReopenAnalysisByCategoryDto> reopenAnalysisByCategory;
    
    // Query 7: Reopen Status
    private List<ReopenStatusDistributionDto> reopenStatusDistribution;
    
    // Query 8: Feedback Distribution
    private List<FeedbackRatingDistributionDto> feedbackRatingDistribution;
    
    // Query 9: Category Feedback
    private List<CategoryFeedbackAnalysisDto> categoryFeedbackAnalysis;
    
    // Query 10: Sub-Complaint Origin
    private List<SubComplaintOriginAnalysisDto> subComplaintOriginAnalysis;
    
    // Query 11: Sub-Complaint Assignment
    private List<SubComplaintAssignmentResponseDto> subComplaintAssignmentResponse;
    
    // Query 15: Workload Intensity
    private List<WorkloadIntensityDto> workloadIntensity;
    
    // Query 16: Staff Performance
    private List<StaffPerformanceDto> staffPerformance;
    
    // Query 17: Status Funnel
    private List<ComplaintStatusFunnelDto> complaintStatusFunnel;
    
    // Query 18: Severity Escalation
    private List<SeverityEscalationPatternDto> severityEscalationPattern;
    
    // Query 19: Department Collaboration
    private List<InterDepartmentCollaborationDto> interDepartmentCollaboration;
    
    // Query 20: Predictive Indicators
    private PredictivePerformanceIndicatorsDto predictivePerformanceIndicators;
}
