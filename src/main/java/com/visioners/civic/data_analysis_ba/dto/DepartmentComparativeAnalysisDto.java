package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Department Comparative Analysis
 * Graph Type: Multi-metric Comparison Table
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentComparativeAnalysisDto {
    private String departmentName;
    private Long totalComplaints;
    private Long openCount;
    private Long assignedCount;
    private Long pendingCount;
    private Long resolvedCount;
    private Long closedCount;
    private Long routedToDepartmentCount;
    private Long escalatedToAdminCount;
    private BigDecimal openPercentage;
    private BigDecimal closureRate;
    private BigDecimal avgReopenCount;
}
