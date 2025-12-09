package com.visioners.civic.textcomplaint.dto;

import com.visioners.civic.complaint.model.IssueStatus;
import java.time.Instant;

/**
 * DTO for text complaint response after successful creation
 */
public record TextComplaintResponse(
    String complaintId,
    String description,
    String block,
    String district,
    IssueStatus status,
    Instant createdAt,
    String message
) {}