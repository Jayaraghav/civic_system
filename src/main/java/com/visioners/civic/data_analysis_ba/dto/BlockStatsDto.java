package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 1: Block Statistics Overview (KPI Dashboard)
 * Graph Type: Metric Cards / KPI Dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockStatsDto {
    private Long totalComplaints;
    private Long openComplaints;
    private Long resolvedComplaints;
    private BigDecimal avgResolutionTimeHours;
    private BigDecimal avgFeedbackRating;
    private BigDecimal reopenRatePercentage;
    private Long subComplaintCount;
}
