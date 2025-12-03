package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.PredictivePerformanceIndicatorsDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class PredictivePerformanceIndicatorsRowMapper implements RowMapper<PredictivePerformanceIndicatorsDto> {
    @Override
    public PredictivePerformanceIndicatorsDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new PredictivePerformanceIndicatorsDto(
                getBigDecimalSafe(rs, "avg_new_complaints_per_day"),
                getBigDecimalSafe(rs, "avg_resolution_rate"),
                getBigDecimalSafe(rs, "avg_reopen_rate"),
                getBigDecimalSafe(rs, "avg_feedback_score"),
                getBigDecimalSafe(rs, "workload_per_staff"),
                getBigDecimalSafe(rs, "unassigned_complaint_ratio")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping PredictivePerformanceIndicatorsDto: " + e.getMessage(), e);
        }
    }
}
