package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 7: Reopen Status Distribution
 * Graph Type: Pie/Donut Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReopenStatusDistributionDto {
    private String status;
    private Long count;
    private BigDecimal percentage;
}
