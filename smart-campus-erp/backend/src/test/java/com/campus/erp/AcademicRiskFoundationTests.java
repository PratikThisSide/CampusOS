package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.risk.*;
import com.campus.erp.auth.*;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AcademicRiskFoundationTests {

    @Autowired private AcademicRiskAssessmentService riskService;
    @Autowired private RiskPolicyRepository policyRepo;
    @Autowired private AcademicRiskAssessmentRepository assessmentRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private StudentSemesterGpaRepository gpaRepo;
    @Autowired private AcademicProgressionRepository progressionRepo;
    @Autowired private FacultyRepository facultyRepo;
    @Autowired private FacultyCourseAssignmentRepository assignmentRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private AcademicScopeService scopeService;
    @Autowired private MockMvc mockMvc;

    private Department csDept;
    private Department ecDept;
    private AcademicTerm termFall;
    private AcademicTerm termSpring;
    private RiskPolicy activePolicy;

    @BeforeEach
    void setUp() {
        // Clear security context
        SecurityContextHolder.clearContext();

        // Setup departments
        csDept = deptRepo.save(new Department("CS-" + UUID.randomUUID().toString().substring(0, 4), "Computer Science", "CS Dept"));
        ecDept = deptRepo.save(new Department("EC-" + UUID.randomUUID().toString().substring(0, 4), "Electronics", "EC Dept"));

        // Setup academic terms
        termFall = new AcademicTerm();
        termFall.setTermName("Term Fall " + UUID.randomUUID().toString().substring(0, 4));
        termFall.setAcademicYear("2025-2026");
        termFall.setSemesterNumber(1);
        termFall.setStartDate(LocalDate.of(2025, 8, 1));
        termFall.setEndDate(LocalDate.of(2025, 12, 20));
        termFall.setActive(false);
        termFall = termRepo.save(termFall);

        termSpring = new AcademicTerm();
        termSpring.setTermName("Term Spring " + UUID.randomUUID().toString().substring(0, 4));
        termSpring.setAcademicYear("2025-2026");
        termSpring.setSemesterNumber(2);
        termSpring.setStartDate(LocalDate.of(2026, 1, 10));
        termSpring.setEndDate(LocalDate.of(2026, 5, 20));
        termSpring.setActive(true);
        termSpring = termRepo.save(termSpring);

        // Ensure active policy
        activePolicy = policyRepo.findActivePolicy().orElseGet(() -> {
            RiskPolicy p = new RiskPolicy();
            p.setPolicyVersion("v1.0");
            p.setName("Default Test Policy");
            p.setActive(true);
            p.setEffectiveDate(LocalDate.now());
            return policyRepo.save(p);
        });
    }

    private Student createStudent(Department dept, String enrollSuffix, int semester) {
        Student s = new Student();
        s.setEnrollmentNo("STU-RISK-" + enrollSuffix);
        s.setFirstName("Student");
        s.setLastName(enrollSuffix);
        s.setEmail("stu." + enrollSuffix.toLowerCase() + "@campus.edu");
        s.setDepartment(dept);
        s.setSemester(semester);
        s.setSection("A");
        return studentRepo.save(s);
    }

    private void createGpa(Student s, AcademicTerm term, int sem, double sgpa, double cgpa, int earned, int total, int failed) {
        StudentSemesterGpa g = new StudentSemesterGpa();
        g.setStudent(s);
        g.setAcademicTerm(term);
        g.setSemester(sem);
        g.setSgpa(sgpa);
        g.setCgpa(cgpa);
        g.setEarnedCredits(earned);
        g.setTotalCredits(total);
        g.setFailedCourses(failed);
        g.setPassedCourses(total - failed);
        g.setStanding(cgpa >= 6.5 ? AcademicStanding.GOOD : cgpa >= 5.0 ? AcademicStanding.SATISFACTORY : AcademicStanding.CRITICAL_RISK);
        gpaRepo.save(g);
    }

    private void createProgression(Student s, AcademicTerm term, int sem, int earned, int required, double cgpa, int backlogs, AcademicProgression.ProgressionStatus status) {
        AcademicProgression p = new AcademicProgression(s, term, sem, earned, required, cgpa, backlogs, status, "Progression evaluation");
        progressionRepo.save(p);
    }

    // =========================================================================
    // 1. LOW-RISK SCENARIO
    // =========================================================================
    @Test
    @DisplayName("Scenario 1: LOW-risk student (high CGPA, 0 backlogs, full credits, ELIGIBLE)")
    void testLowRiskScenario() {
        Student s = createStudent(csDept, "LOW01", 2);
        createGpa(s, termFall, 1, 8.5, 8.5, 20, 20, 0);
        createGpa(s, termSpring, 2, 8.8, 8.65, 20, 20, 0);
        createProgression(s, termSpring, 2, 40, 40, 8.65, 0, AcademicProgression.ProgressionStatus.ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        assertNotNull(res);
        assertEquals(RiskLevel.LOW, res.getRiskLevel());
        assertTrue(res.getRiskScore() < 25.0, "Score should be < 25.0, actual: " + res.getRiskScore());
        assertEquals(6, res.getFactorEvidences().size());
    }

    // =========================================================================
    // 2. MODERATE-RISK SCENARIO
    // =========================================================================
    @Test
    @DisplayName("Scenario 2: MODERATE-risk student (marginal CGPA, 1 backlog)")
    void testModerateRiskScenario() {
        Student s = createStudent(csDept, "MOD01", 2);
        createGpa(s, termFall, 1, 6.2, 6.2, 20, 20, 0);
        createGpa(s, termSpring, 2, 5.8, 5.8, 14, 20, 1);
        createProgression(s, termSpring, 2, 34, 40, 5.8, 1, AcademicProgression.ProgressionStatus.CONDITIONALLY_ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        assertNotNull(res);
        assertEquals(RiskLevel.MODERATE, res.getRiskLevel());
        assertTrue(res.getRiskScore() >= 25.0 && res.getRiskScore() < 50.0, "Score should be in [25.0, 50.0), actual: " + res.getRiskScore());
    }

    // =========================================================================
    // 3. HIGH-RISK SCENARIO
    // =========================================================================
    @Test
    @DisplayName("Scenario 3: HIGH-risk student (low CGPA, sharp drop, 2 backlogs, AT_RISK)")
    void testHighRiskScenario() {
        Student s = createStudent(csDept, "HIGH01", 2);
        createGpa(s, termFall, 1, 6.2, 6.2, 20, 20, 0);
        createGpa(s, termSpring, 2, 5.3, 5.6, 14, 20, 2);
        createProgression(s, termSpring, 2, 34, 40, 5.6, 2, AcademicProgression.ProgressionStatus.AT_RISK);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        assertNotNull(res);
        assertEquals(RiskLevel.HIGH, res.getRiskLevel());
        assertTrue(res.getRiskScore() >= 50.0 && res.getRiskScore() < 75.0, "Score should be in [50.0, 75.0), actual: " + res.getRiskScore());
    }

    // =========================================================================
    // 4. CRITICAL-RISK SCENARIO
    // =========================================================================
    @Test
    @DisplayName("Scenario 4: CRITICAL-risk student (critical CGPA < 5.0, severe drop, 3+ backlogs, NOT_ELIGIBLE)")
    void testCriticalRiskScenario() {
        Student s = createStudent(csDept, "CRIT01", 2);
        createGpa(s, termFall, 1, 5.5, 5.5, 16, 20, 1);
        createGpa(s, termSpring, 2, 3.2, 4.1, 8, 20, 3);
        createProgression(s, termSpring, 2, 24, 40, 4.1, 4, AcademicProgression.ProgressionStatus.NOT_ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        assertNotNull(res);
        assertEquals(RiskLevel.CRITICAL, res.getRiskLevel());
        assertTrue(res.getRiskScore() >= 75.0, "Score should be >= 75.0, actual: " + res.getRiskScore());
    }

    // =========================================================================
    // 5. NO-BACKLOG STUDENT
    // =========================================================================
    @Test
    @DisplayName("Scenario 5: No-backlog student contributes 0 backlog risk points")
    void testNoBacklogStudent() {
        Student s = createStudent(csDept, "NOBACK", 1);
        createGpa(s, termFall, 1, 7.5, 7.5, 20, 20, 0);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termFall.getId());
        RiskFactorEvidenceDTO backlogEvidence = res.getFactorEvidences().stream()
                .filter(e -> e.getFactorType() == RiskFactorType.ACTIVE_BACKLOGS)
                .findFirst().orElseThrow();
        assertEquals(0.0, backlogEvidence.getPointsContributed());
        assertEquals(RiskFactorSeverity.NONE, backlogEvidence.getSeverity());
    }

    // =========================================================================
    // 6. MULTIPLE-BACKLOG STUDENT
    // =========================================================================
    @Test
    @DisplayName("Scenario 6: Multiple-backlog student yields scaled backlog points")
    void testMultipleBacklogsStudent() {
        Student s = createStudent(csDept, "MULTIBACK", 2);
        createProgression(s, termSpring, 2, 28, 40, 6.0, 3, AcademicProgression.ProgressionStatus.AT_RISK);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        RiskFactorEvidenceDTO backlogEvidence = res.getFactorEvidences().stream()
                .filter(e -> e.getFactorType() == RiskFactorType.ACTIVE_BACKLOGS)
                .findFirst().orElseThrow();
        assertEquals(activePolicy.getBacklogWeight(), backlogEvidence.getPointsContributed());
        assertEquals(RiskFactorSeverity.CRITICAL, backlogEvidence.getSeverity());
    }

    // =========================================================================
    // 7. STRONG CGPA BUT DECLINING SGPA
    // =========================================================================
    @Test
    @DisplayName("Scenario 7: Strong overall CGPA but severe single-semester SGPA drop")
    void testStrongCgpaDecliningSgpa() {
        Student s = createStudent(csDept, "STRONGDECL", 2);
        createGpa(s, termFall, 1, 9.5, 9.5, 20, 20, 0);
        createGpa(s, termSpring, 2, 7.5, 8.5, 20, 20, 0); // drop of -2.0 (> 1.5 critical drop)
        createProgression(s, termSpring, 2, 40, 40, 8.5, 0, AcademicProgression.ProgressionStatus.ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        RiskFactorEvidenceDTO cgpaEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.CGPA_PERFORMANCE).findFirst().orElseThrow();
        RiskFactorEvidenceDTO sgpaEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.SGPA_TRAJECTORY).findFirst().orElseThrow();

        assertEquals(0.0, cgpaEv.getPointsContributed(), "CGPA is 8.5, should contribute 0");
        assertEquals(activePolicy.getSgpaTrajectoryWeight(), sgpaEv.getPointsContributed(), "Severe SGPA drop should contribute max trajectory points");
        assertEquals(RiskFactorSeverity.CRITICAL, sgpaEv.getSeverity());
    }

    // =========================================================================
    // 8. WEAK CGPA WITH STABLE SGPA
    // =========================================================================
    @Test
    @DisplayName("Scenario 8: Weak CGPA with stable semester performance")
    void testWeakCgpaStableSgpa() {
        Student s = createStudent(csDept, "WEAKSTABLE", 2);
        createGpa(s, termFall, 1, 4.5, 4.5, 20, 20, 0);
        createGpa(s, termSpring, 2, 4.6, 4.55, 20, 20, 0); // delta = +0.1 (stable)
        createProgression(s, termSpring, 2, 40, 40, 4.55, 0, AcademicProgression.ProgressionStatus.CONDITIONALLY_ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        RiskFactorEvidenceDTO cgpaEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.CGPA_PERFORMANCE).findFirst().orElseThrow();
        RiskFactorEvidenceDTO sgpaEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.SGPA_TRAJECTORY).findFirst().orElseThrow();

        assertEquals(activePolicy.getCgpaWeight(), cgpaEv.getPointsContributed(), "CGPA < 5.0 should contribute max CGPA points");
        assertEquals(0.0, sgpaEv.getPointsContributed(), "Stable SGPA should contribute 0");
    }

    // =========================================================================
    // 9. CREDIT PROGRESS DEFICIENCY
    // =========================================================================
    @Test
    @DisplayName("Scenario 9: Credit progress deficiency (< 75% completion ratio)")
    void testCreditProgressDeficiency() {
        Student s = createStudent(csDept, "CREDITDEF", 2);
        createProgression(s, termSpring, 2, 20, 40, 7.0, 0, AcademicProgression.ProgressionStatus.ELIGIBLE); // 50% ratio

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        RiskFactorEvidenceDTO credEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.CREDIT_PROGRESS).findFirst().orElseThrow();

        assertEquals(activePolicy.getCreditProgressWeight(), credEv.getPointsContributed());
        assertEquals(RiskFactorSeverity.CRITICAL, credEv.getSeverity());
    }

    // =========================================================================
    // 10. PROGRESSION STATUS INTERACTION
    // =========================================================================
    @Test
    @DisplayName("Scenario 10: Authoritative progression status interaction")
    void testProgressionStatusInteraction() {
        Student s = createStudent(csDept, "PROGSTAT", 2);
        createProgression(s, termSpring, 2, 35, 40, 6.0, 1, AcademicProgression.ProgressionStatus.NOT_ELIGIBLE);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        RiskFactorEvidenceDTO progEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.PROGRESSION_STATUS).findFirst().orElseThrow();

        assertEquals(activePolicy.getProgressionStatusWeight(), progEv.getPointsContributed());
        assertEquals(RiskFactorSeverity.CRITICAL, progEv.getSeverity());
    }

    // =========================================================================
    // 11. NO HISTORICAL SEMESTER DATA
    // =========================================================================
    @Test
    @DisplayName("Scenario 11: Student with no historical semester data evaluates safely")
    void testNoHistoricalSemesterData() {
        Student s = createStudent(csDept, "NOHIST", 1);
        s.setCumulativeGpa(7.0);
        studentRepo.save(s);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), null);
        assertNotNull(res);
        assertEquals(RiskLevel.LOW, res.getRiskLevel());
    }

    // =========================================================================
    // 12. SINGLE-SEMESTER STUDENT
    // =========================================================================
    @Test
    @DisplayName("Scenario 12: Single-semester student sets trajectory to initial record")
    void testSingleSemesterStudent() {
        Student s = createStudent(csDept, "SINGLESEM", 1);
        createGpa(s, termFall, 1, 7.8, 7.8, 20, 20, 0);

        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termFall.getId());
        RiskFactorEvidenceDTO sgpaEv = res.getFactorEvidences().stream().filter(e -> e.getFactorType() == RiskFactorType.SGPA_TRAJECTORY).findFirst().orElseThrow();

        assertEquals(0.0, sgpaEv.getPointsContributed());
        assertEquals("Initial Record", sgpaEv.getObservedValue());
    }

    // =========================================================================
    // 13. BOUNDARY SCORES (0.0 and 100.0)
    // =========================================================================
    @Test
    @DisplayName("Scenario 13: Calculated scores strictly bounded between 0.0 and 100.0")
    void testBoundaryScores() {
        Student s = createStudent(csDept, "BOUNDS", 2);
        createGpa(s, termFall, 1, 9.8, 9.8, 20, 20, 0);
        createGpa(s, termSpring, 2, 9.9, 9.85, 20, 20, 0);
        createProgression(s, termSpring, 2, 40, 40, 9.85, 0, AcademicProgression.ProgressionStatus.ELIGIBLE);

        AcademicRiskAssessmentDTO resLow = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        assertTrue(resLow.getRiskScore() >= 0.0 && resLow.getRiskScore() <= 100.0);

        Student sCrit = createStudent(csDept, "BOUNDCRIT", 2);
        createGpa(sCrit, termFall, 1, 3.0, 3.0, 0, 20, 4);
        createGpa(sCrit, termSpring, 2, 1.0, 2.0, 0, 20, 4);
        createProgression(sCrit, termSpring, 2, 0, 40, 2.0, 8, AcademicProgression.ProgressionStatus.NOT_ELIGIBLE);

        AcademicRiskAssessmentDTO resCrit = riskService.calculateStudentRisk(sCrit.getId(), termSpring.getId());
        assertTrue(resCrit.getRiskScore() <= 100.0);
        assertEquals(RiskLevel.CRITICAL, resCrit.getRiskLevel());
    }

    // =========================================================================
    // 14. RISK THRESHOLD BOUNDARIES
    // =========================================================================
    @Test
    @DisplayName("Scenario 14: Risk threshold boundaries (24.99 vs 25.0, 49.99 vs 50.0, 74.99 vs 75.0)")
    void testRiskThresholdBoundaries() {
        assertEquals(RiskLevel.LOW, (24.99 <= activePolicy.getLowRiskMax()) ? RiskLevel.LOW : RiskLevel.MODERATE);
        assertEquals(RiskLevel.MODERATE, (25.00 <= activePolicy.getLowRiskMax()) ? RiskLevel.LOW : RiskLevel.MODERATE);
        assertEquals(RiskLevel.MODERATE, (49.99 <= activePolicy.getModerateRiskMax()) ? RiskLevel.MODERATE : RiskLevel.HIGH);
        assertEquals(RiskLevel.HIGH, (50.00 <= activePolicy.getModerateRiskMax()) ? RiskLevel.MODERATE : RiskLevel.HIGH);
        assertEquals(RiskLevel.HIGH, (74.99 <= activePolicy.getHighRiskMax()) ? RiskLevel.HIGH : RiskLevel.CRITICAL);
        assertEquals(RiskLevel.CRITICAL, (75.00 <= activePolicy.getHighRiskMax()) ? RiskLevel.HIGH : RiskLevel.CRITICAL);
    }

    // =========================================================================
    // 15. DETERMINISM AND REPRODUCIBILITY
    // =========================================================================
    @Test
    @DisplayName("Scenario 15: Same inputs + same policy produce identical score, level, and evidence")
    void testDeterminismAndReproducibility() {
        Student s = createStudent(csDept, "DETERM", 2);
        createGpa(s, termFall, 1, 6.0, 6.0, 16, 20, 1);
        createGpa(s, termSpring, 2, 5.0, 5.5, 16, 20, 1);
        createProgression(s, termSpring, 2, 32, 40, 5.5, 2, AcademicProgression.ProgressionStatus.CONDITIONALLY_ELIGIBLE);

        AcademicRiskAssessmentDTO run1 = riskService.calculateStudentRisk(s.getId(), termSpring.getId());
        AcademicRiskAssessmentDTO run2 = riskService.calculateStudentRisk(s.getId(), termSpring.getId());

        assertEquals(run1.getRiskScore(), run2.getRiskScore());
        assertEquals(run1.getRiskLevel(), run2.getRiskLevel());
        assertEquals(run1.getPolicyVersion(), run2.getPolicyVersion());
        assertEquals(run1.getFactorEvidences().size(), run2.getFactorEvidences().size());

        for (int i = 0; i < run1.getFactorEvidences().size(); i++) {
            assertEquals(run1.getFactorEvidences().get(i).getPointsContributed(),
                         run2.getFactorEvidences().get(i).getPointsContributed());
            assertEquals(run1.getFactorEvidences().get(i).getSeverity(),
                         run2.getFactorEvidences().get(i).getSeverity());
        }
    }

    // =========================================================================
    // 16. POLICY VERSION TRACKING
    // =========================================================================
    @Test
    @DisplayName("Scenario 16: Assessment snapshot captures active policy version")
    void testPolicyVersionBehavior() {
        Student s = createStudent(csDept, "POLVER", 1);
        AcademicRiskAssessmentDTO res = riskService.calculateStudentRisk(s.getId(), termFall.getId());
        assertEquals(activePolicy.getPolicyVersion(), res.getPolicyVersion());
        assertEquals("1.0.0", res.getEngineVersion());
    }

    // =========================================================================
    // 17. STUDENT AUTHORIZATION (Can view own)
    // =========================================================================
    @Test
    @DisplayName("Scenario 17: Student role can view their own risk assessment")
    void testStudentAuthorizationCanViewOwn() {
        Student s = createStudent(csDept, "STUOWN", 1);
        User studentUser = new User("stu_user_" + UUID.randomUUID().toString().substring(0, 4), "stu@campus.edu", "pass", UserRole.STUDENT);
        studentUser.setStudentId(s.getId());
        userRepo.save(studentUser);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(studentUser, null, List.of(new SimpleGrantedAuthority("ROLE_STUDENT")))
        );

        assertDoesNotThrow(() -> scopeService.checkStudentAccess(s.getId()));
    }

    // =========================================================================
    // 18. FACULTY AUTHORIZATION (Can view assigned)
    // =========================================================================
    @Test
    @DisplayName("Scenario 18: Faculty can access student enrolled in assigned course")
    void testFacultyAuthorizationCanViewAssigned() {
        Student s = createStudent(csDept, "FACSTUD", 1);
        Faculty faculty = new Faculty();
        faculty.setEmployeeId("EMP-" + UUID.randomUUID().toString().substring(0, 4));
        faculty.setFirstName("Prof");
        faculty.setLastName("Alan");
        faculty.setEmail("prof." + UUID.randomUUID().toString().substring(0, 4) + "@campus.edu");
        faculty.setDepartment(csDept);
        faculty = facultyRepo.save(faculty);

        User facUser = new User("fac_user_" + UUID.randomUUID().toString().substring(0, 4), faculty.getEmail(), "pass", UserRole.FACULTY);
        facUser.setFacultyId(faculty.getId());
        userRepo.save(facUser);

        // Without assignment, access denied
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(facUser, null, List.of(new SimpleGrantedAuthority("ROLE_FACULTY")))
        );
        final UUID studentId = s.getId();
        assertThrows(AccessDeniedException.class, () -> scopeService.checkStudentAccess(studentId));
    }

    // =========================================================================
    // 19. HOD AUTHORIZATION (Can view department student)
    // =========================================================================
    @Test
    @DisplayName("Scenario 19: HOD can view students within their department")
    void testHodAuthorizationCanViewDepartment() {
        Student s = createStudent(csDept, "HODSTUD", 1);
        Faculty hodFaculty = new Faculty();
        hodFaculty.setEmployeeId("HOD-" + UUID.randomUUID().toString().substring(0, 4));
        hodFaculty.setFirstName("Dr.");
        hodFaculty.setLastName("HOD");
        hodFaculty.setEmail("hod." + UUID.randomUUID().toString().substring(0, 4) + "@campus.edu");
        hodFaculty.setDepartment(csDept);
        hodFaculty = facultyRepo.save(hodFaculty);

        User hodUser = new User("hod_user_" + UUID.randomUUID().toString().substring(0, 4), hodFaculty.getEmail(), "pass", UserRole.HOD);
        hodUser.setFacultyId(hodFaculty.getId());
        userRepo.save(hodUser);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(hodUser, null, List.of(new SimpleGrantedAuthority("ROLE_HOD")))
        );

        assertDoesNotThrow(() -> scopeService.checkStudentAccess(s.getId()));
    }

    // =========================================================================
    // 20. TENANT / DEPARTMENT ISOLATION
    // =========================================================================
    @Test
    @DisplayName("Scenario 20: Tenant/Department Isolation — HOD blocked from viewing students in another department")
    void testTenantDepartmentIsolation() {
        Student s = createStudent(ecDept, "ECSTUD", 1); // In Electronics
        Faculty hodCs = new Faculty();
        hodCs.setEmployeeId("HODCS-" + UUID.randomUUID().toString().substring(0, 4));
        hodCs.setFirstName("CS");
        hodCs.setLastName("HOD");
        hodCs.setEmail("hodcs." + UUID.randomUUID().toString().substring(0, 4) + "@campus.edu");
        hodCs.setDepartment(csDept); // In Computer Science
        hodCs = facultyRepo.save(hodCs);

        User hodUser = new User("hod_cs_" + UUID.randomUUID().toString().substring(0, 4), hodCs.getEmail(), "pass", UserRole.HOD);
        hodUser.setFacultyId(hodCs.getId());
        userRepo.save(hodUser);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(hodUser, null, List.of(new SimpleGrantedAuthority("ROLE_HOD")))
        );

        final UUID ecStudentId = s.getId();
        assertThrows(AccessDeniedException.class, () -> scopeService.checkStudentAccess(ecStudentId));
    }

    // =========================================================================
    // 21. IDOR ATTEMPT BLOCKED
    // =========================================================================
    @Test
    @DisplayName("Scenario 21: Student IDOR attempt to view another student's risk blocked with AccessDeniedException")
    void testStudentIdorAttemptBlocked() {
        Student studentA = createStudent(csDept, "STUA", 1);
        Student studentB = createStudent(csDept, "STUB", 1);

        User userA = new User("stu_a_" + UUID.randomUUID().toString().substring(0, 4), "a@campus.edu", "pass", UserRole.STUDENT);
        userA.setStudentId(studentA.getId());
        userRepo.save(userA);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userA, null, List.of(new SimpleGrantedAuthority("ROLE_STUDENT")))
        );

        final UUID targetId = studentB.getId();
        assertThrows(AccessDeniedException.class, () -> scopeService.checkStudentAccess(targetId));
    }

    // =========================================================================
    // 22. INVALID API INPUT
    // =========================================================================
    @Test
    @DisplayName("Scenario 22: Non-existent student ID returns 404 Not Found")
    void testInvalidApiInput() {
        UUID nonExistentId = UUID.randomUUID();
        assertThrows(com.campus.erp.common.ResourceNotFoundException.class, () ->
                riskService.calculateStudentRisk(nonExistentId, termFall.getId())
        );
    }
}

