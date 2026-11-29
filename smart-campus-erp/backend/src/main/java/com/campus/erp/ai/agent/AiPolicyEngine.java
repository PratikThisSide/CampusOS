package com.campus.erp.ai.agent;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

@Service
public class AiPolicyEngine {

    private final Map<AiEventType, AiAutonomyLevel> eventPolicies = new EnumMap<>(AiEventType.class);
    private final Map<AiActionType, AiAutonomyLevel> actionPolicies = new EnumMap<>(AiActionType.class);

    public AiPolicyEngine() {
        // Event Autonomy Matrix
        eventPolicies.put(AiEventType.TIMETABLE_CONFLICT, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.CLASS_VACANCY, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.FACULTY_UNAVAILABLE, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.ATTENDANCE_THRESHOLD_CROSSED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.STUDENT_ATTENDANCE_RISK, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.EXAM_RESULT_PUBLISHED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.RESULT_CALCULATION_COMPLETED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.RESULT_SUBMITTED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.RESULT_REVIEW_REQUIRED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.RESULT_ANOMALY_DETECTED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.RESULT_APPROVED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.RESULT_LOCKED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.RESULT_CORRECTION_REQUESTED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.TRANSCRIPT_GENERATED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.TRANSCRIPT_INVALIDATED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.ACADEMIC_PROGRESSION_CHANGED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.STUDENT_ACADEMIC_RISK, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.PLACEMENT_DRIVE_CREATED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.PLACEMENT_ELIGIBILITY_CHANGED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.DOCUMENT_MISSING, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        eventPolicies.put(AiEventType.DOCUMENT_VERIFICATION_REQUIRED, AiAutonomyLevel.RECOMMEND);
        eventPolicies.put(AiEventType.STUDENT_SEMESTER_ADVANCED, AiAutonomyLevel.OBSERVE);
        eventPolicies.put(AiEventType.SYSTEM_ANOMALY, AiAutonomyLevel.OBSERVE);

        // Action Autonomy Matrix
        actionPolicies.put(AiActionType.NOTIFY_FACULTY, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.NOTIFY_STUDENT, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.NOTIFY_HOD, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.FLAG_ATTENDANCE_RISK, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.PROPOSE_TIMETABLE_CHANGE, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.SCHEDULE_EXAM_REVIEW, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.REQUEST_DOCUMENT_REUPLOAD, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.ASSIGN_SUBSTITUTE_FACULTY, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.FLAG_ACADEMIC_ANOMALY, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.REQUEST_RESULT_CORRECTION, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.LOCK_EXAM_RESULT, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.GENERATE_TRANSCRIPT, AiAutonomyLevel.RECOMMEND);
        actionPolicies.put(AiActionType.CREATE_BACKLOG_REMINDER, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.CREATE_COUNSELING_RECOMMENDATION, AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK);
        actionPolicies.put(AiActionType.AUDIT_LOG_ENTRY, AiAutonomyLevel.AUTONOMOUS);
    }

    public AiAutonomyLevel getAutonomyLevel(AiEventType eventType) {
        return eventPolicies.getOrDefault(eventType, AiAutonomyLevel.OBSERVE);
    }

    public AiAutonomyLevel getActionAutonomyLevel(AiActionType actionType) {
        return actionPolicies.getOrDefault(actionType, AiAutonomyLevel.RECOMMEND);
    }

    public boolean isActionPermitted(AiActionType actionType, AiAutonomyLevel allowedLevel) {
        // Strict safety rule: in Phase 10.1, real automated domain mutations remain disabled
        if (allowedLevel == AiAutonomyLevel.OBSERVE) {
            return false;
        }
        AiAutonomyLevel requiredLevel = getActionAutonomyLevel(actionType);
        return allowedLevel.ordinal() >= requiredLevel.ordinal();
    }

    public Map<String, AiAutonomyLevel> getPolicySummary() {
        Map<String, AiAutonomyLevel> summary = new java.util.HashMap<>();
        for (Map.Entry<AiEventType, AiAutonomyLevel> entry : eventPolicies.entrySet()) {
            summary.put(entry.getKey().name(), entry.getValue());
        }
        return Collections.unmodifiableMap(summary);
    }
}
