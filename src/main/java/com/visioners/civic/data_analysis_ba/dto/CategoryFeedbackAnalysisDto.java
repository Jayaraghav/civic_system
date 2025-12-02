package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 9: Category-wise Feedback Analysis
 * Graph Type: Box Plot / Violin Plot
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryFeedbackAnalysisDto {
    private String category;
    private BigDecimal avgRating;
    private Double medianRating;
    private BigDecimal stdDev;
    private Double minRating;
    private Double maxRating;
    private Long feedbackCount;
}
