package com.campus.erp.ai.agent;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlacementEligibilityAutomationHandler implements AiAutomationHandler {

    private final AiPolicyEngine policyEngine;

    public PlacementEligibilityAutomationHandler(AiPolicyEngine policyEngine) {
        this.policyEngine = policyEngine;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.PLACEMENT_ELIGIBILITY_CHANGED;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.PLACEMENT_ELIGIBILITY_CHANGED
            || event.getEventType() == AiEventType.PLACEMENT_DRIVE_CREATED;
    }

    @Override
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        String summary = "Placement drive eligibility evaluation for drive/candidate " + event.getTargetEntityId();
        String reasoning = "Placement criteria updated. Candidate shortlist synchronization recommended.";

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
        AiAction notify = new AiAction(
            event.getId(),
            decision.getId(),
            AiActionType.NOTIFY_STUDENT,
            AiActionStatus.PROPOSED,
            "PLACEMENT_DRIVE",
            event.getTargetEntityId(),
            "{\"message\":\"Placement eligibility synchronization proposed\"}"
        );

        return List.of(notify);
    }
}
