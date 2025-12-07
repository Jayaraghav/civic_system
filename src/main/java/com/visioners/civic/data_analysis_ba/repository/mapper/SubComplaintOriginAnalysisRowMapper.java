package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.SubComplaintOriginAnalysisDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class SubComplaintOriginAnalysisRowMapper implements RowMapper<SubComplaintOriginAnalysisDto> {
    @Override
    public SubComplaintOriginAnalysisDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new SubComplaintOriginAnalysisDto(
                getStringSafe(rs, "origin_department"),
                getLongSafe(rs, "total_sub_complaints"),
                getLongSafe(rs, "open_count"),
                getLongSafe(rs, "in_progress_count"),
                getLongSafe(rs, "resolved_count"),
                getLongSafe(rs, "closed_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping SubComplaintOriginAnalysisDto: " + e.getMessage(), e);
        }
    }
}
