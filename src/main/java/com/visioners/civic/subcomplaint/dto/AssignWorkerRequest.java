package com.visioners.civic.subcomplaint.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for assigning a worker to a sub-complaint assignment
 * Used by officers to assign workers from their department
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignWorkerRequest {
    
    @NotNull(message = "Sub-complaint ID is required")
    private String subComplaintId;
    
    @NotNull(message = "Worker ID is required")
    private Long workerId;
}
