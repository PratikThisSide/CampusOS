package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.intervention.dto.*;
import com.campus.erp.academic.intervention.service.*;
import com.campus.erp.academic.risk.*;
import com.campus.erp.ai.tool.GetAcademicCaseSummaryTool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.auth.*;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AcademicCaseManagementTests {

    @Autowired private AcademicCaseManagementService caseManagementService;
    @Autowired private AcademicInterventionService interventionService;
    @Autowired private AcademicInterventionRecommendationService recommendationService;
    @Autowired private InterventionPriorityEngine priorityEngine;
    @Autowired private SmartFacultyAssignmentService facultyAssignmentService;
    @Autowired private AcademicInterventionAiRecommendationService aiRecommendationService;
    @Autowired private InterventionEffectivenessService effectivenessService;
    @Autowired private RecurringRiskDetectionService recurringRiskService;
    @Autowired private InterventionHealthAndSlaService healthAndSlaService;
    @Autowired private InterventionAnalyticsService analyticsService;
    @Autowired private GetAcademicCaseSummaryTool caseSummaryTool;

    @Autowired private AcademicInterventionRepository interventionRepo;
    @Autowired private InterventionEventRepository eventRepo;
    @Autowired private AcademicRiskAssessmentRepository assessmentRepo;
    @Autowired private RiskFactorEvidenceRepository evidenceRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private FacultyRepository facultyRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private ObjectMapper objectMapper;

    private Department csDept;
    private Department ecDept;
    private AcademicTerm term;
    private Faculty csFaculty1;
    private Faculty csFaculty2;
    private Faculty ecFaculty;

    private User adminUser;
    private User facultyUser;
    private User studentUser1;
    private User studentUser2;

    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        deptRepo.deleteAll();
        csDept = new Department();
        csDept.setName("Computer Science and Engineering");
        csDept.setCode("CSE-" + UUID.randomUUID().toString().substring(0, 5));
        csDept = deptRepo.save(csDept);

        ecDept = new Department();
        ecDept.setName("Electronics and Communication");
        ecDept.setCode("ECE-" + UUID.randomUUID().toString().substring(0, 5));
        ecDept = deptRepo.save(ecDept);

        term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(5);
        term.setStartDate(LocalDate.now().minusMonths(2));
        term.setEndDate(LocalDate.now().plusMonths(3));
        term.setActive(true);
        term = termRepo.save(term);

        csFaculty1 = new Faculty();
        csFaculty1.setEmployeeId("FAC-CS1-" + UUID.randomUUID().toString().substring(0, 5));
        csFaculty1.setFirstName("Alan");
        csFaculty1.setLastName("Turing");
        csFaculty1.setEmail("turing." + UUID.randomUUID() + "@campus.edu");
        csFaculty1.setDepartment(csDept);
        csFaculty1 = facultyRepo.save(csFaculty1);

        csFaculty2 = new Faculty();
        csFaculty2.setEmployeeId("FAC-CS2-" + UUID.randomUUID().toString().substring(0, 5));
        csFaculty2.setFirstName("Grace");
        csFaculty2.setLastName("Hopper");
        csFaculty2.setEmail("hopper." + UUID.randomUUID() + "@campus.edu");
        csFaculty2.setDepartment(csDept);
        csFaculty2 = facultyRepo.save(csFaculty2);

        ecFaculty = new Faculty();
        ecFaculty.setEmployeeId("FAC-EC1-" + UUID.randomUUID().toString().substring(0, 5));
        ecFaculty.setFirstName("Nikola");
        ecFaculty.setLastName("Tesla");
        ecFaculty.setEmail("tesla." + UUID.randomUUID() + "@campus.edu");
        ecFaculty.setDepartment(ecDept);
        ecFaculty = facultyRepo.save(ecFaculty);

        student1 = new Student();
        student1.setEnrollmentNo("ENR-CASE-1-" + UUID.randomUUID().toString().substring(0, 5));
        student1.setFirstName("Alice");
        student1.setLastName("Smith");
        student1.setEmail("alice." + UUID.randomUUID() + "@campus.edu");
        student1.setDepartment(csDept);
        student1.setSemester(5);
        student1.setSection("A");
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("ENR-CASE-2-" + UUID.randomUUID().toString().substring(0, 5));
        student2.setFirstName("Bob");
        student2.setLastName("Jones");
        student2.setEmail("bob." + UUID.randomUUID() + "@campus.edu");
        student2.setDepartment(ecDept);
        student2.setSemester(5);
        student2.setSection("B");
        student2 = studentRepo.save(student2);

        adminUser = new User();
        adminUser.setUsername("admin_" + UUID.randomUUID());
        adminUser.setEmail("admin." + UUID.randomUUID() + "@campus.edu");
        adminUser.setPasswordHash("pass");
        adminUser.setRole(UserRole.ADMIN);
        adminUser = userRepo.save(adminUser);

        facultyUser = new User();
        facultyUser.setUsername("faculty_" + UUID.randomUUID());
        facultyUser.setEmail("faculty." + UUID.randomUUID() + "@campus.edu");
        facultyUser.setPasswordHash("pass");
        facultyUser.setRole(UserRole.FACULTY);
        facultyUser.setFacultyId(csFaculty1.getId());
        facultyUser = userRepo.save(facultyUser);

        studentUser1 = new User();
        studentUser1.setUsername("student1_" + UUID.randomUUID());
        studentUser1.setEmail("student1." + UUID.randomUUID() + "@campus.edu");
        studentUser1.setPasswordHash("pass");
        studentUser1.setRole(UserRole.STUDENT);
        studentUser1.setStudentId(student1.getId());
        studentUser1 = userRepo.save(studentUser1);

        studentUser2 = new User();
        studentUser2.setUsername("student2_" + UUID.randomUUID());
        studentUser2.setEmail("student2." + UUID.randomUUID() + "@campus.edu");
        studentUser2.setPasswordHash("pass");
        studentUser2.setRole(UserRole.STUDENT);
        studentUser2.setStudentId(student2.getId());
        studentUser2 = userRepo.save(studentUser2);

        loginAs(adminUser);
    }

    private void loginAs(User user) {
        SecurityUser securityUser = new SecurityUser(user);
        var auth = new UsernamePasswordAuthenticationToken(
                securityUser,
                null,
                securityUser.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private AcademicRiskAssessment createRiskAssessment(Student student, double score, RiskLevel level) {
        AcademicRiskAssessment assessment = new AcademicRiskAssessment();
        assessment.setStudent(student);
        assessment.setAcademicTerm(term);
        assessment.setRiskScore(score);
        assessment.setRiskLevel(level);
        assessment.setAssessedAt(Instant.now());
        assessment.setPolicyVersion("v1.0");
        assessment.setEngineVersion("1.0.0");
        assessment.setTrend(RiskTrend.NEW_ASSESSMENT);
        assessment = assessmentRepo.save(assessment);

        int backlogs = (level == RiskLevel.CRITICAL ? 3 : (level == RiskLevel.HIGH ? 2 : 0));
        RiskFactorEvidence ev1 = new RiskFactorEvidence(
                RiskFactorType.ACTIVE_BACKLOGS, "Active Backlogs",
                String.valueOf(backlogs),
                backlogs * 5.0, 20.0,
                backlogs > 2 ? RiskFactorSeverity.HIGH : RiskFactorSeverity.LOW,
                "Backlog count", "{}"
        );
        ev1.setAssessment(assessment);
        evidenceRepo.save(ev1);

        RiskFactorEvidence ev2 = new RiskFactorEvidence(
                RiskFactorType.CGPA_PERFORMANCE, "CGPA Standing",
                "5.0", 12.0, 25.0,
                RiskFactorSeverity.MODERATE, "CGPA below average", "{}"
        );
        ev2.setAssessment(assessment);
        evidenceRepo.save(ev2);

        assessment.addEvidence(ev1);
        assessment.addEvidence(ev2);
        return assessment;
    }

    // =========================================================================
    // 1. RECOMMENDATION TESTS
    // =========================================================================

    @Test
    @DisplayName("Recommendation Engine: Maps CRITICAL risk with backlogs to mandatory escalations")
    void testRecommendationMappingCritical() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 82.5, RiskLevel.CRITICAL);
        List<InterventionRecommendationDTO> recs = recommendationService.recommendForAssessment(assessment);

        assertNotNull(recs);
        assertFalse(recs.isEmpty());
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.HOD_ESCALATION && r.isMandatory()));
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.ACADEMIC_COUNSELLING && r.isMandatory()));
        assertTrue(recs.stream().anyMatch(r -> r.getInterventionType() == InterventionType.BACKLOG_RECOVERY));
    }

    @Test
    @DisplayName("Recommendation Engine: Low risk students require zero mandatory interventions")
    void testRecommendationMappingLowRisk() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 15.0, RiskLevel.LOW);
        List<InterventionRecommendationDTO> recs = recommendationService.recommendForAssessment(assessment);
        assertTrue(recs.isEmpty());
    }

    // =========================================================================
    // 2. PRIORITY ENGINE TESTS
    // =========================================================================

    @Test
    @DisplayName("Priority Engine: Critical level with backlogs and overdue yields reproducible CRITICAL priority")
    void testPriorityCalculationReproducibility() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 80.0, RiskLevel.CRITICAL);

        var res1 = priorityEngine.calculatePriority(assessment, true, false, false, Instant.now());
        var res2 = priorityEngine.calculatePriority(assessment, true, false, false, Instant.now());

        assertEquals(InterventionPriority.CRITICAL, res1.priority());
        assertEquals(res1.priority(), res2.priority());
        assertEquals(res1.weightedScore(), res2.weightedScore(), 0.001);
        assertTrue(res1.calculationRationale().contains("CRITICAL"));
    }

    // =========================================================================
    // 3. SMART CANDIDATE FACULTY RANKING TESTS
    // =========================================================================

    @Test
    @DisplayName("Faculty Assignment: Department match and lower workload ranks faculty higher")
    void testFacultyCandidateRanking() {
        List<FacultyCandidateDTO> candidates = facultyAssignmentService.getRankedCandidates(student1.getId());

        assertNotNull(candidates);
        assertFalse(candidates.isEmpty());
        // Top candidate should belong to student's department (CS)
        FacultyCandidateDTO top = candidates.get(0);
        assertTrue(top.departmentMatch(), "Top candidate should match student department");
        assertEquals(csDept.getName(), top.departmentName());
        assertTrue(top.compositeScore() > 0.40);
    }

    @Test
    @DisplayName("AI Assignment Recommendation: Returns top candidate with deterministic fallback")
    void testAiAssignmentRecommendationFallback() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 75.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("Mentoring Case");
        req.setSourceAssessmentId(assessment.getId());

        AcademicInterventionDTO created = interventionService.createIntervention(req);
        AcademicIntervention entity = interventionRepo.findById(created.getId()).orElseThrow();

        var aiResult = aiRecommendationService.recommendFaculty(entity);
        assertNotNull(aiResult);
        assertNotNull(aiResult.selectedFacultyId());
        assertTrue(aiResult.confidence() > 0.0);
        assertNotNull(aiResult.reason());
    }

    // =========================================================================
    // 4. EFFECTIVENESS ENGINE & 6-FACTOR TESTS
    // =========================================================================

    @Test
    @DisplayName("Effectiveness Engine: Deterministic improvement delta and factor-level breakdown")
    void testEffectivenessEngineImproved() {
        AcademicRiskAssessment before = createRiskAssessment(student1, 75.0, RiskLevel.HIGH);
        AcademicRiskAssessment after = createRiskAssessment(student1, 35.0, RiskLevel.MODERATE);

        AcademicIntervention intervention = new AcademicIntervention();
        intervention.setStudent(student1);
        intervention.setSourceAssessment(before);
        intervention.setInitialRiskScore(75.0);
        intervention.setInitialRiskLevel(RiskLevel.HIGH);
        intervention.setInterventionType(InterventionType.FACULTY_MENTORING);
        intervention.setPriority(InterventionPriority.HIGH);
        intervention.setTitle("Effectiveness Test");
        intervention = interventionRepo.save(intervention);

        var eval = effectivenessService.evaluateEffectiveness(intervention, after);

        assertEquals(InterventionOutcome.IMPROVED, eval.outcome());
        assertEquals(-40.0, eval.scoreDelta(), 0.01);
        assertTrue(eval.percentageChange() < 0.0);
        assertNotNull(eval.factorEffectiveness());
        assertEquals(6, eval.factorEffectiveness().size(), "Should compare all 6 risk factors");
    }

    @Test
    @DisplayName("Effectiveness Engine: Critical persistence marks outcome as FAILED")
    void testEffectivenessEngineFailed() {
        AcademicRiskAssessment before = createRiskAssessment(student1, 75.0, RiskLevel.HIGH);
        AcademicRiskAssessment after = createRiskAssessment(student1, 85.0, RiskLevel.CRITICAL);

        AcademicIntervention intervention = new AcademicIntervention();
        intervention.setStudent(student1);
        intervention.setSourceAssessment(before);
        intervention.setInitialRiskScore(75.0);
        intervention.setInitialRiskLevel(RiskLevel.HIGH);
        intervention.setInterventionType(InterventionType.FACULTY_MENTORING);
        intervention.setPriority(InterventionPriority.HIGH);
        intervention.setTitle("Failure Test");
        intervention = interventionRepo.save(intervention);

        var eval = effectivenessService.evaluateEffectiveness(intervention, after);
        assertEquals(InterventionOutcome.FAILED, eval.outcome());
        assertTrue(eval.scoreDelta() > 0.0);
    }

    // =========================================================================
    // 5. RECURRING RISK & TERMINAL IMMUTABILITY TESTS
    // =========================================================================

    @Test
    @DisplayName("Recurring Risk: Reopening creates new linked intervention and preserves terminal immutability")
    void testRecurringRiskAndTerminalImmutability() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 70.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ATTENDANCE_INTERVENTION);
        req.setTitle("Initial Attendance Case");
        req.setSourceAssessmentId(assessment.getId());

        AcademicInterventionDTO created = interventionService.createIntervention(req);
        UUID originalId = created.getId();

        // Progress to RESOLVED
        interventionService.assignIntervention(originalId, new AssignInterventionRequest(csFaculty1.getId(), Instant.now().plus(7, ChronoUnit.DAYS), "Assign"));
        interventionService.startIntervention(originalId, "Started");
        interventionService.completeIntervention(originalId, "Finished sessions");

        AcademicRiskAssessment reassess = createRiskAssessment(student1, 40.0, RiskLevel.MODERATE);
        interventionService.reassessIntervention(originalId, reassess.getId(), "Good progress");
        interventionService.resolveIntervention(originalId, "Resolved successfully");
        interventionRepo.flush();

        AcademicIntervention originalEntity = interventionRepo.findById(originalId).orElseThrow();
        assertEquals(InterventionStatus.RESOLVED, originalEntity.getStatus());
        Instant originalUpdatedAt = originalEntity.getUpdatedAt();

        // Reopen for recurrence
        ReopenInterventionRequest reopenReq = new ReopenInterventionRequest(
                "Attendance fell below 65% again after 30 days",
                Instant.now().plus(14, ChronoUnit.DAYS),
                csFaculty1.getId(),
                "Follow-up Attendance Recovery"
        );

        AcademicCaseDTO reopened = caseManagementService.reopenCase(originalId, reopenReq);
        interventionRepo.flush();

        assertNotNull(reopened);
        assertNotEquals(originalId, reopened.id(), "Reopened case must have a brand new ID");
        assertTrue(reopened.recurring(), "Reopened case must be marked recurring");
        assertEquals(originalId, reopened.previousInterventionId(), "Must link to previous intervention");

        // Verify original terminal record remained completely untouched!
        AcademicIntervention originalAfter = interventionRepo.findById(originalId).orElseThrow();
        assertEquals(InterventionStatus.RESOLVED, originalAfter.getStatus(), "Original must remain RESOLVED");
        if (originalUpdatedAt != null) {
            assertEquals(originalUpdatedAt, originalAfter.getUpdatedAt(), "Original record must not be mutated");
        }
    }

    // =========================================================================
    // 6. SLA & HEALTH TRACKING TESTS
    // =========================================================================

    @Test
    @DisplayName("SLA & Health: Tracks ON_TRACK, OVERDUE, and calculates SLA metrics")
    void testSlaAndHealthTracking() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 60.0, RiskLevel.MODERATE);

        AcademicIntervention iv = new AcademicIntervention();
        iv.setStudent(student1);
        iv.setSourceAssessment(assessment);
        iv.setInitialRiskScore(60.0);
        iv.setInitialRiskLevel(RiskLevel.MODERATE);
        iv.setInterventionType(InterventionType.FACULTY_MENTORING);
        iv.setPriority(InterventionPriority.MEDIUM);
        iv.setStatus(InterventionStatus.ASSIGNED);
        iv.setTitle("SLA Test");
        iv.setDueDate(Instant.now().minus(2, ChronoUnit.DAYS)); // Past due date
        iv = interventionRepo.save(iv);

        InterventionHealth health = healthAndSlaService.calculateHealth(iv);
        assertEquals(InterventionHealth.OVERDUE, health);

        var metrics = healthAndSlaService.computeSlaMetrics(iv);
        assertEquals("OVERDUE", metrics.completionSlaStatus());
        assertNotNull(metrics.overdueDurationHours());
        assertTrue(metrics.overdueDurationHours() > 0);
    }

    // =========================================================================
    // 7. SECURITY & NOTE VISIBILITY TESTS
    // =========================================================================

    @Test
    @DisplayName("Security: Students can ONLY see STUDENT_VISIBLE notes, never INTERNAL notes")
    void testStudentNoteVisibilityProtection() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 65.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ACADEMIC_COUNSELLING);
        req.setTitle("Counseling Notes Security Test");
        req.setSourceAssessmentId(assessment.getId());
        req.setAssignedFacultyId(csFaculty1.getId());

        AcademicInterventionDTO created = interventionService.createIntervention(req);
        UUID caseId = created.getId();

        // Admin/Faculty adds an INTERNAL note
        caseManagementService.addCaseNote(caseId, new CaseNoteRequest("Confidential psychological review: high anxiety", NoteVisibility.INTERNAL));

        // Admin/Faculty adds a STUDENT_VISIBLE note
        caseManagementService.addCaseNote(caseId, new CaseNoteRequest("Please review Chapter 4-6 study guide before Thursday", NoteVisibility.STUDENT_VISIBLE));

        // Faculty views case detail: sees both notes
        loginAs(facultyUser);
        AcademicCaseDetailDTO facultyDetail = caseManagementService.getCaseDetail(caseId);
        assertEquals(3, facultyDetail.timeline().size(), "Faculty should see creation event + both notes");

        // Student views case detail: sees ONLY STUDENT_VISIBLE note!
        loginAs(studentUser1);
        AcademicCaseDetailDTO studentDetail = caseManagementService.getCaseDetail(caseId);
        assertNotNull(studentDetail);
        assertFalse(studentDetail.timeline().isEmpty());

        for (InterventionEventDTO ev : studentDetail.timeline()) {
            assertNotEquals(NoteVisibility.INTERNAL, ev.getVisibility(), "Student must NEVER receive an INTERNAL note!");
            assertFalse(ev.getNotes() != null && ev.getNotes().contains("Confidential psychological review"),
                    "Internal confidential notes must be stripped for students");
        }
    }

    @Test
    @DisplayName("Security & IDOR: Student 2 cannot access Student 1's academic case")
    void testStudentCaseIsolationIdor() {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 65.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.ACADEMIC_COUNSELLING);
        req.setTitle("IDOR Protection Test");
        req.setSourceAssessmentId(assessment.getId());

        AcademicInterventionDTO created = interventionService.createIntervention(req);
        UUID caseId = created.getId();

        // Student 2 attempts to view Student 1's case detail
        loginAs(studentUser2);
        assertThrows(AccessDeniedException.class, () -> caseManagementService.getCaseDetail(caseId));
    }

    // =========================================================================
    // 8. INSTITUTIONAL ANALYTICS & WORKLOAD TESTS
    // =========================================================================

    @Test
    @DisplayName("Analytics: Correctly calculates institutional counts and faculty workload metrics")
    void testInstitutionalAnalyticsAndWorkloads() {
        AcademicRiskAssessment assessment1 = createRiskAssessment(student1, 80.0, RiskLevel.CRITICAL);
        AcademicRiskAssessment assessment2 = createRiskAssessment(student2, 60.0, RiskLevel.HIGH);

        CreateInterventionRequest req1 = new CreateInterventionRequest();
        req1.setStudentId(student1.getId());
        req1.setInterventionType(InterventionType.HOD_ESCALATION);
        req1.setTitle("Case 1");
        req1.setSourceAssessmentId(assessment1.getId());
        req1.setAssignedFacultyId(csFaculty1.getId());
        interventionService.createIntervention(req1);

        CreateInterventionRequest req2 = new CreateInterventionRequest();
        req2.setStudentId(student2.getId());
        req2.setInterventionType(InterventionType.BACKLOG_RECOVERY);
        req2.setTitle("Case 2");
        req2.setSourceAssessmentId(assessment2.getId());
        req2.setAssignedFacultyId(ecFaculty.getId());
        interventionService.createIntervention(req2);

        loginAs(adminUser);
        InterventionAnalyticsDTO analytics = analyticsService.getAnalytics();
        assertNotNull(analytics);
        assertTrue(analytics.totalCases() >= 2);
        assertTrue(analytics.activeCases() >= 2);
        assertNotNull(analytics.byType());
        assertNotNull(analytics.byDepartment());

        List<FacultyWorkloadDTO> workloads = analyticsService.getFacultyWorkloads();
        assertNotNull(workloads);
        assertFalse(workloads.isEmpty());
    }

    // =========================================================================
    // 9. AI TOOL AUTHORIZATION TESTS
    // =========================================================================

    @Test
    @DisplayName("AI Tool: GetAcademicCaseSummaryTool executes successfully for authorized user")
    void testAiCaseSummaryTool() throws Exception {
        AcademicRiskAssessment assessment = createRiskAssessment(student1, 75.0, RiskLevel.HIGH);

        CreateInterventionRequest req = new CreateInterventionRequest();
        req.setStudentId(student1.getId());
        req.setInterventionType(InterventionType.FACULTY_MENTORING);
        req.setTitle("AI Tool Case");
        req.setSourceAssessmentId(assessment.getId());

        AcademicInterventionDTO created = interventionService.createIntervention(req);

        loginAs(adminUser);
        ToolContext context = new ToolContext(new SecurityUser(adminUser));
        var input = objectMapper.readTree("{\"caseId\":\"" + created.getId() + "\"}");

        ToolResult result = caseSummaryTool.execute(context, input);
        assertNotNull(result);
        assertTrue(result.isSuccess());
    }
}

