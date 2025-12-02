package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 17: Complaint Status Funnel
 * Graph Type: Funnel Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintStatusFunnelDto {
    private String stage;
    private Long count;
    private BigDecimal percentage;
    private BigDecimal conversionRate;
}
