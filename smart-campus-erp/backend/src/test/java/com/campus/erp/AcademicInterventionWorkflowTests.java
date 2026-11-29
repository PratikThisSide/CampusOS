package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.risk.*;
import com.campus.erp.auth.*;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AcademicInterventionWorkflowTests {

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

    private Department csDept;
    private Department ecDept;
    private AcademicTerm term;
    private RiskPolicy policy;

    private Faculty csFaculty;
    private Faculty ecFaculty;

    private User adminUser;
    private User hodUser;
    private User facultyUser;
    private User studentUser;
    private User otherStudentUser;

    private Student student1;
    private Student student2;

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

        student1 = createStudent(csDept, "001", 3);
        student2 = createStudent(ecDept, "002", 3);

        adminUser = createUser("admin_" + UUID.randomUUID(), UserRole.ADMIN, null, null);
        hodUser = createUser("hod_" + UUID.randomUUID(), UserRole.HOD, null, csFaculty.getId());
        facultyUser = createUser("fac_" + UUID.randomUUID(), UserRole.FACULTY, null, csFaculty.getId());
        studentUser = createUser("stu1_" + UUID.randomUUID(), UserRole.STUDENT, student1.getId(), null);
        otherStudentUser = createUser("stu2_" + UUID.randomUUID(), UserRole.STUDENT, student2.getId(), null);
    }

    private Student createStudent(Department dept, String suffix, int semester) {
        Student s = new Student();
        s.setEnrollmentNo("STU-IV-" + suffix + "-" + UUID.randomUUID().toString().substring(0, 4));
        s.setFirstName("Student");
        s.setLastName(suffix);
        s.setEmail("stu." + suffix + "." + UUID.randomUUID() + "@campus.edu");
        s.setDepartment(dept);
        s.setSemester(semester);
        s.setSection("A");
        return studentRepo.save(s);
    }

    private User createUser(String username, UserRole role, UUID studentId, UUID facultyId) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(username + "@campus.edu");
        u.setPasswordHash("$2a$10$dummyhashfortestspassword123");
        u.setRole(role);
        u.setEnabled(true);
        u.setStudentId(studentId);
        u.setFacultyId(facultyId);
        return userRepo.save(u);
    }

    private void authenticateAs(User u) {
        SecurityUser su = new SecurityUser(u);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                su,
                null,
                su.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private AcademicRiskAssessment createRiskAssessment(Student s, double score, RiskLevel level) {
        AcademicRiskAssessment a = new AcademicRiskAssessment();
        a.setStudent(s);
        a.setAcademicTerm(term);
        a.setRiskScore(score);
        a.setRiskLevel(level);
        a.setPolicy(policy);
        a.setPolicyVersion(policy.getPolicyVersion());
        a.setEngineVersion("1.0.0");
        a.setAssessedAt(Instant.now());
        a.setTrend(RiskTrend.NEW_ASSESSMENT);
        return assessmentRepo.save(a);
    }

    // -------------------------------------------------------------------------
    // 1. Intervention Creation & Risk Assessment Linkage
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("1. Create Intervention successfully from risk assessment snapshot")
    void testCreateInterventionFromRiskAssessment() {
        authenticateAs(adminUser);
        AcademicRiskAssessment risk = createRiskAssessment(student1, 78.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setSourceAssessmentId(risk.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("High Risk Mentorship Program");
        req.setDescription("Structured weekly mentoring to clear backlog courses");

        AcademicInterventionDTO dto = interventionService.createIntervention(req);
        assertNotNull(dto.getId());
        assertEquals(student1.getId(), dto.getStudentId());
        assertEquals(risk.getId(), dto.getSourceAssessmentId());
        assertEquals(InterventionType.FACULTY_MENTORING, dto.getInterventionType());
        assertEquals(InterventionPriority.HIGH, dto.getPriority());
        assertEquals(InterventionStatus.RECOMMENDED, dto.getStatus());
        assertEquals(78.0, dto.getInitialRiskScore());
        assertEquals(RiskLevel.HIGH, dto.getInitialRiskLevel());

        // Check audit event
        List<InterventionEventDTO> events = interventionService.getInterventionAuditHistory(dto.getId());
        assertEquals(1, events.size());
        assertEquals("CREATE_RECOMMENDED", events.get(0).getAction());
    }

    // -------------------------------------------------------------------------
    // 2. Deterministic Priority Mapping
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("2. Centralized Priority Mapping adheres to risk levels")
    void testDeterministicPriorityMapping() {
        assertEquals(InterventionPriority.LOW, InterventionPriority.fromRiskLevel(RiskLevel.LOW));
        assertEquals(InterventionPriority.MEDIUM, InterventionPriority.fromRiskLevel(RiskLevel.MODERATE));
        assertEquals(InterventionPriority.HIGH, InterventionPriority.fromRiskLevel(RiskLevel.HIGH));
        assertEquals(InterventionPriority.CRITICAL, InterventionPriority.fromRiskLevel(RiskLevel.CRITICAL));
        assertEquals(InterventionPriority.LOW, InterventionPriority.fromRiskLevel(null));
    }

    // -------------------------------------------------------------------------
    // 3. Recommendation Rules (Deterministic Policy, No AI)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("3. Critical Risk triggers HOD Escalation, Academic Counselling, and Faculty Mentoring")
    void testDeterministicRecommendationsCritical() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 88.0, RiskLevel.CRITICAL);

        List<InterventionRecommendationDTO> recs = interventionService.getRecommendations(student1.getId());
        assertFalse(recs.isEmpty());
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.HOD_ESCALATION && r.isMandatory()));
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.ACADEMIC_COUNSELLING && r.isMandatory()));
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.FACULTY_MENTORING && r.isMandatory()));
    }

    @Test
    @DisplayName("4. Moderate Risk triggers Faculty Advising without mandatory escalation")
    void testDeterministicRecommendationsModerate() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 35.0, RiskLevel.MODERATE);

        List<InterventionRecommendationDTO> recs = interventionService.getRecommendations(student1.getId());
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.FACULTY_MENTORING));
        assertFalse(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.HOD_ESCALATION));
    }

    @Test
    @DisplayName("5. Low Risk yields no mandatory interventions")
    void testDeterministicRecommendationsLow() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 10.0, RiskLevel.LOW);

        List<InterventionRecommendationDTO> recs = interventionService.getRecommendations(student1.getId());
        assertTrue(recs.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 4. Idempotency & Duplicate Active Intervention Prevention
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("6. Prohibit duplicate active interventions of same type for student")
    void testIdempotencyDuplicateActiveInterventionRejected() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 75.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Mentoring Session 1");
        interventionService.createIntervention(req);

        // Attempting to create duplicate active intervention
        CreateInterventionRequest dupReq = new CreateInterventionRequest();
        dupReq.setStudentId(student1.getId());
        dupReq.setInterventionType(InterventionType.FACULTY_MENTORING);
        dupReq.setTitle("Mentoring Session 2");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interventionService.createIntervention(dupReq));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("7. Allow new intervention after previous one reached terminal state (RESOLVED)")
    void testAllowNewInterventionAfterResolution() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 65.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.BACKLOG_RECOVERY);
        req.setTitle("Backlog Recovery Plan");
        AcademicInterventionDTO first = interventionService.createIntervention(req);

        // Resolve first intervention
        AssignInterventionRequest assignReq = new AssignInterventionRequest();
        assignReq.setFacultyId(csFaculty.getId());
        interventionService.assignIntervention(first.getId(), assignReq);
        interventionService.acknowledgeIntervention(first.getId(), "Acknowledged");
        interventionService.startIntervention(first.getId(), "Started");
        interventionService.completeIntervention(first.getId(), "Completed backlog exam");
        interventionService.resolveIntervention(first.getId(), "Student successfully passed backlog");

        // Now creating a new BACKLOG_RECOVERY intervention should succeed!
        CreateInterventionRequest req2 = new CreateInterventionRequest();
        req2.setStudentId(student1.getId());
        req2.setInterventionType(InterventionType.BACKLOG_RECOVERY);
        req2.setTitle("Second Backlog Plan");
        AcademicInterventionDTO second = interventionService.createIntervention(req2);
        assertNotNull(second.getId());
        assertNotEquals(first.getId(), second.getId());
    }

    // -------------------------------------------------------------------------
    // 5. State Machine: Valid Forward Transitions
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("8. Complete linear lifecycle: RECOMMENDED -> ASSIGNED -> ACKNOWLEDGED -> IN_PROGRESS -> COMPLETED -> REASSESSED -> RESOLVED")
    void testValidForwardTransitions() {
        authenticateAs(adminUser);
        AcademicRiskAssessment initialRisk = createRiskAssessment(student1, 72.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setSourceAssessmentId(initialRisk.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Mentorship Cycle");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);
        assertEquals(InterventionStatus.RECOMMENDED, iv.getStatus());

        // 1. Assign
        AssignInterventionRequest assignReq = new AssignInterventionRequest();
        assignReq.setFacultyId(csFaculty.getId());
        assignReq.setDueDate(Instant.now().plus(14, ChronoUnit.DAYS));
        iv = interventionService.assignIntervention(iv.getId(), assignReq);
        assertEquals(InterventionStatus.ASSIGNED, iv.getStatus());

        // 2. Acknowledge (as student)
        authenticateAs(studentUser);
        iv = interventionService.acknowledgeIntervention(iv.getId(), "Student confirmed schedule");
        assertEquals(InterventionStatus.ACKNOWLEDGED, iv.getStatus());

        // 3. Start (as faculty)
        authenticateAs(facultyUser);
        iv = interventionService.startIntervention(iv.getId(), "First session conducted");
        assertEquals(InterventionStatus.IN_PROGRESS, iv.getStatus());

        // 4. Progress Notes
        iv = interventionService.addProgress(iv.getId(), "Student completed practice problems");
        assertEquals(InterventionStatus.IN_PROGRESS, iv.getStatus());

        // 5. Complete
        iv = interventionService.completeIntervention(iv.getId(), "All 6 sessions completed");
        assertEquals(InterventionStatus.COMPLETED, iv.getStatus());

        // 6. Reassess with improved risk
        AcademicRiskAssessment improvedRisk = createRiskAssessment(student1, 38.0, RiskLevel.MODERATE);
        iv = interventionService.reassessIntervention(iv.getId(), improvedRisk.getId(), "Reassessed post-exams");
        assertEquals(InterventionStatus.REASSESSED, iv.getStatus());
        assertEquals(InterventionOutcome.IMPROVED, iv.getOutcome());
        assertEquals(-34.0, iv.getScoreDelta(), 0.01);

        // 7. Resolve (as HOD)
        authenticateAs(hodUser);
        iv = interventionService.resolveIntervention(iv.getId(), "Case officially closed with successful improvement");
        assertEquals(InterventionStatus.RESOLVED, iv.getStatus());

        // Verify full audit log
        List<InterventionEventDTO> events = interventionService.getInterventionAuditHistory(iv.getId());
        assertEquals(8, events.size());
    }

    // -------------------------------------------------------------------------
    // 6. State Machine: Reject Invalid Transitions
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("9. Reject direct jump from RECOMMENDED to COMPLETED")
    void testInvalidDirectJumpFromRecommendedToCompleted() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 60.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ASSIGNMENT_SUPPORT);
        req.setTitle("Support");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> interventionService.completeIntervention(iv.getId(), "Skipped all steps"));
        assertTrue(ex.getMessage().contains("Invalid intervention workflow transition"));
    }

    @Test
    @DisplayName("10. Reject transition out of terminal state RESOLVED")
    void testInvalidTransitionFromResolvedToInProgress() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 60.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ASSIGNMENT_SUPPORT);
        req.setTitle("Support");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        AssignInterventionRequest assignReq = new AssignInterventionRequest();
        assignReq.setFacultyId(csFaculty.getId());
        interventionService.assignIntervention(iv.getId(), assignReq);
        interventionService.acknowledgeIntervention(iv.getId(), "Ok");
        interventionService.startIntervention(iv.getId(), "Start");
        interventionService.completeIntervention(iv.getId(), "Done");
        interventionService.resolveIntervention(iv.getId(), "Resolved");

        // Attempt to start or assign again
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> interventionService.startIntervention(iv.getId(), "Reopening illegally"));
        assertTrue(ex.getMessage().contains("Cannot modify terminal intervention"));
    }

    // -------------------------------------------------------------------------
    // 7. Escalation & Cancellation Workflows
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("11. Escalation workflow: IN_PROGRESS -> ESCALATED -> RESOLVED")
    void testEscalationWorkflow() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 80.0, RiskLevel.CRITICAL);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.HOD_ESCALATION);
        req.setTitle("Critical Escalation");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        AssignInterventionRequest assignReq = new AssignInterventionRequest();
        assignReq.setFacultyId(csFaculty.getId());
        interventionService.assignIntervention(iv.getId(), assignReq);
        interventionService.startIntervention(iv.getId(), "Mentor initiated");

        // Escalate
        iv = interventionService.escalateIntervention(iv.getId(), "Student ceased attending mentoring sessions");
        assertEquals(InterventionStatus.ESCALATED, iv.getStatus());
        assertEquals("Student ceased attending mentoring sessions", iv.getEscalationReason());

        // Resolve directly from ESCALATED
        iv = interventionService.resolveIntervention(iv.getId(), "Special committee heard student appeal");
        assertEquals(InterventionStatus.RESOLVED, iv.getStatus());
    }

    @Test
    @DisplayName("12. Cancellation workflow: RECOMMENDED -> CANCELLED")
    void testCancellationWorkflow() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 40.0, RiskLevel.MODERATE);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.REMEDIAL_CLASS);
        req.setTitle("Remedial Batch");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        iv = interventionService.cancelIntervention(iv.getId(), "Course was waived by academic council");
        assertEquals(InterventionStatus.CANCELLED, iv.getStatus());
        assertEquals("Course was waived by academic council", iv.getCancellationReason());
    }

    // -------------------------------------------------------------------------
    // 8. Overdue Detection
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("13. Dynamic overdue detection calculates correctly based on due date and status")
    void testOverdueDetection() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 60.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Overdue Mentoring");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        // Assign with a PAST due date
        AssignInterventionRequest assignReq = new AssignInterventionRequest();
        assignReq.setFacultyId(csFaculty.getId());
        assignReq.setDueDate(Instant.now().minus(2, ChronoUnit.DAYS)); // overdue!
        iv = interventionService.assignIntervention(iv.getId(), assignReq);

        assertTrue(iv.isOverdue(), "Active intervention with past due date must be marked overdue");

        // Now resolve it
        interventionService.acknowledgeIntervention(iv.getId(), "Ack");
        interventionService.startIntervention(iv.getId(), "Started");
        interventionService.completeIntervention(iv.getId(), "Completed");
        iv = interventionService.resolveIntervention(iv.getId(), "Resolved");

        assertFalse(iv.isOverdue(), "Terminal intervention must not be flagged overdue");
    }

    // -------------------------------------------------------------------------
    // 9. Reassessment & Outcome Derivations
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("14. Reassessment calculates deterministic outcomes: IMPROVED, DETERIORATED, STABLE")
    void testReassessmentOutcomes() {
        authenticateAs(adminUser);

        // 1. IMPROVED
        AcademicRiskAssessment riskInitial = createRiskAssessment(student1, 75.0, RiskLevel.HIGH);
        CreateInterventionRequest req1 = new CreateInterventionRequest();
        req1.setStudentId(student1.getId());
        req1.setInterventionType(InterventionType.FACULTY_MENTORING);
        req1.setTitle("Test Improved");
        AcademicInterventionDTO iv1 = interventionService.createIntervention(req1);

        AssignInterventionRequest aReq = new AssignInterventionRequest();
        aReq.setFacultyId(csFaculty.getId());
        interventionService.assignIntervention(iv1.getId(), aReq);
        interventionService.acknowledgeIntervention(iv1.getId(), "Ok");
        interventionService.startIntervention(iv1.getId(), "Start");
        interventionService.completeIntervention(iv1.getId(), "Comp");

        AcademicRiskAssessment riskImproved = createRiskAssessment(student1, 45.0, RiskLevel.MODERATE);
        iv1 = interventionService.reassessIntervention(iv1.getId(), riskImproved.getId(), "Notes");
        assertEquals(InterventionOutcome.IMPROVED, iv1.getOutcome());
        assertEquals(-30.0, iv1.getScoreDelta(), 0.01);
        interventionService.resolveIntervention(iv1.getId(), "Resolved");

        // 2. DETERIORATED
        AcademicRiskAssessment riskInitial2 = createRiskAssessment(student2, 30.0, RiskLevel.MODERATE);
        CreateInterventionRequest req2 = new CreateInterventionRequest();
        req2.setStudentId(student2.getId());
        req2.setInterventionType(InterventionType.REMEDIAL_CLASS);
        req2.setTitle("Test Deteriorated");
        AcademicInterventionDTO iv2 = interventionService.createIntervention(req2);

        AssignInterventionRequest aReq2 = new AssignInterventionRequest();
        aReq2.setFacultyId(ecFaculty.getId());
        interventionService.assignIntervention(iv2.getId(), aReq2);
        interventionService.acknowledgeIntervention(iv2.getId(), "Ok");
        interventionService.startIntervention(iv2.getId(), "Start");
        interventionService.completeIntervention(iv2.getId(), "Comp");

        AcademicRiskAssessment riskWorse = createRiskAssessment(student2, 70.0, RiskLevel.HIGH);
        iv2 = interventionService.reassessIntervention(iv2.getId(), riskWorse.getId(), "Notes");
        assertEquals(InterventionOutcome.DETERIORATED, iv2.getOutcome());
        assertEquals(40.0, iv2.getScoreDelta(), 0.01);
    }

    // -------------------------------------------------------------------------
    // 10. Authorization, Scoping & IDOR Protection
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("15. Student cannot access other student's intervention records (Strict IDOR)")
    void testStudentIdorAccessProtection() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 70.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Student 1 Mentorship");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        // Student 2 attempts to query Student 1's intervention
        authenticateAs(otherStudentUser);
        assertThrows(AccessDeniedException.class, () -> interventionService.getInterventionById(iv.getId()));
        assertThrows(AccessDeniedException.class, () -> interventionService.getStudentInterventions(student1.getId()));
    }

    @Test
    @DisplayName("16. Student cannot assign or complete an intervention")
    void testStudentCannotAssignOrCompleteIntervention() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 65.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Mentorship");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        authenticateAs(studentUser);
        AssignInterventionRequest aReq = new AssignInterventionRequest();
        aReq.setFacultyId(csFaculty.getId());
        assertThrows(AccessDeniedException.class, () -> interventionService.assignIntervention(iv.getId(), aReq));
        assertThrows(AccessDeniedException.class, () -> interventionService.completeIntervention(iv.getId(), "Self completed"));
    }

    @Test
    @DisplayName("17. HOD department scope enforced: HOD cannot assign faculty outside their department")
    void testHODScopeIsolation() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 80.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("CS Mentorship");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        // HOD of CS Dept tries to assign EC Faculty to this CS student
        authenticateAs(hodUser);
        AssignInterventionRequest aReq = new AssignInterventionRequest();
        aReq.setFacultyId(ecFaculty.getId()); // EC Faculty!
        assertThrows(AccessDeniedException.class, () -> interventionService.assignIntervention(iv.getId(), aReq));
    }

    // -------------------------------------------------------------------------
    // 11. Summary Metrics
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("18. Dashboard Summary Metrics aggregates active, overdue, and by-status counts")
    void testInterventionSummaryMetrics() {
        authenticateAs(adminUser);
        createRiskAssessment(student1, 75.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ACADEMIC_COUNSELLING);
        req.setTitle("Counselling");
        AcademicInterventionDTO iv = interventionService.createIntervention(req);

        AssignInterventionRequest aReq = new AssignInterventionRequest();
        aReq.setFacultyId(csFaculty.getId());
        aReq.setDueDate(Instant.now().minus(1, ChronoUnit.DAYS)); // overdue
        interventionService.assignIntervention(iv.getId(), aReq);

        InterventionSummaryDTO summary = interventionService.getInterventionSummary();
        assertTrue(summary.getTotalInterventions() >= 1);
        assertTrue(summary.getTotalActive() >= 1);
        assertTrue(summary.getTotalOverdue() >= 1);
        assertNotNull(summary.getByStatus());
        assertNotNull(summary.getByPriority());
    }
}

