package com.visioners.civic.da_analysis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Executor for analytics PostgreSQL functions.
 * All functions follow the same parameter pattern: (entity_id, start_date, end_date)
 * 
 * Comprehensive error handling for:
 * - PostgreSQL ROUND function errors (division by zero, invalid precision)
 * - NULL value errors (null pointer, null argument)
 * - Index out of bounds errors (array index, string index)
 * - SQL syntax errors
 * - Connection/timeout errors
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsQueryExecutor {

    private final DataSource dataSource;
    private final AnalyticsQueryRegistry queryRegistry;

    /**
     * Execute any analytics function asynchronously.
     * Parameters: (entity_id, start_date, end_date)
     */
    @Async("analyticsExecutor")
    public CompletableFuture<Map<String, Object>> executeQuery(
            String functionName,
            String sqlCall,
            Long entityId,
            Timestamp startDate,
            Timestamp endDate
    ) {
        return executeFunction(functionName, sqlCall, entityId, startDate, endDate);
    }

    /**
     * Core function execution logic with comprehensive error handling.
     * All PostgreSQL functions follow the pattern: SELECT * FROM function_name(id, start_date, end_date)
     */
    private CompletableFuture<Map<String, Object>> executeFunction(
            String functionName,
            String sqlCall,
            Long entityId,
            Timestamp startDate,
            Timestamp endDate
    ) {
        return CompletableFuture.supplyAsync(() -> {
            long queryStartTime = System.currentTimeMillis();
            
            try {
                // Validate input parameters - handle NULL errors
                if (entityId == null) {
                    log.warn("NULL entity ID for function: {}", functionName);
                    return buildErrorResponse(functionName, queryStartTime, 
                        "Entity ID cannot be null", "NullParameterException");
                }
                if (startDate == null || endDate == null) {
                    log.warn("NULL date parameter for function: {}", functionName);
                    return buildErrorResponse(functionName, queryStartTime, 
                        "Date parameters cannot be null", "NullParameterException");
                }
                
                log.info("Executing function: {} for entity: {} from {} to {}", 
                    functionName, entityId, startDate, endDate);
                
                // Create a new JdbcTemplate with its own connection from the pool
                JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
                
                // All functions have exactly 3 parameters: (entity_id, start_date, end_date)
                Object[] params = new Object[]{entityId, startDate, endDate};
                
                // Execute the function call
                List<Map<String, Object>> results = jdbcTemplate.query(
                    sqlCall,
                    (rs, rowNum) -> convertResultSetToMap(rs, functionName),
                    params
                );
                
                // Get graph type from registry
                String graphType = getGraphType(functionName);
                
                long executionTime = System.currentTimeMillis() - queryStartTime;
                
                Map<String, Object> response = new HashMap<>();
                response.put("query_name", functionName);
                response.put("graph_type", graphType);
                response.put("data", results != null ? results : new ArrayList<>());
                response.put("record_count", results != null ? results.size() : 0);
                response.put("execution_time_ms", executionTime);
                response.put("error", false);
                
                log.info("Successfully executed function: {} with {} records in {} ms", 
                    functionName, results != null ? results.size() : 0, executionTime);
                
                return response;
                
            } catch (BadSqlGrammarException e) {
                // Handle SQL syntax errors including ROUND function errors
                log.error("SQL Grammar error in function {}: {}", functionName, e.getMessage());
                return handleSqlError(functionName, queryStartTime, e);
                
            } catch (DataAccessException e) {
                // Handle database access errors (connection, timeout, etc.)
                log.error("Data access error in function {}: {}", functionName, e.getMessage());
                return handleDataAccessError(functionName, queryStartTime, e);
                
            } catch (NullPointerException e) {
                // Handle null pointer exceptions
                log.error("Null pointer error in function {}: {}", functionName, e.getMessage(), e);
                return buildErrorResponse(functionName, queryStartTime, 
                    "Null value encountered during execution", "NullPointerException");
                
            } catch (IndexOutOfBoundsException e) {
                // Handle index out of bounds errors
                log.error("Index out of bounds error in function {}: {}", functionName, e.getMessage(), e);
                return buildErrorResponse(functionName, queryStartTime, 
                    "Index out of bounds: " + sanitizeErrorMessage(e.getMessage()), "IndexOutOfBoundsException");
                
            } catch (Exception e) {
                // Handle any other unexpected errors
                log.error("Unexpected error executing function {}: {}", functionName, e.getMessage(), e);
                return buildErrorResponse(functionName, queryStartTime, 
                    sanitizeErrorMessage(e.getMessage()), e.getClass().getSimpleName());
            }
        });
    }

    /**
     * Handle SQL errors including PostgreSQL ROUND function errors.
     */
    private Map<String, Object> handleSqlError(String functionName, long startTime, BadSqlGrammarException e) {
        String message = e.getMessage();
        String errorType = "SqlGrammarException";
        
        // Check for specific PostgreSQL ROUND function errors
        if (message != null) {
            if (message.contains("division by zero")) {
                errorType = "DivisionByZeroException";
                message = "Division by zero error in ROUND function calculation";
            } else if (message.contains("ROUND") || message.contains("round")) {
                errorType = "RoundFunctionException";
                message = "Error in ROUND function: " + sanitizeErrorMessage(message);
            } else if (message.contains("invalid input syntax")) {
                errorType = "InvalidInputException";
                message = "Invalid input for numeric calculation";
            } else if (message.contains("numeric field overflow")) {
                errorType = "NumericOverflowException";
                message = "Numeric value overflow in calculation";
            }
        }
        
        return buildErrorResponse(functionName, startTime, message, errorType);
    }

    /**
     * Handle database access errors.
     */
    private Map<String, Object> handleDataAccessError(String functionName, long startTime, DataAccessException e) {
        String message = e.getMessage();
        String errorType = "DataAccessException";
        
        if (message != null) {
            if (message.contains("Connection") || message.contains("connection")) {
                errorType = "ConnectionException";
                message = "Database connection error";
            } else if (message.contains("timeout") || message.contains("Timeout")) {
                errorType = "TimeoutException";
                message = "Query execution timeout";
            } else if (message.contains("null value") || message.contains("NULL")) {
                errorType = "NullValueException";
                message = "NULL value error in database operation";
            }
        }
        
        return buildErrorResponse(functionName, startTime, sanitizeErrorMessage(message), errorType);
    }

    /**
     * Build a standardized error response.
     */
    private Map<String, Object> buildErrorResponse(String functionName, long startTime, 
                                                    String errorMessage, String errorType) {
        long executionTime = System.currentTimeMillis() - startTime;
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("query_name", functionName);
        errorResponse.put("graph_type", getGraphType(functionName));
        errorResponse.put("error", true);
        errorResponse.put("error_message", errorMessage != null ? errorMessage : "Unknown error");
        errorResponse.put("error_type", errorType);
        errorResponse.put("data", new ArrayList<>());
        errorResponse.put("record_count", 0);
        errorResponse.put("execution_time_ms", executionTime);
        
        return errorResponse;
    }

    /**
     * Convert a ResultSet row to a Map with proper type handling.
     * Handles null values, BigDecimal (from ROUND), Timestamp, Date, and other types gracefully.
     */
    private Map<String, Object> convertResultSetToMap(ResultSet rs, String functionName) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        
        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnLabel(i);
            
            try {
                Object value = rs.getObject(i);
                
                // Handle null values - critical for preventing NullPointerException
                if (value == null || rs.wasNull()) {
                    row.put(columnName, null);
                    continue;
                }
                
                // Convert types appropriately
                if (value instanceof BigDecimal) {
                    // Handle BigDecimal from ROUND function - preserve precision
                    BigDecimal bd = (BigDecimal) value;
                    // Check for special values that might cause issues
                    if (bd.scale() > 10) {
                        // Limit precision to prevent JSON serialization issues
                        row.put(columnName, bd.setScale(4, java.math.RoundingMode.HALF_UP));
                    } else {
                        row.put(columnName, bd);
                    }
                } else if (value instanceof Timestamp) {
                    row.put(columnName, value.toString());
                } else if (value instanceof Date) {
                    row.put(columnName, value.toString());
                } else if (value instanceof java.sql.Date) {
                    row.put(columnName, value.toString());
                } else if (value instanceof Number) {
                    // Handle all numeric types (Integer, Long, Double, etc.)
                    row.put(columnName, value);
                } else if (value instanceof Boolean) {
                    row.put(columnName, value);
                } else if (value instanceof byte[]) {
                    // Handle binary data
                    row.put(columnName, "[binary data]");
                } else if (value instanceof java.sql.Array) {
                    // Handle PostgreSQL arrays
                    try {
                        Object[] array = (Object[]) ((java.sql.Array) value).getArray();
                        row.put(columnName, array);
                    } catch (Exception e) {
                        log.warn("Error converting array column {} in {}: {}", columnName, functionName, e.getMessage());
                        row.put(columnName, value.toString());
                    }
                } else {
                    // Convert everything else to String safely
                    row.put(columnName, value.toString());
                }
            } catch (SQLException e) {
                // Handle individual column read errors - don't fail entire row
                log.warn("Error reading column {} in function {}: {}", columnName, functionName, e.getMessage());
                row.put(columnName, null);
            } catch (Exception e) {
                // Catch any unexpected errors during conversion
                log.warn("Unexpected error converting column {} in function {}: {}", 
                    columnName, functionName, e.getMessage());
                row.put(columnName, null);
            }
        }
        
        return row;
    }

    /**
     * Get the graph type for a function from the registry.
     */
    private String getGraphType(String functionName) {
        AnalyticsQueryRegistry.FunctionDefinition def = queryRegistry.getFunction(functionName);
        if (def != null) {
            return def.getGraphType();
        }
        return "TABLE"; // Default fallback
    }

    /**
     * Sanitize error messages to remove sensitive information.
     */
    private String sanitizeErrorMessage(String message) {
        if (message == null) {
            return "Unknown error occurred";
        }
        // Remove potential SQL injection or sensitive data from error messages
        String sanitized = message.replaceAll("(?i)(password|secret|key|token)\\s*=\\s*\\S+", "$1=***");
        // Truncate very long messages
        if (sanitized.length() > 500) {
            sanitized = sanitized.substring(0, 500) + "...";
        }
        return sanitized;
    }
}
