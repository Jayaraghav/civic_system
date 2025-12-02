package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 18: Severity Escalation Pattern
 * Graph Type: Sankey Diagram
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeverityEscalationPatternDto {
    private String initialSeverity;
    private String currentStatus;
    private Long count;
    private BigDecimal flowPercentage;
}
