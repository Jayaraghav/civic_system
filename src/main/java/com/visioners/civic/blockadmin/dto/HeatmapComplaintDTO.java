package com.visioners.civic.blockadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapComplaintDTO {
    
    private String complaintId;
    private Long supportCount;
    private Double longitude;
    private Double latitude;
}
