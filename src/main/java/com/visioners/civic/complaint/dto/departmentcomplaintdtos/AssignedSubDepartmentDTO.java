package com.visioners.civic.complaint.dto.departmentcomplaintdtos;

import java.time.Instant;
import java.util.List;

import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssignedSubDepartmentDTO {
    private String subComplaintId;
    private List<TargetDepartmentDTO> targetDepartments;
    
    @Data
    @Builder
    public static class TargetDepartmentDTO {
        private Long targetDepartmentId;
        private String targetDepartmentName;
        private SubComplaintStatus status;
        private WorkerDetailsDTO workerDetails;
        private Instant assignedAt;
        private Instant resolvedAt;
        private String resolutionNote;
        private String solutionImageUrl;
    }
    
    @Data
    @Builder
    public static class WorkerDetailsDTO {
        private String workerName;
        private String assignedByName;
    }
}
