package com.campus.erp.ai.agent;

import java.time.LocalDateTime;
import java.util.UUID;

public record AiActionDTO(
    UUID id,
    UUID eventId,
    UUID decisionId,
    AiActionType actionType,
    AiActionStatus actionStatus,
    String targetEntityType,
    UUID targetEntityId,
    String actionPayload,
    String executionResult,
    String errorMessage,
    UUID actorId,
    LocalDateTime createdAt,
    LocalDateTime executedAt
) {
    public static AiActionDTO fromEntity(AiAction action) {
        return new AiActionDTO(
            action.getId(),
            action.getEventId(),
            action.getDecisionId(),
            action.getActionType(),
            action.getActionStatus(),
            action.getTargetEntityType(),
            action.getTargetEntityId(),
            action.getActionPayload(),
            action.getExecutionResult(),
            action.getErrorMessage(),
            action.getActorId(),
            action.getCreatedAt(),
            action.getExecutedAt()
        );
    }
}
