package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Query 10: Sub-Complaint Origin Analysis by Department
 * Graph Type: Stacked Column Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubComplaintOriginAnalysisDto {
    private String originDepartment;
    private Long totalSubComplaints;
    private Long openCount;
    private Long inProgressCount;
    private Long resolvedCount;
    private Long closedCount;
}
