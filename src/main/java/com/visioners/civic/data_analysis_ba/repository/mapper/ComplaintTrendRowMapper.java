package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.ComplaintTrendDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class ComplaintTrendRowMapper implements RowMapper<ComplaintTrendDto> {
    @Override
    public ComplaintTrendDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            Date trendDate = rs.getDate("trend_date");
            return new ComplaintTrendDto(
                trendDate,
                getLongSafe(rs, "total_complaints"),
                getLongSafe(rs, "open_count"),
                getLongSafe(rs, "assigned_count"),
                getLongSafe(rs, "resolved_count"),
                getLongSafe(rs, "closed_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping ComplaintTrendDto: " + e.getMessage(), e);
        }
    }
}
