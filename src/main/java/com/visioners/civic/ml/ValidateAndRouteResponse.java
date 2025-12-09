package com.visioners.civic.ml;

import java.util.Map;

public record ValidateAndRouteResponse(
    String prediction_label,
    Double confidence,
    String caption,
    String reason,
    Map<String, Double> department_confidence_scores
) {
    
}
