package com.visioners.civic.da_analysis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistrictKpiMetricsDTO {
    
    @JsonProperty("total_complaints")
    private Long totalComplaints;
    
    @JsonProperty("open_complaints")
    private Long openComplaints;
    
    @JsonProperty("resolved_complaints")
    private Long resolvedComplaints;
    
    @JsonProperty("in_progress_complaints")
    private Long inProgressComplaints;
    
    @JsonProperty("resolution_rate")
    private BigDecimal resolutionRate;
    
    @JsonProperty("avg_resolution_hours")
    private BigDecimal avgResolutionHours;
    
    @JsonProperty("avg_assignment_hours")
    private BigDecimal avgAssignmentHours;
    
    @JsonProperty("total_reopens")
    private Long totalReopens;
    
    @JsonProperty("complaints_reopened")
    private Long complaintsReopened;
    
    @JsonProperty("avg_feedback_rating")
    private BigDecimal avgFeedbackRating;
    
    @JsonProperty("high_severity")
    private Long highSeverity;
    
    @JsonProperty("medium_severity")
    private Long mediumSeverity;
    
    @JsonProperty("low_severity")
    private Long lowSeverity;
}
