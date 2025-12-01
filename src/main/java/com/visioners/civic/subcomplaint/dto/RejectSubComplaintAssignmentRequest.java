package com.visioners.civic.subcomplaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for officer to reject a sub-complaint assignment resolution
 * Similar to complaint rejection pattern
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejectSubComplaintAssignmentRequest {
    
    @NotNull(message = "Sub-complaint ID is required")
    private String subComplaintId;
    
    @NotBlank(message = "Rejection note is required")
    @Size(max = 1000, message = "Rejection note cannot exceed 1000 characters")
    private String rejectionNote;
}
