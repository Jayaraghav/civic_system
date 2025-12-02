package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Query 15: Workload Intensity Heatmap (Day of Week x Hour)
 * Graph Type: 2D Heatmap
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadIntensityDto {
    private String dayOfWeek;
    private BigDecimal dayNumber;
    private BigDecimal hourOfDay;
    private Long complaintCount;
    
    public Integer getDayNumberAsInt() {
        return dayNumber != null ? dayNumber.intValue() : null;
    }
    
    public Integer getHourOfDayAsInt() {
        return hourOfDay != null ? hourOfDay.intValue() : null;
    }
    
    public Double getDayNumberAsDouble() {
        return dayNumber != null ? dayNumber.doubleValue() : null;
    }
    
    public Double getHourOfDayAsDouble() {
        return hourOfDay != null ? hourOfDay.doubleValue() : null;
    }
}
