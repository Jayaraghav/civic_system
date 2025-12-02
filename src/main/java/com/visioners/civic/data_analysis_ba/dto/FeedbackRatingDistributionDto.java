package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 8: Feedback Rating Distribution
 * Graph Type: Histogram / Distribution Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackRatingDistributionDto {
    private String ratingRange;
    private Long count;
    private BigDecimal percentage;
    private BigDecimal avgRatingInRange;
}
