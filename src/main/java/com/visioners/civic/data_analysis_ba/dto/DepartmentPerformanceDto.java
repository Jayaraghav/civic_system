package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 5: Department Performance Comparison
 * Graph Type: Horizontal Bar Chart with Multiple Metrics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentPerformanceDto {
    private String departmentName;
    private Long assignedComplaints;
    private Long resolvedComplaints;
    private BigDecimal resolutionRate;
    private BigDecimal avgResolutionHours;
    private BigDecimal avgAssignmentTimeHours;
}
