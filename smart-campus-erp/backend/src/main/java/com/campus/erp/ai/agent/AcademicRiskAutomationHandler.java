package com.campus.erp.ai.agent;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AcademicRiskAutomationHandler implements AiAutomationHandler {

    private final AiPolicyEngine policyEngine;

    public AcademicRiskAutomationHandler(AiPolicyEngine policyEngine) {
        this.policyEngine = policyEngine;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.STUDENT_ACADEMIC_RISK;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.STUDENT_ACADEMIC_RISK
            || event.getEventType() == AiEventType.EXAM_RESULT_PUBLISHED
            || event.getEventType() == AiEventType.STUDENT_SEMESTER_ADVANCED;
    }

    @Override
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        String summary = "Academic performance standing evaluation for student " + event.getTargetEntityId();
        String reasoning = "Academic performance signals require mentor review and exam performance audit.";

        return new AiDecision(
            event.getId(),
            AiDecisionType.RECOMMEND_ACTION,
            summary,
            reasoning,
            null,
            level,
            getClass().getSimpleName()
        );
    }

    @Override
    public List<AiAction> createProposedActions(AiEvent event, AiDecision decision, AiExecutionContext context) {
        AiAction reviewAction = new AiAction(
            event.getId(),
            decision.getId(),
            AiActionType.SCHEDULE_EXAM_REVIEW,
            AiActionStatus.PROPOSED,
            "STUDENT",
            event.getTargetEntityId(),
            "{\"reviewType\":\"ACADEMIC_PERFORMANCE_AUDIT\"}"
        );

        return List.of(reviewAction);
    }
}
