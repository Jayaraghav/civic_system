package com.visioners.civic.ngo.dto;

import java.time.Instant;

import com.visioners.civic.complaint.model.Category;
import com.visioners.civic.complaint.model.IssueSeverity;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.model.SubCategory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for displaying complaints that NGO can see within their radius
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NGOComplaintDTO {
    
    private String complaintId;
    private String description;
    private IssueSeverity severity;
    private Category category;
    private SubCategory subCategory;
    private IssueStatus status;
    private String imageUrl;
    
    private Double latitude;
    private Double longitude;
    private Double distanceKm; // Distance from NGO location
    
    private String raisedByName;
    private Instant createdAt;
    
    private String departmentName;
    private String assignedToName; // Field worker assigned
    
    private String proposalStatus; // PENDING, APPROVED, REJECTED for this NGO
}
