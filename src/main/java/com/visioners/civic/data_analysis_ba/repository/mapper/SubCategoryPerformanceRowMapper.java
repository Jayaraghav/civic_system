package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.SubCategoryPerformanceDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class SubCategoryPerformanceRowMapper implements RowMapper<SubCategoryPerformanceDto> {
    @Override
    public SubCategoryPerformanceDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new SubCategoryPerformanceDto(
                getStringSafe(rs, "category"),
                getStringSafe(rs, "sub_category"),
                getLongSafe(rs, "complaint_count"),
                getBigDecimalSafe(rs, "avg_resolution_hours"),
                getBigDecimalSafe(rs, "resolution_rate_percentage")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping SubCategoryPerformanceDto: " + e.getMessage(), e);
        }
    }
}
