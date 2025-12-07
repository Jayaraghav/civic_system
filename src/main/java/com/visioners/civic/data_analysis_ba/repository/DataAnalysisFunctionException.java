package com.visioners.civic.data_analysis_ba.repository;

/**
 * Exception thrown when PostgreSQL function execution fails
 */
public class DataAnalysisFunctionException extends RuntimeException {
    
    public DataAnalysisFunctionException(String message) {
        super(message);
    }
    
    public DataAnalysisFunctionException(String message, Throwable cause) {
        super(message, cause);
    }
}
