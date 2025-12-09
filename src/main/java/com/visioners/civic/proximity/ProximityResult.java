package com.visioners.civic.proximity;

import java.util.List;

public record ProximityResult(
        List<String> tags,
        double score
) {}
