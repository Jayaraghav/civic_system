package com.visioners.civic.ngo.dto;

import java.time.Instant;

import com.visioners.civic.ngo.model.SolutionStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NGOSolutionDTO {
    
    private String solutionId;
    private String complaintId;
    private String proposalId;
    private String ngoName;
    
    private String solutionImageUrl;
    private String solutionNote;
    
    private Double latitude;
    private Double longitude;
    
    private SolutionStatus status;
    private String decisionNote;
    private String decidedByName; // Officer who decided
    private Instant decidedAt;
    
    private Instant createdAt;
}
