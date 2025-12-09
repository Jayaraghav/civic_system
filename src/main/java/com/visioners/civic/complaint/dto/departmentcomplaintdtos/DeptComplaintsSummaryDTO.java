package com.visioners.civic.complaint.dto.departmentcomplaintdtos;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.visioners.civic.complaint.model.IssueSeverity;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.model.Location;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeptComplaintsSummaryDTO {
    private String complaintId;
    private String description;
    private String category;
    private String subCategory;
    private IssueStatus status;
    private IssueSeverity severity;
    private String imageUrl;
    private Location location;
    private String assignedBy;
    private String assignedTo;
    private Instant createdAt;
    private Instant assignedAt;
    private Instant resolvedAt;
    private String solutionImageUrl;
    private long supportCount;
    private long commentCount;
    private int mergeCount;
    
    @JsonProperty("criticalTags")
    private List<String> criticalStatus;
    
    private Double proximityScore;
}
