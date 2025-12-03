package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.WorkloadIntensityDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class WorkloadIntensityRowMapper implements RowMapper<WorkloadIntensityDto> {
    @Override
    public WorkloadIntensityDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            BigDecimal dayNum = BigDecimal.valueOf(getIntegerSafe(rs, "day_number"));
            BigDecimal hourNum = BigDecimal.valueOf(getIntegerSafe(rs, "hour_of_day"));
            return new WorkloadIntensityDto(
                getStringSafe(rs, "day_of_week"),
                dayNum,
                hourNum,
                getLongSafe(rs, "complaint_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping WorkloadIntensityDto: " + e.getMessage(), e);
        }
    }
}
