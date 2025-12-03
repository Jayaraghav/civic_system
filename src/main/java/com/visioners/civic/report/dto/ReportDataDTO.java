package com.visioners.civic.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDataDTO {
    
    private String reportTitle;
    private String reportType; // "BLOCK" or "DISTRICT"
    private String locationName;
    private Long locationId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime generatedAt;
    private String generatedBy;
    
    // Summary metrics
    private Map<String, Object> summaryMetrics;
    
    // Detailed data for tables and charts
    private Map<String, Object> detailedData;
}
