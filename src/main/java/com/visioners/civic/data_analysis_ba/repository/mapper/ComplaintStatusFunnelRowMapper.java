package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.ComplaintStatusFunnelDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class ComplaintStatusFunnelRowMapper implements RowMapper<ComplaintStatusFunnelDto> {
    @Override
    public ComplaintStatusFunnelDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new ComplaintStatusFunnelDto(
                getStringSafe(rs, "funnel_stage"),
                getLongSafe(rs, "complaint_count"),
                getBigDecimalSafe(rs, "percentage"),
                getBigDecimalSafe(rs, "conversion_rate")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping ComplaintStatusFunnelDto: " + e.getMessage(), e);
        }
    }
}
