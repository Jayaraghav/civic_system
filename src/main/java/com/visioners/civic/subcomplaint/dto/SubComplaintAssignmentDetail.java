package com.visioners.civic.subcomplaint.dto;

import java.time.Instant;

import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Detailed DTO for single sub-complaint assignment view
 * Includes all resolution details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubComplaintAssignmentDetail {
    
    private Long assignmentId;
    private String subComplaintId;
    private String parentComplaintId;
    private String originDepartmentName;
    private Long targetDepartmentId;
    private String targetDepartmentName;
    private String note;
    private SubComplaintStatus status;
    
    // Assignment info
    private Long assignedToStaffId;
    private String assignedToStaffName;
    private Long assignedByStaffId;
    private String assignedByStaffName;
    private Instant assignedAt;
    
    // Image URL (copied from parent complaint when assignment created)
    private String imageUrl;
    
    // Resolution info
    private String resolutionNote;
    private String solutionImageUrl;
    private Double solutionLat;
    private Double solutionLon;
    private Instant resolvedAt;
    
    // Timestamps
    private Instant createdAt;
    private Instant updatedAt;
    
    // Parent complaint context
    private String parentCategory;
    private String parentSubCategory;
    private String parentDescription;
    private String parentImageUrl;
    private String parentStatus;
    private Double parentLat;
    private Double parentLon;
}
