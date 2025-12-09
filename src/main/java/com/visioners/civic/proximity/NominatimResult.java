package com.visioners.civic.proximity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record NominatimResult(
        String display_name,
        double lat,
        double lon,
        String type,
        String category
) {}