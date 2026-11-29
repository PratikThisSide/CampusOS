package com.campus.erp;

import com.campus.erp.ai.agent.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AiPolicyTests {

    @Autowired
    private AiPolicyEngine policyEngine;

    @Test
    @DisplayName("Should assign proper default autonomy levels for standard ERP events")
    void testDefaultAutonomyMatrix() {
        assertEquals(AiAutonomyLevel.RECOMMEND, policyEngine.getAutonomyLevel(AiEventType.TIMETABLE_CONFLICT));
        assertEquals(AiAutonomyLevel.RECOMMEND, policyEngine.getAutonomyLevel(AiEventType.STUDENT_ATTENDANCE_RISK));
        assertEquals(AiAutonomyLevel.RECOMMEND, policyEngine.getAutonomyLevel(AiEventType.STUDENT_ACADEMIC_RISK));
        assertEquals(AiAutonomyLevel.AUTO_EXECUTE_LOW_RISK, policyEngine.getAutonomyLevel(AiEventType.DOCUMENT_MISSING));
        assertEquals(AiAutonomyLevel.OBSERVE, policyEngine.getAutonomyLevel(AiEventType.EXAM_RESULT_PUBLISHED));
    }

    @Test
    @DisplayName("Policy Engine forbids automated execution when autonomy is restricted to OBSERVE")
    void testObservePolicyPreventsExecution() {
        boolean permitted = policyEngine.isActionPermitted(AiActionType.NOTIFY_FACULTY, AiAutonomyLevel.OBSERVE);
        assertFalse(permitted, "Actions must not execute under OBSERVE policy");
    }

    @Test
    @DisplayName("Policy summary exposes all event types with their configured levels")
    void testPolicySummary() {
        var summary = policyEngine.getPolicySummary();
        assertNotNull(summary);
        assertTrue(summary.containsKey(AiEventType.TIMETABLE_CONFLICT.name()));
        assertTrue(summary.containsKey(AiEventType.STUDENT_ATTENDANCE_RISK.name()));
    }
}

