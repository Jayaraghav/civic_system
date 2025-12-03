package com.visioners.civic.subcomplaint.dto;

import java.time.Instant;
import java.util.List;

import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubComplaintResponse {
    
    private String subComplaintId;
    private String parentComplaintId;
    private String originDepartmentName;
    private Long originDepartmentId;
    private SubComplaintStatus status;
    private String generalNote;
    private List<AssignmentInfo> assignments;
    private Instant createdAt;
    private Instant updatedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignmentInfo {
        private String subComplaintId;
        private Long targetDepartmentId;
        private String targetDepartmentName;
        private String note;
        private SubComplaintStatus status;
        private String assignedToStaffName;
        private Long assignedToStaffId;
        private Instant assignedAt;
        private String resolutionNote;
        private Instant resolvedAt;
        private String imageUrl;
        private String solutionImageUrl;
    }
}
