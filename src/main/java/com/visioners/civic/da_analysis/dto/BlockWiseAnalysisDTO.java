package com.visioners.civic.da_analysis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockWiseAnalysisDTO {
    
    @JsonProperty("block_name")
    private String blockName;
    
    @JsonProperty("department_name")
    private String departmentName;
    
    @JsonProperty("complaint_count")
    private Long complaintCount;
    
    @JsonProperty("resolved_count")
    private Long resolvedCount;
    
    @JsonProperty("open_count")
    private Long openCount;
    
    @JsonProperty("block_resolution_rate")
    private BigDecimal blockResolutionRate;
    
    @JsonProperty("avg_block_resolution_hours")
    private BigDecimal avgBlockResolutionHours;
    
    @JsonProperty("avg_severity_score")
    private BigDecimal avgSeverityScore;
}
