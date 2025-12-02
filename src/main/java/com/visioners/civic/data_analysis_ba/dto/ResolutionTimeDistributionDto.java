package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 14: Resolution Time Distribution Analysis
 * Graph Type: Box Plot with Statistical Markers
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResolutionTimeDistributionDto {
    private String category;
    private BigDecimal meanResolutionHours;        // ROUND(...::numeric, 2) → BigDecimal
    private Double medianResolutionHours;          // PERCENTILE_CONT → Double
    private BigDecimal modeResolutionHours;        // ROUND(MODE()::numeric, 2) → BigDecimal
    private BigDecimal stdDev;                     // ROUND(STDDEV()::numeric, 2) → BigDecimal
    private Double q1;                             // PERCENTILE_CONT → Double
    private Double q3;                             // PERCENTILE_CONT → Double
    private Double iqr;                            // PERCENTILE_CONT - PERCENTILE_CONT → Double
    private Double minHours;                       // MIN(EXTRACT()) → Double
    private Double maxHours;                       // MAX(EXTRACT()) → Double
    
    public Double getMeanResolutionHoursAsDouble() {
        return meanResolutionHours != null ? meanResolutionHours.doubleValue() : null;
    }
    
    public Double getModeResolutionHoursAsDouble() {
        return modeResolutionHours != null ? modeResolutionHours.doubleValue() : null;
    }
    
    public Double getStdDevAsDouble() {
        return stdDev != null ? stdDev.doubleValue() : null;
    }
}
