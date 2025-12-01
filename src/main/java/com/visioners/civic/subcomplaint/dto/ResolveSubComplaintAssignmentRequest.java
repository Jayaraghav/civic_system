package com.visioners.civic.subcomplaint.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for worker to submit resolution for a sub-complaint assignment
 * Multipart form data: image file + this JSON data
 * Pattern matches ResolveComplaintDto from main complaint module
 */
@Data
public class ResolveSubComplaintAssignmentRequest {
    
    @NotNull(message = "Sub-complaint ID is required")
    private String subComplaintId;
    
    @NotBlank(message = "Resolution note is required")
    @Size(max = 1000, message = "Resolution note cannot exceed 1000 characters")
    private String resolutionNote;
    
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90 and <= 90")
    @DecimalMax(value = "90.0", message = "Latitude must be >= -90 and <= 90")
    private Double lat;
    
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180 and <= 180")
    @DecimalMax(value = "180.0", message = "Longitude must be >= -180 and <= 180")
    private Double lon;
}
