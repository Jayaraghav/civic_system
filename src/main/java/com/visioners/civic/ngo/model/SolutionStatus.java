package com.visioners.civic.ngo.model;

public enum SolutionStatus {
    PENDING,      // NGO submitted solution, waiting for officer review
    APPROVED,     // Officer approved the solution
    REJECTED,     // Officer rejected - NGO needs to resubmit
    COMPLETED     // Solution is completed and complaint closed
}
