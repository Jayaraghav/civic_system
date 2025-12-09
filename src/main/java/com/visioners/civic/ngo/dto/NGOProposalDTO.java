package com.visioners.civic.ngo.dto;

import java.time.Instant;

import com.visioners.civic.ngo.model.ProposalStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NGOProposalDTO {
    
    private String proposalId;
    private String complaintId;
    private String ngoName;
    private String proposalNote;
    
    private ProposalStatus status;
    private String decisionNote;
    private String decidedByName; // Officer who decided
    private Instant decidedAt;
    
    private Instant createdAt;
}
