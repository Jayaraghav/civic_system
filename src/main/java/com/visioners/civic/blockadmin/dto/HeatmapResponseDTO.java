package com.visioners.civic.blockadmin.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapResponseDTO {
    
    private String blockName;
    private Integer totalComplaints;
    private List<HeatmapComplaintDTO> complaints;
}
