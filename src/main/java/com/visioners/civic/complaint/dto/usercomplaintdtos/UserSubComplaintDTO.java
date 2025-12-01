package com.visioners.civic.complaint.dto.usercomplaintdtos;

import java.time.Instant;
import java.util.List;

import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSubComplaintDTO {
    private String subComplaintId;
    private String originDepartmentName;
    private Instant createdAt;
    private List<TargetDepartmentInfo> targetDepartments;
    
    @Data
    @Builder
    public static class TargetDepartmentInfo {
        private String targetDepartmentName;
        private SubComplaintStatus status;
        private Instant assignedAt;
    }
}
