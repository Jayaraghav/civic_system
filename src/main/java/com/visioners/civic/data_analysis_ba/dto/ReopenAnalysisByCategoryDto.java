package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 6: Reopen Analysis by Category
 * Graph Type: Grouped Bar Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReopenAnalysisByCategoryDto {
    private String category;
    private Long totalComplaints;
    private Long reopenedComplaints;
    private BigDecimal reopenRate;
    private BigDecimal avgReopenCount;
    private Long reopenBlockedCount;
}
