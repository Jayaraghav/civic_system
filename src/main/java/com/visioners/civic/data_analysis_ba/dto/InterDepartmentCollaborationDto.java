package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 19: Inter-Department Collaboration Matrix
 * Graph Type: Chord Diagram / Network Graph
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterDepartmentCollaborationDto {
    private String originDepartment;
    private String targetDepartment;
    private Long subComplaintCount;
    private BigDecimal avgResolutionHours;
}
