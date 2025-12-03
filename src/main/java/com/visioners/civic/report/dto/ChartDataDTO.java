package com.visioners.civic.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChartDataDTO {
    
    private String chartTitle;
    private String chartType; // PIE, BAR, LINE, etc.
    private List<String> labels;
    private List<Number> values;
    private Map<String, Object> additionalConfig;
}
