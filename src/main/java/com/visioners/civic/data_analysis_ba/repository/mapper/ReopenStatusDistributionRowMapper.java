package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.ReopenStatusDistributionDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class ReopenStatusDistributionRowMapper implements RowMapper<ReopenStatusDistributionDto> {
    @Override
    public ReopenStatusDistributionDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new ReopenStatusDistributionDto(
                getStringSafe(rs, "status"),
                getLongSafe(rs, "count"),
                getBigDecimalSafe(rs, "percentage")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping ReopenStatusDistributionDto: " + e.getMessage(), e);
        }
    }
}
