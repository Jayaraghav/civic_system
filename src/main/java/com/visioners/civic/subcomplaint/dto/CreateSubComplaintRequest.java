package com.visioners.civic.subcomplaint.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubComplaintRequest {
    
    @NotBlank(message = "Complaint ID is required")
    private String complaintId;
    
    @Size(max = 1000, message = "General note cannot exceed 1000 characters")
    private String generalNote;
    
    @NotEmpty(message = "At least one department assignment is required")
    @Valid
    private List<DepartmentAssignmentRequest> assignments;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentAssignmentRequest {
        
        @NotNull(message = "Department ID is required")
        private Long departmentId;
        
        @NotBlank(message = "Note is required")
        @Size(max = 1000, message = "Note cannot exceed 1000 characters")
        private String note;
    }
}
