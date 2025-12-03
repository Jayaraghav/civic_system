package com.visioners.civic.data_analysis_ba.repository.mapper;

import com.visioners.civic.data_analysis_ba.dto.InterDepartmentCollaborationDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import static com.visioners.civic.data_analysis_ba.repository.mapper.RowMapperUtils.*;

public class InterDepartmentCollaborationRowMapper implements RowMapper<InterDepartmentCollaborationDto> {
    @Override
    public InterDepartmentCollaborationDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new InterDepartmentCollaborationDto(
                getStringSafe(rs, "origin_department"),
                getStringSafe(rs, "target_department"),
                getLongSafe(rs, "sub_complaint_count"),
                getBigDecimalSafe(rs, "avg_resolution_hours")
            );
        } catch (Exception e) {
            throw new SQLException("Error mapping InterDepartmentCollaborationDto: " + e.getMessage(), e);
        }
    }
}
