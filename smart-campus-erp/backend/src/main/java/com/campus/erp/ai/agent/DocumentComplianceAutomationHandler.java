package com.campus.erp.ai.agent;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentComplianceAutomationHandler implements AiAutomationHandler {

    private final AiPolicyEngine policyEngine;

    public DocumentComplianceAutomationHandler(AiPolicyEngine policyEngine) {
        this.policyEngine = policyEngine;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.DOCUMENT_MISSING;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.DOCUMENT_MISSING
            || event.getEventType() == AiEventType.DOCUMENT_VERIFICATION_REQUIRED;
    }

    @Override
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        String summary = "Mandatory document missing or pending verification for entity " + event.getTargetEntityId();
        String reasoning = "Student verification profile is incomplete. Institutional guidelines mandate automated compliance reminders.";

        return new AiDecision(
            event.getId(),
            AiDecisionType.PROPOSE_AUTOMATION,
            summary,
            reasoning,
            null,
            level,
            getClass().getSimpleName()
        );
    }

    @Override
    public List<AiAction> createProposedActions(AiEvent event, AiDecision decision, AiExecutionContext context) {
        AiAction requestReupload = new AiAction(
            event.getId(),
            decision.getId(),
            AiActionType.REQUEST_DOCUMENT_REUPLOAD,
            AiActionStatus.PROPOSED,
            "STUDENT",
            event.getTargetEntityId(),
            "{\"complianceType\":\"MANDATORY_DOCUMENT\",\"status\":\"REMINDER_PROPOSED\"}"
        );

        return List.of(requestReupload);
    }
}
