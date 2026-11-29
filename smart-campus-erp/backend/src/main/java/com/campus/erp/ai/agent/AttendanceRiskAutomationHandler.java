package com.campus.erp.ai.agent;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AttendanceRiskAutomationHandler implements AiAutomationHandler {

    private final AiPolicyEngine policyEngine;

    public AttendanceRiskAutomationHandler(AiPolicyEngine policyEngine) {
        this.policyEngine = policyEngine;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.STUDENT_ATTENDANCE_RISK;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.STUDENT_ATTENDANCE_RISK
            || event.getEventType() == AiEventType.ATTENDANCE_THRESHOLD_CROSSED;
    }

    @Override
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        String summary = "Attendance risk breached for student " + event.getTargetEntityId();
        String reasoning = "Student cumulative attendance has fallen below 75% examination eligibility threshold. " +
                "Early warning intervention is recommended for academic mentor review.";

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
        AiAction flagRisk = new AiAction(
            event.getId(),
            decision.getId(),
            AiActionType.FLAG_ATTENDANCE_RISK,
            AiActionStatus.PROPOSED,
            "STUDENT",
            event.getTargetEntityId(),
            "{\"threshold\":75.0,\"action\":\"FLAG_ACADEMIC_INTERVENTION\"}"
        );

        AiAction notifyStudent = new AiAction(
            event.getId(),
            decision.getId(),
            AiActionType.NOTIFY_STUDENT,
            AiActionStatus.PROPOSED,
            "STUDENT",
            event.getTargetEntityId(),
            "{\"message\":\"Attendance alert: Your course attendance is below the 75% eligibility threshold.\"}"
        );

        return List.of(flagRisk, notifyStudent);
    }
}
