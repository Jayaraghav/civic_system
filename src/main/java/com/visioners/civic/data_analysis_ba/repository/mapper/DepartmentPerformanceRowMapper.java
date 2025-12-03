package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.DepartmentPerformanceDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class DepartmentPerformanceRowMapper implements RowMapper<DepartmentPerformanceDto> {
    @Override
    public DepartmentPerformanceDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new DepartmentPerformanceDto(
                getStringSafe(rs, "department_name"),
                getLongSafe(rs, "assigned_complaints"),
                getLongSafe(rs, "resolved_complaints"),
                getBigDecimalSafe(rs, "resolution_rate"),
                getBigDecimalSafe(rs, "avg_resolution_hours"),
                getBigDecimalSafe(rs, "avg_assignment_time_hours")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping DepartmentPerformanceDto: " + e.getMessage(), e);
        }
    }
}
