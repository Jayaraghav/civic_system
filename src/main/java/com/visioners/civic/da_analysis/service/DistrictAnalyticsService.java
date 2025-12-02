package com.visioners.civic.da_analysis.service;

import com.visioners.civic.da_analysis.dto.AnalyticsResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistrictAnalyticsService {

    private final AnalyticsQueryExecutor queryExecutor;
    private final AnalyticsQueryRegistry queryRegistry;

    public AnalyticsResponseDTO executeAllAnalytics(Long districtId, LocalDateTime startDate, LocalDateTime endDate) {
        long startTime = System.currentTimeMillis();
        
        log.info("Starting analytics execution for district: {} from {} to {}", districtId, startDate, endDate);
        
        try {
            Timestamp startTimestamp = Timestamp.valueOf(startDate);
            Timestamp endTimestamp = Timestamp.valueOf(endDate);
            
            Map<String, String> allQueries = queryRegistry.getAllQueries();
            
            // Filter out not implemented queries
            Map<String, String> implementedQueries = allQueries.entrySet().stream()
                .filter(entry -> !entry.getValue().contains("Not Implemented"))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            
            // Execute all queries concurrently
            List<CompletableFuture<Map<String, Object>>> futures = implementedQueries.entrySet().stream()
                .map(entry -> queryExecutor.executeQuery(
                    entry.getKey(),
                    entry.getValue(),
                    districtId,
                    startTimestamp,
                    endTimestamp
                ))
                .collect(Collectors.toList());
            
            // Wait for all queries to complete
            CompletableFuture<Void> allOf = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
            );
            
            // Collect all results
            allOf.join();
            
            Map<String, Object> combinedData = new LinkedHashMap<>();
            List<AnalyticsResponseDTO.QueryErrorDTO> queryErrors = new ArrayList<>();
            
            for (CompletableFuture<Map<String, Object>> future : futures) {
                try {
                    Map<String, Object> result = future.get();
                    String queryName = (String) result.get("query_name");
                    
                    if (result.containsKey("error") && Boolean.TRUE.equals(result.get("error"))) {
                        queryErrors.add(AnalyticsResponseDTO.QueryErrorDTO.builder()
                            .queryName(queryName)
                            .errorMessage((String) result.get("error_message"))
                            .errorType((String) result.get("error_type"))
                            .build());
                        
                        // Still add the result with empty data
                        combinedData.put(queryName, result);
                    } else {
                        combinedData.put(queryName, result);
                    }
                } catch (Exception e) {
                    log.error("Error collecting result: {}", e.getMessage(), e);
                    queryErrors.add(AnalyticsResponseDTO.QueryErrorDTO.builder()
                        .queryName("unknown")
                        .errorMessage(e.getMessage())
                        .errorType(e.getClass().getSimpleName())
                        .build());
                }
            }
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            log.info("Analytics execution completed in {} ms with {} errors", executionTime, queryErrors.size());
            
            return AnalyticsResponseDTO.builder()
                .status(queryErrors.isEmpty() ? "SUCCESS" : "PARTIAL_SUCCESS")
                .message(queryErrors.isEmpty() 
                    ? "All analytics queries executed successfully" 
                    : String.format("%d queries completed, %d had errors", 
                        implementedQueries.size() - queryErrors.size(), queryErrors.size()))
                .timestamp(LocalDateTime.now())
                .districtId(districtId)
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .data(combinedData)
                .executionTimeMs(executionTime)
                .queriesExecuted(implementedQueries.size())
                .errors(queryErrors.isEmpty() ? null : queryErrors)
                .build();
                
        } catch (Exception e) {
            log.error("Fatal error executing analytics: {}", e.getMessage(), e);
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            return AnalyticsResponseDTO.builder()
                .status("ERROR")
                .message("Failed to execute analytics: " + e.getMessage())
                .timestamp(LocalDateTime.now())
                .districtId(districtId)
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .data(new HashMap<>())
                .executionTimeMs(executionTime)
                .queriesExecuted(0)
                .errors(Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                    .queryName("system")
                    .errorMessage(e.getMessage())
                    .errorType(e.getClass().getSimpleName())
                    .build()))
                .build();
        }
    }

    public AnalyticsResponseDTO executeSingleQuery(
        String queryName, 
        Long districtId, 
        LocalDateTime startDate, 
        LocalDateTime endDate
    ) {
        long startTime = System.currentTimeMillis();
        
        log.info("Executing single query: {} for district: {}", queryName, districtId);
        
        try {
            String query = queryRegistry.getQuery(queryName);
            
            if (query == null) {
                return AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Query not found: " + queryName)
                    .timestamp(LocalDateTime.now())
                    .districtId(districtId)
                    .startDate(startDate.toString())
                    .endDate(endDate.toString())
                    .data(new HashMap<>())
                    .executionTimeMs(System.currentTimeMillis() - startTime)
                    .queriesExecuted(0)
                    .errors(Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                        .queryName(queryName)
                        .errorMessage("Query not found in registry")
                        .errorType("QueryNotFoundException")
                        .build()))
                    .build();
            }
            
            if (query.contains("Not Implemented")) {
                return AnalyticsResponseDTO.builder()
                    .status("ERROR")
                    .message("Query not yet implemented: " + queryName)
                    .timestamp(LocalDateTime.now())
                    .districtId(districtId)
                    .startDate(startDate.toString())
                    .endDate(endDate.toString())
                    .data(new HashMap<>())
                    .executionTimeMs(System.currentTimeMillis() - startTime)
                    .queriesExecuted(0)
                    .errors(Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                        .queryName(queryName)
                        .errorMessage("Query implementation pending")
                        .errorType("NotImplementedException")
                        .build()))
                    .build();
            }
            
            Timestamp startTimestamp = Timestamp.valueOf(startDate);
            Timestamp endTimestamp = Timestamp.valueOf(endDate);
            
            CompletableFuture<Map<String, Object>> future = queryExecutor.executeQuery(
                queryName,
                query,
                districtId,
                startTimestamp,
                endTimestamp
            );
            
            Map<String, Object> result = future.get();
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put(queryName, result);
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            boolean hasError = result.containsKey("error") && Boolean.TRUE.equals(result.get("error"));
            
            return AnalyticsResponseDTO.builder()
                .status(hasError ? "ERROR" : "SUCCESS")
                .message(hasError 
                    ? "Query execution failed: " + result.get("error_message")
                    : "Query executed successfully")
                .timestamp(LocalDateTime.now())
                .districtId(districtId)
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .data(dataMap)
                .executionTimeMs(executionTime)
                .queriesExecuted(1)
                .errors(hasError ? Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                    .queryName(queryName)
                    .errorMessage((String) result.get("error_message"))
                    .errorType((String) result.get("error_type"))
                    .build()) : null)
                .build();
                
        } catch (Exception e) {
            log.error("Error executing query {}: {}", queryName, e.getMessage(), e);
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            return AnalyticsResponseDTO.builder()
                .status("ERROR")
                .message("Failed to execute query: " + e.getMessage())
                .timestamp(LocalDateTime.now())
                .districtId(districtId)
                .startDate(startDate.toString())
                .endDate(endDate.toString())
                .data(new HashMap<>())
                .executionTimeMs(executionTime)
                .queriesExecuted(0)
                .errors(Collections.singletonList(AnalyticsResponseDTO.QueryErrorDTO.builder()
                    .queryName(queryName)
                    .errorMessage(e.getMessage())
                    .errorType(e.getClass().getSimpleName())
                    .build()))
                .build();
        }
    }
}
