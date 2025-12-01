package com.visioners.civic.subcomplaint.dto;

import java.time.Instant;

import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary DTO for worker's sub-complaint assignment list view
 * Similar to ComplaintView for regular complaints
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubComplaintAssignmentSummary {
    
    private Long assignmentId;
    private String subComplaintId;
    private String parentComplaintId;
    private String originDepartmentName;
    private String targetDepartmentName;
    private String note;
    private SubComplaintStatus status;
    private String assignedByName;
    private Instant assignedAt;
    private Instant createdAt;
    
    // Parent complaint context for worker
    private String parentCategory;
    private String parentSubCategory;
    private String parentDescription;
    private Double parentLat;
    private Double parentLon;
}
