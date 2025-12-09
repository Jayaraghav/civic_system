package com.visioners.civic.ngo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProposalRequestDTO {
    
    @NotBlank(message = "Complaint ID is required")
    private String complaintId;
    
    @NotBlank(message = "Proposal note is required")
    @Size(max = 1000, message = "Proposal note cannot exceed 1000 characters")
    private String proposalNote; // Why NGO thinks they can handle it
}
