package com.campus.erp;

import com.campus.erp.ai.agent.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AiOrchestratorTests {

    @Autowired
    private AiOrchestrator orchestrator;

    @Autowired
    private AiEventService eventService;

    @Autowired
    private AiDecisionRepository decisionRepository;

    @Autowired
    private AiActionRepository actionRepository;

    @Test
    @DisplayName("Orchestrator resolves AttendanceRiskAutomationHandler and formulates decision & proposed actions")
    void testOrchestratorAttendanceRiskEvaluation() {
        UUID studentId = UUID.randomUUID();
        AiEvent event = eventService.publishEvent(
                AiEventType.STUDENT_ATTENDANCE_RISK,
                "ATTENDANCE",
                AiEventSeverity.HIGH,
                "STUDENT",
                studentId,
                "ORCH_ATT_" + UUID.randomUUID(),
                "{\"attendancePercentage\":64.0}"
        );

        AiDecision decision = orchestrator.processEvent(event.getId(), AiExecutionContext.system());
        assertNotNull(decision);
        assertEquals(AiDecisionType.RECOMMEND_ACTION, decision.getDecisionType());
        assertEquals("AttendanceRiskAutomationHandler", decision.getHandlerName());
        assertEquals(AiAutonomyLevel.RECOMMEND, decision.getAutonomyLevel());
        assertNotNull(decision.getReasoning());

        var actions = actionRepository.findByEventIdOrderByCreatedAtDesc(event.getId());
        assertFalse(actions.isEmpty(), "Proposed actions must be recorded for attendance risk");
        assertTrue(actions.stream().anyMatch(a -> a.getActionType() == AiActionType.FLAG_ATTENDANCE_RISK));
        assertTrue(actions.stream().allMatch(a -> a.getActionStatus() == AiActionStatus.PROPOSED), "Actions in 10.1 must remain PROPOSED");
    }

    @Test
    @DisplayName("Orchestrator resolves TimetableConflictAutomationHandler for timetable clashes")
    void testOrchestratorTimetableConflict() {
        UUID sectionId = UUID.randomUUID();
        AiEvent event = eventService.publishEvent(
                AiEventType.TIMETABLE_CONFLICT,
                "TIMETABLE",
                AiEventSeverity.CRITICAL,
                "SECTION",
                sectionId,
                "ORCH_TT_" + UUID.randomUUID(),
                "{\"clashSlots\":[1, 2]}"
        );

        AiDecision decision = orchestrator.processEvent(event.getId(), AiExecutionContext.system());
        assertNotNull(decision);
        assertEquals(AiDecisionType.RECOMMEND_ACTION, decision.getDecisionType());
        assertEquals("TimetableConflictAutomationHandler", decision.getHandlerName());

        var actions = actionRepository.findByEventIdOrderByCreatedAtDesc(event.getId());
        assertTrue(actions.stream().anyMatch(a -> a.getActionType() == AiActionType.PROPOSE_TIMETABLE_CHANGE));
    }

    @Test
    @DisplayName("Orchestrator falls back safely to audit journal decision when event type has no active handler")
    void testOrchestratorUnknownEventFallback() {
        UUID anomalyId = UUID.randomUUID();
        AiEvent event = eventService.publishEvent(
                AiEventType.SYSTEM_ANOMALY,
                "INFRA_MONITOR",
                AiEventSeverity.MEDIUM,
                "NODE",
                anomalyId,
                "ANOMALY_" + UUID.randomUUID(),
                "{\"metric\":\"HIGH_MEMORY\"}"
        );

        AiDecision decision = orchestrator.processEvent(event.getId(), AiExecutionContext.system());
        assertNotNull(decision);
        assertEquals(AiDecisionType.NO_ACTION_REQUIRED, decision.getDecisionType());
        assertEquals(AiAutonomyLevel.OBSERVE, decision.getAutonomyLevel());
    }
}

