package com.campus.erp.ai.agent;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record AiEventDTO(
    UUID id,
    AiEventType eventType,
    String sourceModule,
    AiEventSeverity severity,
    AiEventStatus status,
    UUID actorId,
    String actorUsername,
    String actorRole,
    String targetEntityType,
    UUID targetEntityId,
    String idempotencyKey,
    String metadata,
    String errorMessage,
    LocalDateTime createdAt,
    LocalDateTime processedAt,
    List<AiDecisionDTO> decisions,
    List<AiActionDTO> actions
) {
    public static AiEventDTO fromEntity(AiEvent event) {
        return fromEntityWithDetails(event, Collections.emptyList(), Collections.emptyList());
    }

    public static AiEventDTO fromEntityWithDetails(AiEvent event, List<AiDecisionDTO> decisions, List<AiActionDTO> actions) {
        return new AiEventDTO(
            event.getId(),
            event.getEventType(),
            event.getSourceModule(),
            event.getSeverity(),
            event.getStatus(),
            event.getActorId(),
            event.getActorUsername(),
            event.getActorRole(),
            event.getTargetEntityType(),
            event.getTargetEntityId(),
            event.getIdempotencyKey(),
            event.getMetadata(),
            event.getErrorMessage(),
            event.getCreatedAt(),
            event.getProcessedAt(),
            decisions,
            actions
        );
    }
}
