package com.visioners.civic.complaint.dto.usercomplaintdtos;

import com.visioners.civic.complaint.model.IssueStatus;

public record SimilarComplaintDTO(
        String complaintId,
        String description,
        IssueStatus status
) {}
