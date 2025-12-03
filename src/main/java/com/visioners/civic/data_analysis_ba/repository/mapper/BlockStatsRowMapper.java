package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.BlockStatsDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

/**
 * Row mapper for BlockStatsDto from get_block_stats_fixed function
 */
public class BlockStatsRowMapper implements RowMapper<BlockStatsDto> {
    
    @Override
    public BlockStatsDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new BlockStatsDto(
                getLongSafe(rs, "total_complaints"),
                getLongSafe(rs, "open_complaints"),
                getLongSafe(rs, "resolved_complaints"),
                getBigDecimalSafe(rs, "avg_resolution_time_hours"),
                getBigDecimalSafe(rs, "avg_feedback_rating"),
                getBigDecimalSafe(rs, "reopen_rate_percentage"),
                getLongSafe(rs, "sub_complaint_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping BlockStatsDto: " + e.getMessage(), e);
        }
    }
}
