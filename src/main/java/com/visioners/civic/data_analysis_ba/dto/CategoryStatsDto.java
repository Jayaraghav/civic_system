package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 3: Category Distribution with Severity Analysis
 * Graph Type: Stacked Bar Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryStatsDto {
    private String category;
    private Long totalComplaints;
    private Long lowSeverity;
    private Long mediumSeverity;
    private Long highSeverity;
    private BigDecimal avgResolutionHours;
}
