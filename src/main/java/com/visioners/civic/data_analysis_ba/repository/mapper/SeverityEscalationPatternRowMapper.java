package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.SeverityEscalationPatternDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class SeverityEscalationPatternRowMapper implements RowMapper<SeverityEscalationPatternDto> {
    @Override
    public SeverityEscalationPatternDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new SeverityEscalationPatternDto(
                getStringSafe(rs, "initial_severity"),
                getStringSafe(rs, "current_status"),
                getLongSafe(rs, "count"),
                getBigDecimalSafe(rs, "flow_percentage")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping SeverityEscalationPatternDto: " + e.getMessage(), e);
        }
    }
}
