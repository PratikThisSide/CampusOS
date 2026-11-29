package com.campus.erp.timetable.ai;

import com.campus.erp.ai.agent.AiAutonomyLevel;

public record TimetableAiConfigDTO(
    boolean automationEnabled,
    AiAutonomyLevel autonomyLevel,
    Double minConfidenceThreshold,
    String requireApprovalFor,
    String updatedBy
) {
    public static TimetableAiConfigDTO fromEntity(TimetableAiConfig config) {
        return new TimetableAiConfigDTO(
            config.isAutomationEnabled(),
            config.getAutonomyLevel(),
            config.getMinConfidenceThreshold(),
            config.getRequireApprovalFor(),
            config.getUpdatedBy()
        );
    }
}
