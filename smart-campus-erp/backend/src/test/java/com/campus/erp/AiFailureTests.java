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
class AiFailureTests {

    @Autowired
    private AiOrchestrator orchestrator;

    @Autowired
    private AiEventService eventService;

    @Test
    @DisplayName("Orchestrator handles non-existent event ID gracefully without throwing unhandled exception")
    void testNonExistentEventId() {
        AiDecision decision = orchestrator.processEvent(UUID.randomUUID(), AiExecutionContext.system());
        assertNull(decision);
    }

    @Test
    @DisplayName("Orchestrator records deterministic rule engine decision transparently when LLM provider is not available")
    void testGeminiUnavailableGracefulHandling() {
        UUID targetId = UUID.randomUUID();
        AiEvent event = eventService.publishEvent(
                AiEventType.DOCUMENT_MISSING,
                "DOCUMENTS",
                AiEventSeverity.LOW,
                "STUDENT",
                targetId,
                "FAIL_TEST_" + UUID.randomUUID(),
                "{\"missingType\":\"PHOTO\"}"
        );

        AiDecision decision = orchestrator.processEvent(event.getId(), AiExecutionContext.system());
        assertNotNull(decision);
        assertNotNull(decision.getAiProviderUsed(), "Provider used must be recorded transparently (rule_engine or active)");
        assertNull(decision.getConfidence(), "No fake confidence score when not computed");
    }
}

