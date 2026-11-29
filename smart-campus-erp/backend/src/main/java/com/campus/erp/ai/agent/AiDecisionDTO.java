package com.campus.erp.ai.agent;

import java.time.LocalDateTime;
import java.util.UUID;

public record AiDecisionDTO(
    UUID id,
    UUID eventId,
    AiDecisionType decisionType,
    String summary,
    String reasoning,
    Double confidence,
    AiAutonomyLevel autonomyLevel,
    String handlerName,
    String aiProviderUsed,
    String aiModelUsed,
    LocalDateTime createdAt
) {}
