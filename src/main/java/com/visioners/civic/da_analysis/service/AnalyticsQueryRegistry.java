package com.visioners.civic.da_analysis.service;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry for PostgreSQL analytics functions.
 * All analytics now use database functions instead of direct SQL queries.
 * This provides better performance, maintainability, and consistency.
 * 
 * Each function takes parameters in the order: (entity_id, start_date, end_date)
 * - District-level functions: (district_id, start_date, end_date)
 * - Block-level functions: (block_id, start_date, end_date)
 * 
 * Uses LinkedHashMap to preserve function registration order in API responses.
 */
@Component
public class AnalyticsQueryRegistry {

    private final Map<String, FunctionDefinition> functions = new LinkedHashMap<>();

    public AnalyticsQueryRegistry() {
        initializeFunctions();
    }

    private void initializeFunctions() {
        // Function 1: District KPI Metrics - KPI_CARDS
        functions.put("district_kpi_metrics", new FunctionDefinition(
            "SELECT * FROM get_district_kpi_metrics(?, ?, ?)",
            "KPI_CARDS",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 2: Department Performance Comparison - HORIZONTAL_BAR_CHART
        functions.put("department_performance_comparison", new FunctionDefinition(
            "SELECT * FROM get_department_performance_comparison(?, ?, ?)",
            "HORIZONTAL_BAR_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 3: Block-wise Analysis - GROUPED_BAR_CHART
        functions.put("block_wise_analysis", new FunctionDefinition(
            "SELECT * FROM get_block_wise_analysis(?, ?, ?)",
            "GROUPED_BAR_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 4: Complaint Category Analysis - PIE_CHART
        functions.put("complaint_category_analysis", new FunctionDefinition(
            "SELECT * FROM get_complaint_category_analysis(?, ?, ?)",
            "PIE_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 5: Daily Trend Analysis - MULTI_LINE_CHART
        functions.put("daily_trend_analysis", new FunctionDefinition(
            "SELECT * FROM get_daily_trend_analysis(?, ?, ?)",
            "MULTI_LINE_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 6: Reopen Analysis - TABLE
        functions.put("reopen_analysis", new FunctionDefinition(
            "SELECT * FROM get_reopen_analysis(?, ?, ?)",
            "TABLE",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 7: Feedback Analysis - RADAR_CHART
        functions.put("feedback_analysis", new FunctionDefinition(
            "SELECT * FROM get_feedback_analysis(?, ?, ?)",
            "RADAR_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 8: Sub-complaint Analysis - TABLE
        functions.put("sub_complaint_analysis", new FunctionDefinition(
            "SELECT * FROM get_sub_complaint_analysis(?, ?, ?)",
            "TABLE",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 9: Response Time Analysis - BOX_WHISKER_PLOT
        functions.put("response_time_analysis", new FunctionDefinition(
            "SELECT * FROM get_response_time_analysis(?, ?, ?)",
            "BOX_WHISKER_PLOT",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 10: Community Engagement Analysis - TABLE
        functions.put("community_engagement_analysis", new FunctionDefinition(
            "SELECT * FROM get_community_engagement_analysis(?, ?, ?)",
            "TABLE",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 11: Staff Workload Analysis - HEATMAP
        functions.put("staff_workload_analysis", new FunctionDefinition(
            "SELECT * FROM get_staff_workload_analysis(?, ?, ?)",
            "HEATMAP",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 12: Severity Trend Analysis - STACKED_AREA_CHART
        functions.put("severity_trend_analysis", new FunctionDefinition(
            "SELECT * FROM get_severity_trend_analysis(?, ?, ?)",
            "STACKED_AREA_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 13: Cross Department Comparison - BUBBLE_CHART
        functions.put("cross_department_comparison", new FunctionDefinition(
            "SELECT * FROM get_cross_department_comparison(?, ?, ?)",
            "BUBBLE_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 14: Complaint Escalation Analysis - TREE_MAP
        functions.put("complaint_escalation_analysis", new FunctionDefinition(
            "SELECT * FROM get_complaint_escalation_analysis(?, ?, ?)",
            "TREE_MAP",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 15: Predictive Trend Analysis - FORECAST_LINE_CHART
        functions.put("predictive_trend_analysis", new FunctionDefinition(
            "SELECT * FROM get_predictive_trend_analysis(?, ?, ?)",
            "FORECAST_LINE_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 16: Cost-Benefit Analysis - SCATTER_PLOT
        functions.put("cost_benefit_analysis", new FunctionDefinition(
            "SELECT * FROM get_cost_benefit_analysis(?, ?, ?)",
            "SCATTER_PLOT",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 17: Risk Assessment Matrix - RISK_MATRIX
        functions.put("risk_assessment_matrix", new FunctionDefinition(
            "SELECT * FROM get_risk_assessment_matrix(?, ?, ?)",
            "RISK_MATRIX",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 18: Block Benchmarking Analysis - BENCHMARK_CHART
        functions.put("block_benchmarking_analysis", new FunctionDefinition(
            "SELECT * FROM get_block_benchmarking_analysis(?, ?, ?)",
            "BENCHMARK_CHART",
            FunctionType.DISTRICT_LEVEL
        ));

        // Function 19: Block-Department Statistics - STACKED_BAR_CHART (Block Level)
        functions.put("block_department_statistics", new FunctionDefinition(
            "SELECT * FROM get_block_department_statistics(?, ?, ?)",
            "STACKED_BAR_CHART",
            FunctionType.BLOCK_LEVEL
        ));

        // Function 20: District-Department Statistics - COMPARATIVE_BAR_CHART
        functions.put("district_department_statistics", new FunctionDefinition(
            "SELECT * FROM get_district_department_statistics(?, ?, ?)",
            "COMPARATIVE_BAR_CHART",
            FunctionType.DISTRICT_LEVEL
        ));
    }

    /**
     * Get all district-level function definitions.
     */
    public Map<String, FunctionDefinition> getDistrictLevelFunctions() {
        Map<String, FunctionDefinition> districtFunctions = new HashMap<>();
        functions.forEach((key, value) -> {
            if (value.getFunctionType() == FunctionType.DISTRICT_LEVEL) {
                districtFunctions.put(key, value);
            }
        });
        return districtFunctions;
    }

    /**
     * Get all block-level function definitions.
     */
    public Map<String, FunctionDefinition> getBlockLevelFunctions() {
        Map<String, FunctionDefinition> blockFunctions = new HashMap<>();
        functions.forEach((key, value) -> {
            if (value.getFunctionType() == FunctionType.BLOCK_LEVEL) {
                blockFunctions.put(key, value);
            }
        });
        return blockFunctions;
    }

    /**
     * Get all function definitions (preserves registration order).
     */
    public Map<String, FunctionDefinition> getAllFunctions() {
        return new LinkedHashMap<>(functions);
    }

    /**
     * Get a specific function definition by name.
     */
    public FunctionDefinition getFunction(String functionName) {
        return functions.get(functionName);
    }

    /**
     * Get the SQL call statement for a function.
     */
    public String getQuery(String functionName) {
        FunctionDefinition def = functions.get(functionName);
        return def != null ? def.getSqlCall() : null;
    }

    /**
     * Legacy method for backward compatibility - returns SQL calls for district-level functions.
     */
    public Map<String, String> getAllQueries() {
        Map<String, String> queries = new HashMap<>();
        functions.forEach((key, value) -> {
            if (value.getFunctionType() == FunctionType.DISTRICT_LEVEL) {
                queries.put(key, value.getSqlCall());
            }
        });
        return queries;
    }

    /**
     * Get graph types for all functions.
     */
    public Map<String, String> getGraphTypes() {
        Map<String, String> graphTypes = new HashMap<>();
        functions.forEach((key, value) -> graphTypes.put(key, value.getGraphType()));
        return graphTypes;
    }

    /**
     * Check if a function exists.
     */
    public boolean hasFunction(String functionName) {
        return functions.containsKey(functionName);
    }

    /**
     * Get function type for a specific function.
     */
    public FunctionType getFunctionType(String functionName) {
        FunctionDefinition def = functions.get(functionName);
        return def != null ? def.getFunctionType() : null;
    }

    /**
     * Enum to classify function types.
     */
    public enum FunctionType {
        DISTRICT_LEVEL,
        BLOCK_LEVEL
    }

    /**
     * Inner class to hold function definition details.
     */
    public static class FunctionDefinition {
        private final String sqlCall;
        private final String graphType;
        private final FunctionType functionType;

        public FunctionDefinition(String sqlCall, String graphType, FunctionType functionType) {
            this.sqlCall = sqlCall;
            this.graphType = graphType;
            this.functionType = functionType;
        }

        public String getSqlCall() {
            return sqlCall;
        }

        public String getGraphType() {
            return graphType;
        }

        public FunctionType getFunctionType() {
            return functionType;
        }

        /**
         * Alias for getFunctionType() for cleaner code.
         */
        public FunctionType getType() {
            return functionType;
        }
    }
}
