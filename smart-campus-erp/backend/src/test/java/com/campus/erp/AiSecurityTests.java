package com.campus.erp;

import com.campus.erp.ai.agent.*;
import com.campus.erp.auth.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AiSecurityTests {

    @Autowired
    private AiEventService eventService;

    @Autowired
    private UserRepository userRepository;

    private User studentUser1;
    private User studentUser2;
    private User adminUser;
    private UUID studentId1;
    private UUID studentId2;

    @BeforeEach
    void setUp() {
        studentId1 = UUID.randomUUID();
        studentId2 = UUID.randomUUID();

        studentUser1 = new User("ai_student1", "ai_s1@test.com", "hash", UserRole.STUDENT);
        studentUser1.setStudentId(studentId1);
        studentUser1 = userRepository.save(studentUser1);

        studentUser2 = new User("ai_student2", "ai_s2@test.com", "hash", UserRole.STUDENT);
        studentUser2.setStudentId(studentId2);
        studentUser2 = userRepository.save(studentUser2);

        adminUser = new User("ai_admin", "ai_admin@test.com", "hash", UserRole.ADMIN);
        adminUser = userRepository.save(adminUser);
    }

    private void authenticate(User user) {
        SecurityUser secUser = new SecurityUser(user);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                secUser, null, secUser.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Student user can only view AI events where targetEntityId matches their own student ID")
    void testStudentScopingOnEvents() {
        // Publish event for student 1
        eventService.publishEvent(
                AiEventType.STUDENT_ATTENDANCE_RISK,
                "ATTENDANCE",
                AiEventSeverity.HIGH,
                "STUDENT",
                studentId1,
                "SEC_S1_" + UUID.randomUUID(),
                null
        );

        // Publish event for student 2
        eventService.publishEvent(
                AiEventType.DOCUMENT_MISSING,
                "DOCUMENTS",
                AiEventSeverity.LOW,
                "STUDENT",
                studentId2,
                "SEC_S2_" + UUID.randomUUID(),
                null
        );

        // As Student 1:
        authenticate(studentUser1);
        Page<AiEventDTO> s1Events = eventService.getEvents(null, null, null, PageRequest.of(0, 20));
        assertFalse(s1Events.isEmpty());
        assertTrue(s1Events.getContent().stream().allMatch(e -> studentId1.equals(e.targetEntityId())),
                "Student 1 must only see events targeting student 1");

        // As Student 2:
        authenticate(studentUser2);
        Page<AiEventDTO> s2Events = eventService.getEvents(null, null, null, PageRequest.of(0, 20));
        assertFalse(s2Events.isEmpty());
        assertTrue(s2Events.getContent().stream().allMatch(e -> studentId2.equals(e.targetEntityId())),
                "Student 2 must only see events targeting student 2");

        // As Admin:
        authenticate(adminUser);
        Page<AiEventDTO> adminEvents = eventService.getEvents(null, null, null, PageRequest.of(0, 20));
        assertTrue(adminEvents.getTotalElements() >= 2, "Admin has institution-wide visibility");
    }

    @Test
    @DisplayName("Student cannot view individual foreign event details via getEventById")
    void testStudentForeignEventIdorDenied() {
        AiEvent foreignEvent = eventService.publishEvent(
                AiEventType.STUDENT_ACADEMIC_RISK,
                "RESULTS",
                AiEventSeverity.HIGH,
                "STUDENT",
                studentId2,
                "SEC_IDOR_" + UUID.randomUUID(),
                null
        );

        authenticate(studentUser1);
        assertThrows(AccessDeniedException.class, () -> eventService.getEventById(foreignEvent.getId()),
                "Student 1 must be forbidden from accessing Student 2 event details");
    }
}

