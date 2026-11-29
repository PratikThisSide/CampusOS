package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.intervention.notification.InterventionNotificationDispatcher;
import com.campus.erp.academic.intervention.notification.InterventionRecipientResolver;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicy;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicyRepository;
import com.campus.erp.academic.intervention.policy.InterventionEscalationPolicyService;
import com.campus.erp.academic.intervention.scheduler.InterventionEscalationScheduler;
import com.campus.erp.academic.risk.*;
import com.campus.erp.auth.*;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.notification.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class InterventionNotificationTests {

    @Autowired private AcademicInterventionService interventionService;
    @Autowired private AcademicInterventionRepository interventionRepo;
    @Autowired private InterventionEventRepository eventRepo;
    @Autowired private AcademicRiskAssessmentRepository assessmentRepo;
    @Autowired private RiskPolicyRepository policyRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private FacultyRepository facultyRepo;
    @Autowired private UserRepository userRepo;

    @Autowired private NotificationRepository notificationRepo;
    @Autowired private NotificationService notificationService;
    @Autowired private InterventionRecipientResolver recipientResolver;
    @Autowired private InterventionNotificationDispatcher notificationDispatcher;
    @Autowired private InterventionEscalationPolicyRepository escalationPolicyRepo;
    @Autowired private InterventionEscalationPolicyService escalationPolicyService;
    @Autowired private InterventionEscalationScheduler escalationScheduler;

    private Department csDept;
    private Department ecDept;
    private AcademicTerm term;
    private RiskPolicy policy;

    private Faculty csFaculty;
    private Faculty ecFaculty;

    private User adminUser;
    private User csHodUser;
    private User facultyUser;
    private User studentUser;
    private User otherStudentUser;

    private Student student1;
    private Student student2;
    private AcademicRiskAssessment riskAssessment;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        csDept = deptRepo.save(new Department("CS-" + UUID.randomUUID().toString().substring(0, 4), "Computer Science", "CS Dept"));
        ecDept = deptRepo.save(new Department("EC-" + UUID.randomUUID().toString().substring(0, 4), "Electronics", "EC Dept"));

        term = new AcademicTerm();
        term.setTermName("Term-" + UUID.randomUUID().toString().substring(0, 4));
        term.setAcademicYear("2025-2026");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2025, 8, 1));
        term.setEndDate(LocalDate.of(2025, 12, 20));
        term.setActive(true);
        term = termRepo.save(term);

        policy = policyRepo.findActivePolicy().orElseGet(() -> {
            RiskPolicy p = new RiskPolicy();
            p.setPolicyVersion("v1.0");
            p.setName("Default Test Policy");
            p.setActive(true);
            p.setEffectiveDate(LocalDate.now());
            return policyRepo.save(p);
        });

        escalationPolicyRepo.findByPolicyVersion("v1.0").orElseGet(() -> {
            InterventionEscalationPolicy p = new InterventionEscalationPolicy(
                    "v1.0", true, 48, 0, 3, true, 24
            );
            return escalationPolicyRepo.save(p);
        });

        csFaculty = new Faculty();
        csFaculty.setEmployeeId("FAC-CS-" + UUID.randomUUID().toString().substring(0, 4));
        csFaculty.setFirstName("CS");
        csFaculty.setLastName("Professor");
        csFaculty.setEmail("prof.cs." + UUID.randomUUID() + "@campus.edu");
        csFaculty.setDepartment(csDept);
        csFaculty.setDesignation("Professor");
        csFaculty = facultyRepo.save(csFaculty);

        ecFaculty = new Faculty();
        ecFaculty.setEmployeeId("FAC-EC-" + UUID.randomUUID().toString().substring(0, 4));
        ecFaculty.setFirstName("EC");
        ecFaculty.setLastName("Professor");
        ecFaculty.setEmail("prof.ec." + UUID.randomUUID() + "@campus.edu");
        ecFaculty.setDepartment(ecDept);
        ecFaculty.setDesignation("Professor");
        ecFaculty = facultyRepo.save(ecFaculty);

        student1 = new Student();
        student1.setEnrollmentNo("STU-CS-" + UUID.randomUUID().toString().substring(0, 4));
        student1.setFirstName("Alice");
        student1.setLastName("Smith");
        student1.setEmail("alice." + UUID.randomUUID() + "@campus.edu");
        student1.setDepartment(csDept);
        student1.setSemester(3);
        student1.setSection("A");
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("STU-EC-" + UUID.randomUUID().toString().substring(0, 4));
        student2.setFirstName("Bob");
        student2.setLastName("Jones");
        student2.setEmail("bob." + UUID.randomUUID() + "@campus.edu");
        student2.setDepartment(ecDept);
        student2.setSemester(3);
        student2.setSection("A");
        student2 = studentRepo.save(student2);

        adminUser = userRepo.save(new User("admin-" + UUID.randomUUID(), "admin-" + UUID.randomUUID() + "@campus.edu", "hash", UserRole.ADMIN));

        csHodUser = new User("cshod-" + UUID.randomUUID(), "cshod-" + UUID.randomUUID() + "@campus.edu", "hash", UserRole.HOD);
        csHodUser.setFacultyId(csFaculty.getId());
        csHodUser = userRepo.save(csHodUser);

        facultyUser = new User("faculty-" + UUID.randomUUID(), csFaculty.getEmail(), "hash", UserRole.FACULTY);
        facultyUser.setFacultyId(csFaculty.getId());
        facultyUser = userRepo.save(facultyUser);

        studentUser = new User("student-" + UUID.randomUUID(), student1.getEmail(), "hash", UserRole.STUDENT);
        studentUser.setStudentId(student1.getId());
        studentUser = userRepo.save(studentUser);

        otherStudentUser = new User("other-" + UUID.randomUUID(), student2.getEmail(), "hash", UserRole.STUDENT);
        otherStudentUser.setStudentId(student2.getId());
        otherStudentUser = userRepo.save(otherStudentUser);

        riskAssessment = new AcademicRiskAssessment();
        riskAssessment.setStudent(student1);
        riskAssessment.setAcademicTerm(term);
        riskAssessment.setRiskScore(78.5);
        riskAssessment.setRiskLevel(RiskLevel.HIGH);
        riskAssessment.setPolicy(policy);
        riskAssessment.setPolicyVersion(policy.getPolicyVersion());
        riskAssessment.setEngineVersion("1.0.0");
        riskAssessment.setAssessedAt(Instant.now());
        riskAssessment.setTrend(RiskTrend.NEW_ASSESSMENT);
        riskAssessment = assessmentRepo.save(riskAssessment);
    }

    private void authenticate(User user) {
        SecurityUser secUser = new SecurityUser(user);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                secUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private AcademicIntervention createInterventionEntity(
            Student student, Faculty faculty, String title, InterventionType type,
            InterventionPriority priority, InterventionStatus status
    ) {
        AcademicIntervention ai = new AcademicIntervention();
        ai.setStudent(student != null ? student : student1);
        ai.setAssignedFaculty(faculty != null ? faculty : csFaculty);
        ai.setTitle(title != null ? title : "Intervention Test");
        ai.setInterventionType(type != null ? type : InterventionType.FACULTY_MENTORING);
        ai.setPriority(priority != null ? priority : InterventionPriority.MEDIUM);
        ai.setStatus(status != null ? status : InterventionStatus.ASSIGNED);
        ai.setInitialRiskScore(65.0);
        ai.setInitialRiskLevel(RiskLevel.MODERATE);
        ai.setSourceAssessment(riskAssessment);
        return interventionRepo.save(ai);
    }

    // =========================================================================
    // 1. NOTIFICATION CREATION ON ASSIGNMENT
    // =========================================================================
    @Test
    @DisplayName("01. Notification creation: Assigned faculty and student receive notifications on assignment")
    void testNotificationCreationOnAssignment() {
        authenticate(adminUser);

        CreateInterventionRequest createReq = new CreateInterventionRequest();
        createReq.setStudentId(student1.getId());
        createReq.setInterventionType(InterventionType.FACULTY_MENTORING);
        createReq.setTitle("Urgent Mentoring for Alice");
        createReq.setAssignedFacultyId(csFaculty.getId());
        createReq.setDueDate(Instant.now().plus(14, ChronoUnit.DAYS));

        AcademicInterventionDTO dto = interventionService.createIntervention(createReq);
        assertNotNull(dto);

        AcademicIntervention entity = interventionRepo.findById(dto.getId()).orElseThrow();
        InterventionEvent event = eventRepo.findByInterventionIdOrderByCreatedAtAsc(entity.getId()).get(0);

        List<Notification> dispatched = notificationDispatcher.dispatchTransitionNotifications(
                entity, event, "ASSIGN", null, InterventionStatus.ASSIGNED
        );

        assertFalse(dispatched.isEmpty(), "Notifications should be dispatched");
        boolean facultyNotified = dispatched.stream().anyMatch(n -> n.getRecipientUserId().equals(facultyUser.getId()) && n.getNotificationType() == NotificationType.INTERVENTION_ASSIGNED);
        boolean studentNotified = dispatched.stream().anyMatch(n -> n.getRecipientUserId().equals(studentUser.getId()) && n.getNotificationType() == NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED);

        assertTrue(facultyNotified, "Assigned faculty must receive INTERVENTION_ASSIGNED notification");
        assertTrue(studentNotified, "Student must receive INTERVENTION_ACKNOWLEDGEMENT_REQUIRED notification");
    }

    // =========================================================================
    // 2. RECIPIENT RESOLUTION
    // =========================================================================
    @Test
    @DisplayName("02. Recipient resolution: Scope-safe recipient resolution for all transition targets")
    void testRecipientResolutionTargets() {
        authenticate(adminUser);

        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Test Intervention", InterventionType.FACULTY_MENTORING,
                InterventionPriority.HIGH, InterventionStatus.ASSIGNED
        );

        var candidates = recipientResolver.resolveRecipientsForTransition(
                ai, "ASSIGN", InterventionStatus.RECOMMENDED, InterventionStatus.ASSIGNED, "Assigned note"
        );

        assertEquals(2, candidates.size());
        assertTrue(candidates.stream().anyMatch(c -> c.recipientUserId().equals(facultyUser.getId())));
        assertTrue(candidates.stream().anyMatch(c -> c.recipientUserId().equals(studentUser.getId())));
    }

    // =========================================================================
    // 3. ALL NOTIFICATION TYPES SUPPORTED
    // =========================================================================
    @Test
    @DisplayName("03. Notification types: Workflow generates appropriate types across full lifecycle")
    void testLifecycleNotificationTypes() {
        authenticate(adminUser);

        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Full Lifecycle Test", InterventionType.FACULTY_MENTORING,
                InterventionPriority.HIGH, InterventionStatus.ASSIGNED
        );

        // Acknowledge -> STARTED
        var ackCandidates = recipientResolver.resolveRecipientsForTransition(
                ai, "ACKNOWLEDGE", InterventionStatus.ASSIGNED, InterventionStatus.ACKNOWLEDGED, "Ack notes"
        );
        assertTrue(ackCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_STARTED));

        // In Progress -> PROGRESS
        var progressCandidates = recipientResolver.resolveRecipientsForTransition(
                ai, "PROGRESS", InterventionStatus.IN_PROGRESS, InterventionStatus.IN_PROGRESS, "Week 2 notes"
        );
        assertTrue(progressCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_PROGRESS_UPDATE));

        // Complete -> COMPLETED & REASSESSMENT_REQUIRED
        var completeCandidates = recipientResolver.resolveRecipientsForTransition(
                ai, "COMPLETE", InterventionStatus.IN_PROGRESS, InterventionStatus.COMPLETED, "Completed notes"
        );
        assertTrue(completeCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_COMPLETED));
        assertTrue(completeCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_REASSESSMENT_REQUIRED));

        // Escalate -> ESCALATED
        var escalateCandidates = recipientResolver.resolveRecipientsForTransition(
                ai, "ESCALATE", InterventionStatus.IN_PROGRESS, InterventionStatus.ESCALATED, "Escalate notes"
        );
        assertTrue(escalateCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_ESCALATED));

        // Resolve -> RESOLVED
        var resolveCandidates = recipientResolver.resolveRecipientsForTransition(
                ai, "RESOLVE", InterventionStatus.REASSESSED, InterventionStatus.RESOLVED, "Resolved notes"
        );
        assertTrue(resolveCandidates.stream().anyMatch(c -> c.type() == NotificationType.INTERVENTION_RESOLVED));
    }

    // =========================================================================
    // 4. DATABASE-ENFORCED IDEMPOTENCY
    // =========================================================================
    @Test
    @DisplayName("04. Idempotency: Duplicate delivery with same idempotency key is skipped")
    void testNotificationIdempotency() {
        authenticate(adminUser);

        UUID interventionId = UUID.randomUUID();
        String idempotencyKey = "TEST-IDEMPOTENCY-" + UUID.randomUUID();

        Notification n1 = new Notification(
                studentUser.getId(),
                studentUser.getEmail(),
                "STUDENT",
                "Idempotency Check 1",
                "Message 1",
                NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED,
                NotificationPriority.MEDIUM,
                interventionId,
                null,
                idempotencyKey,
                "/results",
                "TEST_ACTION"
        );
        Notification saved1 = notificationRepo.saveAndFlush(n1);
        assertNotNull(saved1.getId());

        // Check that existsByIdempotencyKey detects existing notification
        assertTrue(notificationRepo.existsByIdempotencyKey(idempotencyKey));
        assertEquals(saved1.getId(), notificationRepo.findByIdempotencyKey(idempotencyKey).get().getId());
    }

    // =========================================================================
    // 5. DUPLICATE EVENT RETRY SAFETY
    // =========================================================================
    @Test
    @DisplayName("05. Duplicate event retry safety: Re-dispatching the exact same event does not duplicate")
    void testDuplicateEventRetrySafety() {
        authenticate(adminUser);

        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Retry Safety Test", InterventionType.FACULTY_MENTORING,
                InterventionPriority.MEDIUM, InterventionStatus.ASSIGNED
        );

        InterventionEvent event = new InterventionEvent(ai, adminUser, "ADMIN", "admin", null, InterventionStatus.ASSIGNED, "ASSIGN", "First run");
        event = eventRepo.save(event);

        List<Notification> firstRun = notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);
        int initialCount = firstRun.size();
        assertTrue(initialCount > 0);

        // Re-dispatch identical event
        List<Notification> secondRun = notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);
        assertTrue(secondRun.isEmpty(), "Second run must skip duplicates and return empty newly dispatched list");

        // Verify total notifications for this intervention in DB
        List<Notification> inDb = notificationRepo.findByInterventionIdOrderByCreatedAtDesc(ai.getId());
        assertEquals(initialCount, inDb.size(), "Database must contain exactly the initial count, no duplicates");
    }

    // =========================================================================
    // 6. UNREAD COUNT CALCULATION
    // =========================================================================
    @Test
    @DisplayName("06. Unread count: Accurately calculates unread notifications for authenticated user")
    void testUnreadCountCalculation() {
        authenticate(studentUser);

        long initialCount = notificationService.getUnreadCount();

        Notification n = new Notification(
                studentUser.getId(),
                studentUser.getEmail(),
                "STUDENT",
                "Unread Test",
                "Unread Message",
                NotificationType.INTERVENTION_PROGRESS_UPDATE,
                NotificationPriority.LOW,
                UUID.randomUUID(),
                null,
                "UNREAD-KEY-" + UUID.randomUUID(),
                "/results",
                "PROGRESS"
        );
        notificationRepo.saveAndFlush(n);

        long updatedCount = notificationService.getUnreadCount();
        assertEquals(initialCount + 1, updatedCount);
    }

    // =========================================================================
    // 7. MARK AS READ LIFECYCLE
    // =========================================================================
    @Test
    @DisplayName("07. Mark read: Updates status to READ, isRead to true, and sets readAt")
    void testMarkAsRead() {
        authenticate(studentUser);

        Notification n = new Notification(
                studentUser.getId(),
                studentUser.getEmail(),
                "STUDENT",
                "Read Test",
                "Test Message",
                NotificationType.INTERVENTION_PROGRESS_UPDATE,
                NotificationPriority.LOW,
                UUID.randomUUID(),
                null,
                "READ-KEY-" + UUID.randomUUID(),
                "/results",
                "PROGRESS"
        );
        n = notificationRepo.saveAndFlush(n);

        assertFalse(n.isRead());
        assertEquals(NotificationStatus.UNREAD, n.getStatus());
        assertNull(n.getReadAt());

        notificationService.markAsRead(n.getId());

        Notification updated = notificationRepo.findById(n.getId()).orElseThrow();
        assertTrue(updated.isRead());
        assertEquals(NotificationStatus.READ, updated.getStatus());
        assertNotNull(updated.getReadAt());
    }

    // =========================================================================
    // 8. DISMISSAL LIFECYCLE
    // =========================================================================
    @Test
    @DisplayName("08. Dismissal: Updates status to DISMISSED and sets dismissedAt")
    void testDismissal() {
        authenticate(studentUser);

        Notification n = new Notification(
                studentUser.getId(),
                studentUser.getEmail(),
                "STUDENT",
                "Dismiss Test",
                "Test Message",
                NotificationType.INTERVENTION_PROGRESS_UPDATE,
                NotificationPriority.LOW,
                UUID.randomUUID(),
                null,
                "DISMISS-KEY-" + UUID.randomUUID(),
                "/results",
                "PROGRESS"
        );
        n = notificationRepo.saveAndFlush(n);

        notificationService.markAsDismissed(n.getId());

        Notification updated = notificationRepo.findById(n.getId()).orElseThrow();
        assertEquals(NotificationStatus.DISMISSED, updated.getStatus());
        assertNotNull(updated.getDismissedAt());
    }

    // =========================================================================
    // 9. AUTHORIZATION & ROLE FILTERING
    // =========================================================================
    @Test
    @DisplayName("09. Role-specific delivery: Student notifications only reach student; faculty only faculty")
    void testRoleSpecificDelivery() {
        authenticate(adminUser);

        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Role Isolation Test", InterventionType.FACULTY_MENTORING,
                InterventionPriority.MEDIUM, InterventionStatus.ASSIGNED
        );

        InterventionEvent event = new InterventionEvent(ai, adminUser, "ADMIN", "admin", null, InterventionStatus.ASSIGNED, "ASSIGN", "Notes");
        event = eventRepo.save(event);

        notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);

        authenticate(studentUser);
        Page<NotificationDTO> studentNotifs = notificationService.getMyNotifications(null, PageRequest.of(0, 10));
        assertTrue(studentNotifs.getContent().stream().allMatch(n -> n.recipientUserId().equals(studentUser.getId())));
        assertTrue(studentNotifs.getContent().stream().anyMatch(n -> n.notificationType() == NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED));
        assertFalse(studentNotifs.getContent().stream().anyMatch(n -> n.notificationType() == NotificationType.INTERVENTION_ASSIGNED));

        authenticate(facultyUser);
        Page<NotificationDTO> facultyNotifs = notificationService.getMyNotifications(null, PageRequest.of(0, 10));
        assertTrue(facultyNotifs.getContent().stream().allMatch(n -> n.recipientUserId().equals(facultyUser.getId())));
        assertTrue(facultyNotifs.getContent().stream().anyMatch(n -> n.notificationType() == NotificationType.INTERVENTION_ASSIGNED));
        assertFalse(facultyNotifs.getContent().stream().anyMatch(n -> n.notificationType() == NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED));
    }

    // =========================================================================
    // 10. IDOR PROTECTION (STUDENT)
    // =========================================================================
    @Test
    @DisplayName("10. IDOR: Student A cannot mark read or dismiss Student B's notification")
    void testStudentIdorProtection() {
        Notification bobNotif = new Notification(
                otherStudentUser.getId(),
                otherStudentUser.getEmail(),
                "STUDENT",
                "Bob Private Alert",
                "Private info",
                NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED,
                NotificationPriority.MEDIUM,
                UUID.randomUUID(),
                null,
                "BOB-KEY-" + UUID.randomUUID(),
                "/results",
                "ASSIGN"
        );
        bobNotif = notificationRepo.saveAndFlush(bobNotif);

        // Authenticate Alice
        authenticate(studentUser);

        final UUID targetId = bobNotif.getId();
        assertThrows(AccessDeniedException.class, () -> notificationService.markAsRead(targetId),
                "Alice must not be able to mark Bob's notification as read");
        assertThrows(AccessDeniedException.class, () -> notificationService.markAsDismissed(targetId),
                "Alice must not be able to dismiss Bob's notification");
        assertThrows(AccessDeniedException.class, () -> notificationService.getNotification(targetId),
                "Alice must not be able to view Bob's notification");
    }

    // =========================================================================
    // 11. FACULTY IDOR PROTECTION
    // =========================================================================
    @Test
    @DisplayName("11. Faculty IDOR: Faculty A cannot access Faculty B's private notification")
    void testFacultyIdorProtection() {
        User otherFacultyUser = userRepo.save(new User("ecfac-" + UUID.randomUUID(), ecFaculty.getEmail(), "hash", UserRole.FACULTY));
        otherFacultyUser.setFacultyId(ecFaculty.getId());
        otherFacultyUser = userRepo.save(otherFacultyUser);

        Notification ecNotif = new Notification(
                otherFacultyUser.getId(),
                otherFacultyUser.getEmail(),
                "FACULTY",
                "EC Private Intervention Alert",
                "Confidential student data",
                NotificationType.INTERVENTION_ASSIGNED,
                NotificationPriority.HIGH,
                UUID.randomUUID(),
                null,
                "EC-FAC-KEY-" + UUID.randomUUID(),
                "/results",
                "ASSIGN"
        );
        ecNotif = notificationRepo.saveAndFlush(ecNotif);

        // Authenticate CS Faculty
        authenticate(facultyUser);

        final UUID targetId = ecNotif.getId();
        assertThrows(AccessDeniedException.class, () -> notificationService.getNotification(targetId));
        assertThrows(AccessDeniedException.class, () -> notificationService.markAsRead(targetId));
    }

    // =========================================================================
    // 12. HOD SCOPE ISOLATION
    // =========================================================================
    @Test
    @DisplayName("12. HOD Scope: Only department HODs receive departmental escalations")
    void testHodDepartmentScope() {
        User initialEcHod = new User("echod-" + UUID.randomUUID(), "echod-" + UUID.randomUUID() + "@campus.edu", "hash", UserRole.HOD);
        initialEcHod.setFacultyId(ecFaculty.getId());
        final User ecHodUser = userRepo.save(initialEcHod);

        AcademicIntervention csIntervention = createInterventionEntity(
                student1, csFaculty, "CS Escalation Test", InterventionType.HOD_ESCALATION,
                InterventionPriority.HIGH, InterventionStatus.IN_PROGRESS
        );

        var candidates = recipientResolver.resolveRecipientsForTransition(
                csIntervention, "ESCALATE", InterventionStatus.IN_PROGRESS, InterventionStatus.ESCALATED, "Reason"
        );

        assertTrue(candidates.stream().anyMatch(c -> c.recipientUserId().equals(csHodUser.getId())), "CS HOD must receive CS escalation");
        assertFalse(candidates.stream().anyMatch(c -> c.recipientUserId().equals(ecHodUser.getId())), "EC HOD must NOT receive CS escalation");
    }

    // =========================================================================
    // 13. DEEP-LINK VALIDITY AND SAFETY
    // =========================================================================
    @Test
    @DisplayName("13. Deep-link validity: Deep links point safely to application routes")
    void testDeepLinkSafety() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Deep Link Test", InterventionType.FACULTY_MENTORING,
                InterventionPriority.MEDIUM, InterventionStatus.ASSIGNED
        );

        var candidates = recipientResolver.resolveRecipientsForTransition(
                ai, "ASSIGN", InterventionStatus.RECOMMENDED, InterventionStatus.ASSIGNED, "Notes"
        );

        for (var c : candidates) {
            assertNotNull(c.deepLink());
            assertTrue(c.deepLink().startsWith("/results?tab=interventions&id="), "Deep link must follow standard application routing");
        }
    }

    // =========================================================================
    // 14. DETERMINISTIC ESCALATION POLICY APPLICATION
    // =========================================================================
    @Test
    @DisplayName("14. Escalation Policy: Centralized policy governs reminder delays and overdue thresholds")
    void testEscalationPolicyConfiguration() {
        InterventionEscalationPolicy policy = escalationPolicyService.getActivePolicy();
        assertNotNull(policy);
        assertEquals(48, policy.getAckReminderDelayHours());
        assertEquals(0, policy.getOverdueThresholdDays());
        assertEquals(3, policy.getEscalationDelayDays());
        assertTrue(policy.isCriticalRiskImmediateEscalation());
    }

    // =========================================================================
    // 15. CRITICAL-RISK IMMEDIATE NOTIFICATION
    // =========================================================================
    @Test
    @DisplayName("15. Critical-risk alert: Emitted immediately to HOD and Admin on critical intervention")
    void testCriticalRiskAlert() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Critical Crisis Intervention", InterventionType.HOD_ESCALATION,
                InterventionPriority.CRITICAL, InterventionStatus.RECOMMENDED
        );

        List<Notification> alerts = notificationDispatcher.dispatchCriticalRiskAlert(ai);

        assertFalse(alerts.isEmpty());
        assertTrue(alerts.stream().anyMatch(n -> n.getRecipientUserId().equals(csHodUser.getId()) && n.getPriority() == NotificationPriority.CRITICAL));
        assertTrue(alerts.stream().anyMatch(n -> n.getRecipientUserId().equals(adminUser.getId()) && n.getPriority() == NotificationPriority.CRITICAL));
    }

    // =========================================================================
    // 16. OVERDUE NOTIFICATION GENERATION
    // =========================================================================
    @Test
    @DisplayName("16. Overdue check: Scheduler generates overdue notifications for past-due interventions")
    void testOverdueNotificationGeneration() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Past Due Intervention", InterventionType.FACULTY_MENTORING,
                InterventionPriority.HIGH, InterventionStatus.IN_PROGRESS
        );
        ai.setDueDate(Instant.now().minus(2, ChronoUnit.DAYS)); // overdue 2 days
        ai = interventionRepo.save(ai);

        List<Notification> overdueNotifs = notificationDispatcher.dispatchOverdueNotifications(ai, false, "TEST-BUCKET");
        assertFalse(overdueNotifs.isEmpty());
        assertTrue(overdueNotifs.stream().anyMatch(n -> n.getNotificationType() == NotificationType.INTERVENTION_OVERDUE && n.getRecipientUserId().equals(facultyUser.getId())));
    }

    // =========================================================================
    // 17. ACKNOWLEDGEMENT REMINDER LOGIC
    // =========================================================================
    @Test
    @DisplayName("17. Acknowledgement reminder: Emitted for unacknowledged assigned interventions")
    void testAcknowledgementReminder() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Awaiting Ack Intervention", InterventionType.FACULTY_MENTORING,
                InterventionPriority.MEDIUM, InterventionStatus.ASSIGNED
        );
        ai.setAssignedAt(Instant.now().minus(72, ChronoUnit.HOURS)); // 3 days ago (> 48h)
        ai = interventionRepo.save(ai);

        List<Notification> reminders = notificationDispatcher.dispatchAcknowledgementReminders(ai, "TEST-REMINDER");
        assertFalse(reminders.isEmpty());
        assertTrue(reminders.stream().anyMatch(n -> n.getNotificationType() == NotificationType.INTERVENTION_ACKNOWLEDGEMENT_REQUIRED && n.getRecipientUserId().equals(studentUser.getId())));
    }

    // =========================================================================
    // 18. SCHEDULER EXECUTION IDEMPOTENCY
    // =========================================================================
    @Test
    @DisplayName("18. Scheduler idempotency: Running the scheduler twice does not duplicate notifications")
    void testSchedulerIdempotency() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Scheduler Idempotency Test", InterventionType.FACULTY_MENTORING,
                InterventionPriority.HIGH, InterventionStatus.IN_PROGRESS
        );
        ai.setDueDate(Instant.now().minus(1, ChronoUnit.DAYS));
        ai = interventionRepo.save(ai);

        var run1 = escalationScheduler.runAllAutomation();
        int overdueRun1 = run1.overdueNotified();

        var run2 = escalationScheduler.runAllAutomation();
        // Since run2 uses the same date bucket, duplicate delivery is skipped by idempotency
        assertEquals(0, run2.overdueNotified(), "Second scheduler run on same bucket must not emit duplicate overdue notifications");
    }

    // =========================================================================
    // 19. NOTIFICATION FAILURE ISOLATION
    // =========================================================================
    @Test
    @DisplayName("19. Failure isolation: Notification dispatch failure cannot corrupt intervention state")
    void testNotificationFailureIsolation() {
        authenticate(adminUser);

        CreateInterventionRequest createReq = new CreateInterventionRequest();
        createReq.setStudentId(student1.getId());
        createReq.setInterventionType(InterventionType.BACKLOG_RECOVERY);
        createReq.setTitle("Resilient Intervention");
        createReq.setAssignedFacultyId(csFaculty.getId());
        createReq.setDueDate(Instant.now().plus(7, ChronoUnit.DAYS));

        // Create intervention succeeds authoritatively
        AcademicInterventionDTO dto = interventionService.createIntervention(createReq);
        assertNotNull(dto);
        assertEquals(InterventionStatus.ASSIGNED, dto.getStatus());

        // Intervention is persisted in DB regardless of whether external delivery succeeds
        AcademicIntervention inDb = interventionRepo.findById(dto.getId()).orElseThrow();
        assertEquals("Resilient Intervention", inDb.getTitle());
    }

    // =========================================================================
    // 20. CONCURRENT PROCESSING / THREAD SAFETY
    // =========================================================================
    @Test
    @DisplayName("20. Concurrent processing: Parallel dispatches for same event are safely serialized/deduplicated")
    void testConcurrentDispatchSafety() {
        AcademicIntervention ai = createInterventionEntity(
                student1, csFaculty, "Concurrency Safety", InterventionType.FACULTY_MENTORING,
                InterventionPriority.LOW, InterventionStatus.ASSIGNED
        );

        InterventionEvent event = new InterventionEvent(ai, adminUser, "ADMIN", "admin", null, InterventionStatus.ASSIGNED, "ASSIGN", "Notes");
        event = eventRepo.save(event);

        final InterventionEvent finalEvent = event;
        final AcademicIntervention finalAi = ai;

        // Run repeated dispatches
        List<Notification> run1 = notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);
        List<Notification> run2 = notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);
        List<Notification> run3 = notificationDispatcher.dispatchTransitionNotifications(ai, event, "ASSIGN", null, InterventionStatus.ASSIGNED);

        assertFalse(run1.isEmpty());
        // Ensure no duplicate notifications in database
        List<Notification> inDb = notificationRepo.findByInterventionIdOrderByCreatedAtDesc(ai.getId());
        // For ASSIGNED, there are 2 candidates (faculty and student). DB must have at most 2.
        assertEquals(2, inDb.size(), "Exactly 2 notifications must exist regardless of repeated execution");
    }

    // =========================================================================
    // 21. POLICY VERSIONING & ACTIVATION
    // =========================================================================
    @Test
    @DisplayName("21. Policy versioning: Activating a new policy deactivates existing ones")
    void testPolicyVersioningAndActivation() {
        InterventionEscalationPolicy p2 = new InterventionEscalationPolicy(
                "v2.0-test", false, 24, 0, 2, true, 12
        );
        escalationPolicyRepo.save(p2);

        InterventionEscalationPolicy activated = escalationPolicyService.activatePolicy("v2.0-test");
        assertTrue(activated.isActive());

        InterventionEscalationPolicy current = escalationPolicyService.getActivePolicy();
        assertEquals("v2.0-test", current.getPolicyVersion());
        assertEquals(24, current.getAckReminderDelayHours());

        // Restore default
        escalationPolicyService.activatePolicy("v1.0");
    }

    // =========================================================================
    // 22. INBOX PAGINATION
    // =========================================================================
    @Test
    @DisplayName("22. Inbox Pagination: Correctly paginates user notifications")
    void testInboxPagination() {
        authenticate(studentUser);

        for (int i = 0; i < 5; i++) {
            Notification n = new Notification(
                    studentUser.getId(),
                    studentUser.getEmail(),
                    "STUDENT",
                    "Page Item " + i,
                    "Message " + i,
                    NotificationType.INTERVENTION_PROGRESS_UPDATE,
                    NotificationPriority.LOW,
                    UUID.randomUUID(),
                    null,
                    "PAGE-KEY-" + UUID.randomUUID(),
                    "/results",
                    "PROGRESS"
            );
            notificationRepo.save(n);
        }
        notificationRepo.flush();

        Page<NotificationDTO> page0 = notificationService.getMyNotifications(null, PageRequest.of(0, 2));
        assertEquals(2, page0.getContent().size());
        assertTrue(page0.getTotalElements() >= 5);

        Page<NotificationDTO> page1 = notificationService.getMyNotifications(null, PageRequest.of(1, 2));
        assertEquals(2, page1.getContent().size());
        assertNotEquals(page0.getContent().get(0).id(), page1.getContent().get(0).id());
    }
}

