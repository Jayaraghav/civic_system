package com.visioners.civic.data_analysis_ba.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Query 2: Daily Complaint Trend (Time Series)
 * Graph Type: Multi-Line Chart
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintTrendDto {
    private Date date;
    private Long totalComplaints;
    private Long openCount;
    private Long assignedCount;
    private Long resolvedCount;
    private Long closedCount;
    
    public LocalDate getDateAsLocalDate() {
        return date != null ? date.toLocalDate() : null;
    }
}
