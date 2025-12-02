package com.visioners.civic.da_analysis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsQueryExecutor {

    private final DataSource dataSource;

    @Async("analyticsExecutor")
    public CompletableFuture<Map<String, Object>> executeQuery(
            String queryName,
            String sqlQuery,
            Long districtId,
            Timestamp startDate,
            Timestamp endDate
    ) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                log.info("Executing query: {} for district: {}", queryName, districtId);
                
                // Create a new JdbcTemplate with its own connection
                JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
                
                // Count placeholders in the query
                int placeholderCount = sqlQuery.length() - sqlQuery.replace("?", "").length();
                
                // Build parameter array based on placeholder count
                Object[] params;
                switch (placeholderCount) {
                    case 3:
                        // Standard: districtId, startDate, endDate
                        params = new Object[]{districtId, startDate, endDate};
                        break;
                    case 5:
                        // For staff_workload_analysis: startDate, endDate, districtId, startDate, endDate
                        // For cost_benefit_analysis: startDate, endDate, startDate, endDate, districtId
                        if (queryName.equals("staff_workload_analysis")) {
                            params = new Object[]{startDate, endDate, districtId, startDate, endDate};
                        } else {
                            params = new Object[]{startDate, endDate, startDate, endDate, districtId};
                        }
                        break;
                    case 6:
                        // For department_performance_comparison & block_wise_analysis: districtId, startDate, endDate, districtId, startDate, endDate
                        params = new Object[]{districtId, startDate, endDate, districtId, startDate, endDate};
                        break;
                    case 7:
                        // For department_performance_comparison with sub_complaints: districtId, startDate, endDate, districtId, startDate, endDate, districtId
                        params = new Object[]{districtId, startDate, endDate, districtId, startDate, endDate, districtId};
                        break;
                    case 13:
                        // For cross_department_comparison: 6 pairs of (startDate, endDate) + districtId
                        params = new Object[]{
                            startDate, endDate,  // c.created_at filter
                            startDate, endDate,  // c.status = 'RESOLVED' filter
                            startDate, endDate,  // avg_resolution_hours filter
                            startDate, endDate,  // cf.rating filter
                            startDate, endDate,  // total_reopens filter
                            startDate, endDate,  // sub_complaints filter
                            districtId          // WHERE b.district_id
                        };
                        break;

                    case 17:
                        // For block_benchmarking_analysis: 8 pairs of (startDate, endDate) + districtId
                        params = new Object[]{
                            startDate, endDate,  // total_complaints
                            startDate, endDate,  // resolved_complaints
                            startDate, endDate,  // open_complaints
                            startDate, endDate,  // avg_resolution_hours
                            startDate, endDate,  // avg_feedback_rating
                            startDate, endDate,  // total_reopens
                            startDate, endDate,  // high_severity_complaints
                            startDate, endDate,  // active_citizens
                            districtId          // WHERE b.district_id
                        };
                        break;

                    default:
                        // Fallback: repeat districtId, startDate, endDate pattern
                        params = new Object[placeholderCount];
                        for (int i = 0; i < placeholderCount; i += 3) {
                            int remaining = placeholderCount - i;
                            if (remaining >= 3) {
                                params[i] = districtId;
                                params[i + 1] = startDate;
                                params[i + 2] = endDate;
                            } else if (remaining == 2) {
                                params[i] = startDate;
                                params[i + 1] = endDate;
                            } else if (remaining == 1) {
                                params[i] = districtId;
                            }
                        }
                        break;
                }
                
                // Execute the direct SQL query with parameters
                List<Map<String, Object>> results = jdbcTemplate.query(
                    sqlQuery,
                    (rs, rowNum) -> convertResultSetToMap(rs),
                    params
                );
                
                Map<String, Object> response = new HashMap<>();
                response.put("query_name", queryName);
                response.put("graph_type", getGraphType(queryName));
                response.put("data", results.isEmpty() ? new ArrayList<>() : results);
                response.put("record_count", results.size());
                
                log.info("Successfully executed query: {} with {} records", queryName, results.size());
                return response;
                
            } catch (Exception e) {
                log.error("Error executing query: {} - {}", queryName, e.getMessage(), e);
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("query_name", queryName);
                errorResponse.put("error", true);
                errorResponse.put("error_message", e.getMessage());
                errorResponse.put("error_type", e.getClass().getSimpleName());
                errorResponse.put("data", new ArrayList<>());
                errorResponse.put("record_count", 0);
                return errorResponse;
            }
        });
    }

    private Map<String, Object> convertResultSetToMap(ResultSet rs) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        int columnCount = rs.getMetaData().getColumnCount();
        
        for (int i = 1; i <= columnCount; i++) {
            String columnName = rs.getMetaData().getColumnLabel(i);
            Object value = rs.getObject(i);
            
            // Handle null values
            if (value == null) {
                row.put(columnName, null);
                continue;
            }
            
            // Convert BigDecimal to appropriate format
            if (value instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) value;
                // Keep as BigDecimal for precision
                row.put(columnName, bd);
            } else if (value instanceof Timestamp) {
                row.put(columnName, value.toString());
            } else if (value instanceof java.sql.Date) {
                row.put(columnName, value.toString());
            } else {
                row.put(columnName, value);
            }
        }
        
        return row;
    }

    private String getGraphType(String queryName) {
        Map<String, String> graphTypes = Map.ofEntries(
            Map.entry("district_kpi_metrics", "KPI_DASHBOARD"),
            Map.entry("department_performance_comparison", "GROUPED_BAR_CHART"),
            Map.entry("block_wise_analysis", "STACKED_BAR_CHART"),
            Map.entry("complaint_category_analysis", "DONUT_CHART"),
            Map.entry("daily_trend_analysis", "MULTI_LINE_CHART"),
            Map.entry("reopen_analysis", "HEATMAP"),
            Map.entry("feedback_analysis", "RADAR_CHART"),
            Map.entry("sub_complaint_analysis", "MULTI_LINE_TIMELINE"),
            Map.entry("response_time_analysis", "BOX_WHISKER_PLOT"),
            Map.entry("community_engagement_analysis", "SCATTER_BUBBLE"),
            Map.entry("staff_workload_analysis", "GAUGE_DASHBOARD"),
            Map.entry("severity_trend_analysis", "STACKED_AREA_CHART"),
            Map.entry("cross_department_comparison", "RADAR_COMPARISON"),
            Map.entry("complaint_escalation_analysis", "TREE_MAP"),
            Map.entry("predictive_trend_analysis", "FORECAST_LINE_CHART"),
            Map.entry("cost_benefit_analysis", "BUBBLE_CHART"),
            Map.entry("risk_assessment_matrix", "RISK_MATRIX"),
            Map.entry("block_benchmarking_analysis", "RADAR_COMPARISON")
        );
        return graphTypes.getOrDefault(queryName, "UNKNOWN");
    }
}
