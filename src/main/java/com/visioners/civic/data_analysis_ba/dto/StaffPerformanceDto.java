package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 16: Staff Performance Distribution
 * Graph Type: Bubble Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffPerformanceDto {
    private String staffName;
    private Long assignedCount;
    private Long resolvedCount;
    private BigDecimal resolutionRate;
    private BigDecimal avgResolutionHours;
    private BigDecimal avgAssignmentTime;
}
