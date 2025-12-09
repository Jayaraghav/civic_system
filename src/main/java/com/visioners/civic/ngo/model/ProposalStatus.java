package com.visioners.civic.ngo.model;

public enum ProposalStatus {
    PENDING,      // NGO submitted, waiting for officer review
    APPROVED,     // Officer approved - NGO can now submit solution
    REJECTED,     // Officer rejected
    WITHDRAWN     // NGO withdrew the proposal
}
