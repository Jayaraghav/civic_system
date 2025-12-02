package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 11: Sub-Complaint Assignment Response Time
 * Graph Type: Column Chart with Benchmark Line
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubComplaintAssignmentResponseDto {
    private String targetDepartment;
    private BigDecimal avgAssignmentTimeHours;
    private Double medianAssignmentTimeHours;
    private Long totalAssignments;
    private Long assignmentsWithin24h;
    private Long assignmentsWithin48h;
}
