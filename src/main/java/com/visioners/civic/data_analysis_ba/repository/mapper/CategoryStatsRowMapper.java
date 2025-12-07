package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.CategoryStatsDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class CategoryStatsRowMapper implements RowMapper<CategoryStatsDto> {
    @Override
    public CategoryStatsDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new CategoryStatsDto(
                getStringSafe(rs, "category"),
                getLongSafe(rs, "total_complaints"),
                getLongSafe(rs, "low_severity"),
                getLongSafe(rs, "medium_severity"),
                getLongSafe(rs, "high_severity"),
                getBigDecimalSafe(rs, "avg_resolution_hours")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping CategoryStatsDto: " + e.getMessage(), e);
        }
    }
}
