package com.campus.erp.ai.agent;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AcademicResultsAutomationHandler implements AiAutomationHandler {

    private final AiPolicyEngine policyEngine;

    public AcademicResultsAutomationHandler(AiPolicyEngine policyEngine) {
        this.policyEngine = policyEngine;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.EXAM_RESULT_PUBLISHED;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.EXAM_RESULT_PUBLISHED
                || event.getEventType() == AiEventType.RESULT_ANOMALY_DETECTED
                || event.getEventType() == AiEventType.RESULT_SUBMITTED
                || event.getEventType() == AiEventType.ACADEMIC_PROGRESSION_CHANGED;
    }

    @Override
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        String summary;
        String reasoning;

        switch (event.getEventType()) {
            case RESULT_ANOMALY_DETECTED:
                summary = "Academic anomaly identified during result processing: " + event.getTargetEntityId();
                reasoning = "Statistical anomaly pattern detected in course cohort. Administrative review mandated prior to publication.";
                break;
            case RESULT_SUBMITTED:
                summary = "Faculty submitted course results for departmental review: " + event.getTargetEntityId();
                reasoning = "Marks completion verified. HOD notified for syllabus compliance and approval.";
                break;
            case ACADEMIC_PROGRESSION_CHANGED:
                summary = "Student academic progression standing evaluated: " + event.getTargetEntityId();
                reasoning = "Authoritative credit and backlog calculation requires student notification and advisory tracking.";
                break;
            case EXAM_RESULT_PUBLISHED:
            default:
                summary = "Official examination results published: " + event.getTargetEntityId();
                reasoning = "Results officially signed and released to student portal. Student notifications dispatched.";
                break;
        }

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
        List<AiAction> actions = new ArrayList<>();

        switch (event.getEventType()) {
            case RESULT_ANOMALY_DETECTED:
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.FLAG_ACADEMIC_ANOMALY,
                        AiActionStatus.PROPOSED,
                        "EXAM",
                        event.getTargetEntityId(),
                        "{\"reviewRequired\":true,\"notification\":\"HOD_ALERT\"}"
                ));
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.NOTIFY_HOD,
                        AiActionStatus.PROPOSED,
                        "HOD",
                        event.getTargetEntityId(),
                        "{\"title\":\"Academic Anomaly Alert\",\"message\":\"Exam results flagged for administrative review\"}"
                ));
                break;

            case RESULT_SUBMITTED:
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.NOTIFY_HOD,
                        AiActionStatus.PROPOSED,
                        "HOD",
                        event.getTargetEntityId(),
                        "{\"title\":\"Results Submitted for Approval\",\"message\":\"Course marks submitted and ready for review\"}"
                ));
                break;

            case ACADEMIC_PROGRESSION_CHANGED:
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.CREATE_BACKLOG_REMINDER,
                        AiActionStatus.PROPOSED,
                        "STUDENT",
                        event.getTargetEntityId(),
                        "{\"reminderType\":\"BACKLOG_REMEDIATION\"}"
                ));
                break;

            case EXAM_RESULT_PUBLISHED:
            default:
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.NOTIFY_STUDENT,
                        AiActionStatus.PROPOSED,
                        "EXAM",
                        event.getTargetEntityId(),
                        "{\"title\":\"Exam Result Published\",\"message\":\"Your semester examination results have been published\"}"
                ));
                break;
        }

        return actions;
    }
}
