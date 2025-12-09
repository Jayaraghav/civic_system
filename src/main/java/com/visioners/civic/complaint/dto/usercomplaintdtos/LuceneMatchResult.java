package com.visioners.civic.complaint.dto.usercomplaintdtos;

public record LuceneMatchResult(
        String complaintId,
        String description,
        float score
) {}

