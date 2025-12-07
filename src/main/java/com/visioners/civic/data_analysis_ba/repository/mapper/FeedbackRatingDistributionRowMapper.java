package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.FeedbackRatingDistributionDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class FeedbackRatingDistributionRowMapper implements RowMapper<FeedbackRatingDistributionDto> {
    @Override
    public FeedbackRatingDistributionDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new FeedbackRatingDistributionDto(
                getStringSafe(rs, "rating_range"),
                getLongSafe(rs, "count"),
                getBigDecimalSafe(rs, "percentage"),
                getBigDecimalSafe(rs, "avg_rating_in_range")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping FeedbackRatingDistributionDto: " + e.getMessage(), e);
        }
    }
}
