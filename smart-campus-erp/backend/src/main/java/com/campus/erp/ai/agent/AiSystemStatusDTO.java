package com.campus.erp.ai.agent;

import java.util.List;
import java.util.Map;

public record AiSystemStatusDTO(
    boolean enabled,
    String activeProvider,
    boolean providerAvailable,
    String providerStatusMessage,
    long totalEventsProcessed,
    long pendingEventsCount,
    long failedEventsCount,
    Map<String, AiAutonomyLevel> configuredAutonomyPolicies,
    List<String> registeredHandlers
) {}
