package com.visioners.civic.complaint.dto;

import com.visioners.civic.complaint.model.IssueSeverity;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.model.Location;
import lombok.Builder;

/**
 * Unified view for workers showing both regular complaints and sub-complaint assignments
 * This allows workers to see all their assigned work in one API call
 */
@Builder
public record UnifiedWorkerTaskView(
    
    // Task identification
    String taskId,                  // complaint_id or "SUB_{assignment_id}"
    TaskType taskType,              // COMPLAINT or SUB_COMPLAINT_ASSIGNMENT
    
    // Common fields (present for both types)
    String parentComplaintId,       // Same as taskId for complaints, parent ID for sub-complaints
    String imageUrl,
    IssueStatus status,             // Mapped from SubComplaintStatus for assignments
    IssueSeverity severity,
    Location location,
    String assignedBy,
    String assignedTo,
    String solutionImageUrl,
    String solutionNote,

    int mergeCount, //represents the number of merged complaints

    // Sub-complaint specific fields (null for regular complaints)
    String subComplaintId,          // e.g., "C09H2_SUB_COM_3"
    String originDepartmentName,    // Department that requested help
    String targetDepartmentName,    // Worker's department
    String assignmentNote,          // What help is needed
    
    // Criticality and proximity fields
    java.util.List<String> criticalStatus,  // Critical tags for the complaint
    Double proximityScore           // Proximity score for the complaint
) {
    
    public enum TaskType {
        COMPLAINT,
        SUB_COMPLAINT_ASSIGNMENT
    }
}
