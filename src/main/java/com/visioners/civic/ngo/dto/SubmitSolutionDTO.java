package com.visioners.civic.ngo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubmitSolutionDTO {
    
    @NotBlank(message = "Proposal ID is required")
    private String proposalId;
    
    @NotBlank(message = "Solution note is required")
    @Size(max = 1000, message = "Solution note cannot exceed 1000 characters")
    private String solutionNote;
    
    @NotNull(message = "Latitude is required")
    private Double latitude;
    
    @NotNull(message = "Longitude is required")
    private Double longitude;
}
