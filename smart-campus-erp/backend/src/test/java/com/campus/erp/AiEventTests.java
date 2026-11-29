package com.campus.erp;

import com.campus.erp.ai.agent.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AiEventTests {

    @Autowired
    private AiEventService eventService;

    @Autowired
    private AiEventRepository eventRepository;

    @Test
    @DisplayName("Should publish, persist and retrieve AI events with proper metadata")
    void testPublishAndRetrieveEvent() {
        UUID studentId = UUID.randomUUID();
        String idempotencyKey = "TEST:ATTENDANCE_RISK:" + studentId;

        AiEvent event = eventService.publishEvent(
                AiEventType.STUDENT_ATTENDANCE_RISK,
                "ATTENDANCE_SERVICE",
                AiEventSeverity.HIGH,
                "STUDENT",
                studentId,
                idempotencyKey,
                "{\"attendancePercentage\":68.5}"
        );

        assertNotNull(event.getId());
        assertEquals(AiEventType.STUDENT_ATTENDANCE_RISK, event.getEventType());
        assertEquals("ATTENDANCE_SERVICE", event.getSourceModule());
        assertEquals(AiEventSeverity.HIGH, event.getSeverity());
        assertEquals(idempotencyKey, event.getIdempotencyKey());

        AiEventDTO dto = eventService.getEventById(event.getId());
        assertNotNull(dto);
        assertEquals(event.getId(), dto.id());
        assertEquals("STUDENT", dto.targetEntityType());
        assertEquals(studentId, dto.targetEntityId());
    }

    @Test
    @DisplayName("Idempotency guarantee: publishing duplicate event key returns existing record without creating duplicate")
    void testIdempotencyDeduplication() {
        UUID studentId = UUID.randomUUID();
        String idempotencyKey = "IDEMPOTENT_KEY_12345";

        AiEvent first = eventService.publishEvent(
                AiEventType.DOCUMENT_MISSING,
                "DOCUMENT_SERVICE",
                AiEventSeverity.MEDIUM,
                "STUDENT",
                studentId,
                idempotencyKey,
                "{\"missingType\":\"GOVERNMENT_ID\"}"
        );

        AiEvent second = eventService.publishEvent(
                AiEventType.DOCUMENT_MISSING,
                "DOCUMENT_SERVICE",
                AiEventSeverity.MEDIUM,
                "STUDENT",
                studentId,
                idempotencyKey,
                "{\"missingType\":\"GOVERNMENT_ID\"}"
        );

        assertEquals(first.getId(), second.getId(), "Duplicate publication must return identical event ID");
        long count = eventRepository.findAll().stream()
                .filter(e -> idempotencyKey.equals(e.getIdempotencyKey()))
                .count();
        assertEquals(1, count, "Database must strictly contain exactly one record for the idempotency key");
    }

    @Test
    @DisplayName("Should filter events by type, status, and severity")
    void testEventFiltering() {
        UUID targetId = UUID.randomUUID();
        eventService.publishEvent(
                AiEventType.TIMETABLE_CONFLICT,
                "TIMETABLE_SERVICE",
                AiEventSeverity.CRITICAL,
                "SECTION",
                targetId,
                "TT_CLASH_" + UUID.randomUUID(),
                null
        );

        Page<AiEventDTO> results = eventService.getEvents(
                AiEventType.TIMETABLE_CONFLICT,
                null,
                AiEventSeverity.CRITICAL,
                PageRequest.of(0, 10)
        );

        assertFalse(results.isEmpty());
        assertTrue(results.getContent().stream().allMatch(e -> e.eventType() == AiEventType.TIMETABLE_CONFLICT));
        assertTrue(results.getContent().stream().allMatch(e -> e.severity() == AiEventSeverity.CRITICAL));
    }
}

