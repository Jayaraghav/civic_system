package com.visioners.civic.da_analysis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalyticsResponseDTO {
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("timestamp")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    @JsonProperty("district_id")
    private Long districtId;
    
    @JsonProperty("block_id")
    private Long blockId;
    
    @JsonProperty("start_date")
    private String startDate;
    
    @JsonProperty("end_date")
    private String endDate;
    
    @JsonProperty("data")
    private Map<String, Object> data;
    
    @JsonProperty("execution_time_ms")
    private Long executionTimeMs;
    
    @JsonProperty("queries_executed")
    private Integer queriesExecuted;
    
    @JsonProperty("errors")
    private List<QueryErrorDTO> errors;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QueryErrorDTO {
        @JsonProperty("query_name")
        private String queryName;
        
        @JsonProperty("error_message")
        private String errorMessage;
        
        @JsonProperty("error_type")
        private String errorType;
    }
}
