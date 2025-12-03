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
public class DepartmentPerformanceDTO {
    
    @JsonProperty("department_name")
    private String departmentName;
    
    @JsonProperty("total_complaints")
    private Long totalComplaints;
    
    @JsonProperty("resolved_complaints")
    private Long resolvedComplaints;
    
    @JsonProperty("pending_complaints")
    private Long pendingComplaints;
    
    @JsonProperty("resolution_rate")
    private BigDecimal resolutionRate;
    
    @JsonProperty("avg_resolution_hours")
    private BigDecimal avgResolutionHours;
    
    @JsonProperty("avg_feedback_rating")
    private BigDecimal avgFeedbackRating;
    
    @JsonProperty("reopen_rate_percentage")
    private BigDecimal reopenRatePercentage;
    
    @JsonProperty("community_support_count")
    private Long communitySupportCount;
}
