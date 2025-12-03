package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.ReopenAnalysisByCategoryDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class ReopenAnalysisByCategoryRowMapper implements RowMapper<ReopenAnalysisByCategoryDto> {
    @Override
    public ReopenAnalysisByCategoryDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new ReopenAnalysisByCategoryDto(
                getStringSafe(rs, "category"),
                getLongSafe(rs, "total_complaints"),
                getLongSafe(rs, "reopened_complaints"),
                getBigDecimalSafe(rs, "reopen_rate"),
                getBigDecimalSafe(rs, "avg_reopen_count"),
                getLongSafe(rs, "reopen_blocked_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping ReopenAnalysisByCategoryDto: " + e.getMessage(), e);
        }
    }
}
