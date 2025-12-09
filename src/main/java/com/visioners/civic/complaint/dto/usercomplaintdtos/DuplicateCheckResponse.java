package com.visioners.civic.complaint.dto.usercomplaintdtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class DuplicateCheckResponse{
        String status;               // NO_DUPLICATE | POSSIBLE_DUPLICATE
        Double similarityScore;
        List<SimilarComplaintDTO> matches;
}
