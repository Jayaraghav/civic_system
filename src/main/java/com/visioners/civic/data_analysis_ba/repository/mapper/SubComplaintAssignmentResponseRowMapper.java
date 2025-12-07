package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.SubComplaintAssignmentResponseDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class SubComplaintAssignmentResponseRowMapper implements RowMapper<SubComplaintAssignmentResponseDto> {
    @Override
    public SubComplaintAssignmentResponseDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new SubComplaintAssignmentResponseDto(
                getStringSafe(rs, "target_department"),
                getBigDecimalSafe(rs, "avg_assignment_time_hours"),
                getDoubleSafe(rs, "median_assignment_time_hours"),
                getLongSafe(rs, "total_assignments"),
                getLongSafe(rs, "assignments_within_24h"),
                getLongSafe(rs, "assignments_within_48h")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping SubComplaintAssignmentResponseDto: " + e.getMessage(), e);
        }
    }
}
