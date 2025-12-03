package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.DepartmentComparativeAnalysisDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class DepartmentComparativeAnalysisRowMapper implements RowMapper<DepartmentComparativeAnalysisDto> {
    @Override
    public DepartmentComparativeAnalysisDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new DepartmentComparativeAnalysisDto(
                getStringSafe(rs, "department_name"),
                getLongSafe(rs, "total_complaints"),
                getLongSafe(rs, "open_count"),
                getLongSafe(rs, "assigned_count"),
                getLongSafe(rs, "pending_count"),
                getLongSafe(rs, "resolved_count"),
                getLongSafe(rs, "closed_count"),
                getLongSafe(rs, "routed_to_department_count"),
                getLongSafe(rs, "escalated_to_admin_count"),
                getBigDecimalSafe(rs, "open_percentage"),
                getBigDecimalSafe(rs, "closure_rate"),
                getBigDecimalSafe(rs, "avg_reopen_count")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping DepartmentComparativeAnalysisDto: " + e.getMessage(), e);
        }
    }
}
