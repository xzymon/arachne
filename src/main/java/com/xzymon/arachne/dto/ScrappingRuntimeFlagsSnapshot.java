package com.xzymon.arachne.dto;

import java.time.Instant;

public record ScrappingRuntimeFlagsSnapshot(
        boolean requestsProcessingActive,
        boolean articlesProcessingActive,
        Instant updatedAt
) {}
