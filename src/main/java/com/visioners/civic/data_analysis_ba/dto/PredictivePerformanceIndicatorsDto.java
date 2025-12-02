package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 20: Predictive Performance Indicators
 * Graph Type: Multi-metric Gauge/KPI Dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictivePerformanceIndicatorsDto {
    private BigDecimal avgNewComplaintsPerDay;
    private BigDecimal avgResolutionRate;
    private BigDecimal avgReopenRate;
    private BigDecimal avgFeedbackScore;
    private BigDecimal workloadPerStaff;
    private BigDecimal unassignedComplaintRatio;
}
