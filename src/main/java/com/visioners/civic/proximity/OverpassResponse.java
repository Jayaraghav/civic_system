package com.visioners.civic.proximity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OverpassResponse(
        List<Element> elements
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Element(
            Long id,
            String type,
            Double lat,
            Double lon,
            Center center,
            Map<String, String> tags
    ) {}
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Center(
            Double lat,
            Double lon
    ) {}
}

