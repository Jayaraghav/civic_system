package com.visioners.civic.da_analysis.service;

import com.visioners.civic.da_analysis.dto.AnalyticsResponseDTO;
import com.visioners.civic.da_analysis.service.AnalyticsQueryRegistry.FunctionDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service for executing ALL 20 analytics functions concurrently.
 * Uses PostgreSQL stored functions for all analytics operations.
 * 
 * Single method to execute all functions in multi-threaded execution:
 * - ThreadPoolTaskExecutor with 20 core threads
 * - Each thread gets its own database connection from HikariCP pool
 * - Results are collected in registration order using LinkedHashMap
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistrictAnalyticsService {

    private final AnalyticsQueryExecutor queryExecutor;
    private final AnalyticsQueryRegistry queryRegistry;

    /**
     * Execute ALL 20 analytics functions concurrently.
     * 
     * This is the single entry point that runs all functions in parallel:
     * - 19 District-level functions
     * - 1 Block-level function (block_department_statistics - uses districtId)
     * 
     * @param districtId The district ID to analyze
     * @param startDate Start of the analysis period
     * @param endDate End of the analysis period
     * @return AnalyticsResponseDTO containing results from all 20 functions
     */
    public AnalyticsResponseDTO executeAllAnalytics(Long districtId, LocalDateTime startDate, LocalDateTime endDate) {
        long startTime = System.currentTimeMillis();
        
        log.info("Starting execution of ALL 20 analytics functions for district: {} from {} to {}", 
            districtId, startDate, endDate);
        
        try {
            Timestamp startTimestamp = Timestamp.valueOf(startDate);
            Timestamp endTimestamp = Timestamp.valueOf(endDate);
            
            // Get ALL functions (preserving registration order)
            Map<String, FunctionDefinition> allFunctions = queryRegistry.getAllFunctions();
            int totalFunctions = allFunctions.size();
            
            log.info("Executing {} functions in parallel using thread pool", totalFunctions);
            
            // Execute ALL functions concurrently - each runs in its own thread
            List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();
            
            for (Map.Entry<String, FunctionDefinition> entry : allFunctions.entrySet()) {
                String functionName = entry.getKey();
                FunctionDefinition funcDef = entry.getValue();
                
                // All functions use the same districtId as entity_id
                CompletableFuture<Map<String, Object>> future = queryExecutor.executeQuery(
                    functionName,
                    funcDef.getSqlCall(),
                    districtId,
                    startTimestamp,
                    endTimestamp
                );
                
                futures.add(future);
            }
            
            // Wait for ALL functions to complete
            CompletableFuture<Void> allOf = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
            );
            allOf.join();
            
            // Collect results in registration order
            return collectResults(futures, allFunctions.keySet(), districtId, startDate, endDate, 
                totalFunctions, startTime);
                
        } catch (Exception e) {
            log.error("Fatal error executing analytics: {}", e.getMessage(), e);
            return buildErrorResponse(e, districtId, startDate, endDate, startTime);
        }
    }

    /**
     * Collect results from all futures and build the response.
     * Maintains the order of function registration in the JSON response.
     */
    private AnalyticsResponseDTO collectResults(
            List<CompletableFuture<Map<String, Object>>> futures,
            Set<String> functionNames,
            Long districtId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int totalFunctions,
            long startTime
    ) {
        // Use LinkedHashMap to preserve order
        Map<String, Object> combinedData = new LinkedHashMap<>();
        List<AnalyticsResponseDTO.QueryErrorDTO> queryErrors = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;
        
        // Collect results from each future
        for (CompletableFuture<Map<String, Object>> future : futures) {
            try {
                Map<String, Object> result = future.get();
                String functionName = (String) result.get("query_name");
                
                // Check if this function had an error
                boolean hasError = Boolean.TRUE.equals(result.get("error"));
                
                if (hasError) {
                    errorCount++;
                    queryErrors.add(AnalyticsResponseDTO.QueryErrorDTO.builder()
                        .queryName(functionName)
                        .errorMessage((String) result.get("error_message"))
                        .errorType((String) result.get("error_type"))
                        .build());
                } else {
                    successCount++;
                }
                
                // Add result to combined data (even errors, for debugging)
                combinedData.put(functionName, result);
                
            } catch (Exception e) {
                errorCount++;
                log.error("Error collecting result from future: {}", e.getMessage(), e);
                queryErrors.add(AnalyticsResponseDTO.QueryErrorDTO.builder()
                    .queryName("unknown")
                    .errorMessage(e.getMessage())
                    .errorType(e.getClass().getSimpleName())
                    .build());
            }
        }
        
        long executionTime = System.currentTimeMillis() - startTime;
        
        // Determine overall status
        String status;
        String message;
        if (errorCount == 0) {
            status = "SUCCESS";
            message = String.format("All %d analytics functions executed successfully", totalFunctions);
        } else if (successCount == 0) {
            status = "ERROR";
            message = String.format("All %d functions failed", totalFunctions);
        } else {
            status = "PARTIAL_SUCCESS";
            message = String.format("%d of %d functions succeeded, %d had errors", 
                successCount, totalFunctions, errorCount);
        }
        
        log.info("Analytics execution completed: {} - {} in {} ms", status, message, executionTime);
        
        return AnalyticsResponseDTO.builder()
            .status(status)
            .message(message)
            .timestamp(LocalDateTime.now())
            .districtId(districtId)
            .startDate(startDate.toString())
            .endDate(endDate.toString())
            .data(combinedData)
            .executionTimeMs(executionTime)
            .queriesExecuted(totalFunctions)
            .errors(queryErrors.isEmpty() ? null : queryErrors)
            .build();
    }

    /**
     * Build error response for fatal errors.
     */
    private AnalyticsResponseDTO buildErrorResponse(
            Exception e,
            Long districtId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            long startTime
    ) {
        long executionTime = System.currentTimeMillis() - startTime;
        
        return AnalyticsResponseDTO.builder()
            .status("ERROR")
            .message("Failed to execute analytics: " + e.getMessage())
            .timestamp(LocalDateTime.now())
            .districtId(districtId)
            .startDate(startDate.toString())
            .endDate(endDate.toString())
            .data(new LinkedHashMap<>())
            .executionTimeMs(executionTime)
            .queriesExecuted(0)
            .errors(Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                .queryName("system")
                .errorMessage(e.getMessage())
                .errorType(e.getClass().getSimpleName())
                .build()))
            .build();
    }

    /**
     * Get list of all available function names.
     */
    public List<String> getAvailableFunctions() {
        return new ArrayList<>(queryRegistry.getAllFunctions().keySet());
    }
}
