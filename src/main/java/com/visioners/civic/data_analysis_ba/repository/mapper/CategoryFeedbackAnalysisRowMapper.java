package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.CategoryFeedbackAnalysisDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class CategoryFeedbackAnalysisRowMapper implements RowMapper<CategoryFeedbackAnalysisDto> {
    @Override
    public CategoryFeedbackAnalysisDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new CategoryFeedbackAnalysisDto(
                getStringSafe(rs, "category"),
                getBigDecimalSafe(rs, "avg_rating"),
                getDoubleSafe(rs, "median_rating"),
                getBigDecimalSafe(rs, "std_dev"),
                getDoubleSafe(rs, "min_rating"),
                getDoubleSafe(rs, "max_rating"),
                getLongSafe(rs, "feedback_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping CategoryFeedbackAnalysisDto: " + e.getMessage(), e);
        }
    }
}
