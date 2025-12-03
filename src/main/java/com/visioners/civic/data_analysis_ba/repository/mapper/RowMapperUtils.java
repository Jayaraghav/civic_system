package com.visioners.civic.data_analysis_ba.repository.mapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Utility class for safe type conversion from ResultSet
 * Handles null values and type casting errors gracefully
 */
public class RowMapperUtils {
    
    /**
     * Safely get Long value from ResultSet
     * Returns 0L if null or error occurs
     */
    public static Long getLongSafe(ResultSet rs, String columnName) {
        try {
            long value = rs.getLong(columnName);
            return rs.wasNull() ? 0L : value;
        } catch (SQLException e) {
            return 0L;
        }
    }
    
    /**
     * Safely get Integer value from ResultSet
     * Returns 0 if null or error occurs
     */
    public static Integer getIntegerSafe(ResultSet rs, String columnName) {
        try {
            int value = rs.getInt(columnName);
            return rs.wasNull() ? 0 : value;
        } catch (SQLException e) {
            return 0;
        }
    }
    
    /**
     * Safely get BigDecimal value from ResultSet
     * Returns BigDecimal.ZERO if null or error occurs
     */
    public static BigDecimal getBigDecimalSafe(ResultSet rs, String columnName) {
        try {
            BigDecimal value = rs.getBigDecimal(columnName);
            return rs.wasNull() ? BigDecimal.ZERO : value;
        } catch (SQLException e) {
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Safely get String value from ResultSet
     * Returns empty string if null or error occurs
     */
    public static String getStringSafe(ResultSet rs, String columnName) {
        try {
            String value = rs.getString(columnName);
            return value != null ? value.trim() : "";
        } catch (SQLException e) {
            return "";
        }
    }
    
    /**
     * Safely get LocalDate value from ResultSet
     * Returns null if null or error occurs
     */
    public static LocalDate getLocalDateSafe(ResultSet rs, String columnName) {
        try {
            Date date = rs.getDate(columnName);
            return date != null ? date.toLocalDate() : null;
        } catch (SQLException e) {
            return null;
        }
    }
    
    /**
     * Safely get Double value from ResultSet
     * Returns 0.0 if null or error occurs
     */
    public static Double getDoubleSafe(ResultSet rs, String columnName) {
        try {
            double value = rs.getDouble(columnName);
            return rs.wasNull() ? 0.0 : value;
        } catch (SQLException e) {
            return 0.0;
        }
    }
}
