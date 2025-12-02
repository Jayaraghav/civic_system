package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 4: Sub-Category Performance Matrix
 * Graph Type: Heatmap / Matrix Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubCategoryPerformanceDto {
    private String category;
    private String subCategory;
    private Long complaintCount;
    private BigDecimal avgResolutionHours;
    private BigDecimal resolutionRatePercentage;
}
