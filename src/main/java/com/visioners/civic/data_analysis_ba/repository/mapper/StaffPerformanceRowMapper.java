package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.StaffPerformanceDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class StaffPerformanceRowMapper implements RowMapper<StaffPerformanceDto> {
    @Override
    public StaffPerformanceDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new StaffPerformanceDto(
                getStringSafe(rs, "staff_name"),
                getLongSafe(rs, "assigned_count"),
                getLongSafe(rs, "resolved_count"),
                getBigDecimalSafe(rs, "resolution_rate"),
                getBigDecimalSafe(rs, "avg_resolution_hours"),
                getBigDecimalSafe(rs, "avg_assignment_time")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping StaffPerformanceDto: " + e.getMessage(), e);
        }
    }
}
