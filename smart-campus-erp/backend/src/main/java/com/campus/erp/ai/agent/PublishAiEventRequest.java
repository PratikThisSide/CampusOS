package com.campus.erp.ai.agent;

import java.util.UUID;

public record PublishAiEventRequest(
    AiEventType eventType,
    String sourceModule,
    AiEventSeverity severity,
    String targetEntityType,
    UUID targetEntityId,
    String idempotencyKey,
    String metadata
) {}
