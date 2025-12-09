package com.visioners.civic.textcomplaint.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.visioners.civic.complaint.model.Category;
import com.visioners.civic.complaint.model.SubCategory;

/**
 * DTO for text-based complaint requests
 * Contains essential fields: description, location coordinates, block, district, and optional category/subcategory
 */
public record TextComplaintRequest(
    @NotBlank(message = "Description cannot be empty") 
    String description,
    
    @NotNull(message = "Latitude is required")
    Double latitude,
    
    @NotNull(message = "Longitude is required")
    Double longitude,
    
    @NotBlank(message = "Block cannot be empty")
    String block,
    
    @NotBlank(message = "District cannot be empty")
    String district,
    
    Category category,
    
    SubCategory subcategory
) {}