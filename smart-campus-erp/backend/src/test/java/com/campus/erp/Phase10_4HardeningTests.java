package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.assessment.*;
import com.campus.erp.auth.*;
import com.campus.erp.common.ValidationException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class Phase10_4HardeningTests {

    @Autowired private ResultWorkflowService resultWorkflowService;
    @Autowired private MarksEntryService marksEntryService;
    @Autowired private AssessmentMarksService assessmentMarksService;
    @Autowired private AssessmentSchemeService assessmentSchemeService;
    @Autowired private TranscriptVersioningService transcriptVersioningService;
    @Autowired private AcademicResultCalculationService calculationService;
    @Autowired private AcademicAnomalyDetector anomalyDetector;
    @Autowired private AcademicScopeService academicScopeService;

    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository examResultRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private AssessmentSchemeRepository schemeRepo;
    @Autowired private AssessmentComponentRepository componentRepo;
    @Autowired private StudentAssessmentMarkRepository markRepo;
    @Autowired private AcademicAnomalyRepository anomalyRepo;
    @Autowired private TranscriptVersionRepository transcriptVersionRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private MockMvc mockMvc;

    private Department dept;
    private Course course;
    private AcademicTerm term;
    private Student student1;
    private Student student2;
    private User adminUser;
    private User student1User;
    private User student2User;

    @BeforeEach
    void setUp() {
        dept = deptRepo.findByCode("CSE").orElseGet(() ->
                deptRepo.save(new Department("CSE", "Computer Science", "CSE Dept")));

        term = new AcademicTerm();
        term.setTermName("Term Phase 10.4");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepo.save(term);

        course = courseRepo.findByCode("CS104").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS104");
            c.setName("Architecture & Security");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });

        student1 = new Student();
        student1.setEnrollmentNo("STU-104-A" + UUID.randomUUID().toString().substring(0, 4));
        student1.setFirstName("Rahul");
        student1.setLastName("Verma");
        student1.setEmail("rahul" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
        student1.setDepartment(dept);
        student1.setSemester(1);
        student1.setSection("A");
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("STU-104-B" + UUID.randomUUID().toString().substring(0, 4));
        student2.setFirstName("Ananya");
        student2.setLastName("Iyer");
        student2.setEmail("ananya" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
        student2.setDepartment(dept);
        student2.setSemester(1);
        student2.setSection("B");
        student2 = studentRepo.save(student2);

        adminUser = new User("admin_" + UUID.randomUUID(), "adm104@test.edu", "pass", UserRole.ADMIN);
        adminUser = userRepo.save(adminUser);

        student1User = new User("s1_" + UUID.randomUUID(), "s1_104@test.edu", "pass", UserRole.STUDENT);
        student1User.setStudentId(student1.getId());
        student1User = userRepo.save(student1User);

        student2User = new User("s2_" + UUID.randomUUID(), "s2_104@test.edu", "pass", UserRole.STUDENT);
        student2User.setStudentId(student2.getId());
        student2User = userRepo.save(student2User);
    }

    private void authenticate(User user) {
        SecurityUser su = new SecurityUser(user);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(su, null, su.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Hardening Invariant 1: Locked exam is strictly immutable across all roles and entry routes")
    void testLockedExamIsImmutableAcrossAllRoles() {
        authenticate(adminUser);

        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setExamType(ExamType.END_SEMESTER);
        exam.setTitle("Locked Final Exam");
        exam.setExamDate(LocalDate.of(2026, 5, 20));
        exam.setStartTime(LocalTime.of(9, 0));
        exam.setEndTime(LocalTime.of(12, 0));
        exam.setMaxMarks(100.0);
        exam.setPassingMarks(40.0);
        exam.setWeightage(1.0);
        exam.setStatus(ExamStatus.LOCKED);
        exam = examRepo.save(exam);

        final UUID examId = exam.getId();

        // 1. Result workflow actions must fail on LOCKED
        String[] actions = {"CALCULATE", "SUBMIT", "APPROVE", "REJECT", "REQUEST_CORRECTION", "PUBLISH", "LOCK"};
        for (String action : actions) {
            ResultWorkflowActionRequest req = new ResultWorkflowActionRequest(examId, action, "Attempt on locked exam");
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> resultWorkflowService.executeWorkflowAction(req),
                    "Workflow action " + action + " must throw IllegalStateException on LOCKED exam");
            assertTrue(ex.getMessage().contains("LOCKED") || ex.getMessage().contains("immutable"));
        }

        // 2. Batch marks entry must fail on LOCKED
        BatchMarksEntryRequest batchReq = new BatchMarksEntryRequest();
        batchReq.setRows(List.of(new MarksEntryRowDTO(student1.getId(), 85.0, ResultStatus.PASS)));
        IllegalStateException marksEx = assertThrows(IllegalStateException.class,
                () -> marksEntryService.submitBatchMarks(examId, batchReq));
        assertTrue(marksEx.getMessage().contains("LOCKED"));

        // 3. Assessment marks service must fail on LOCKED course exam
        AssessmentComponent comp = new AssessmentComponent();
        comp.setName("Test EndSem");
        comp.setComponentType(AssessmentComponent.ComponentType.END_SEMESTER);
        comp.setWeightage(100.0);
        comp.setMaxMarks(100.0);
        comp.setPassingMarks(40.0);
        comp.setDisplayOrder(1);
        comp.setIsMandatory(true);

        AssessmentScheme scheme = new AssessmentScheme();
        scheme.setName("Scheme 104");
        scheme.setCourse(course);
        scheme.setAcademicTerm(term);
        scheme.setTotalWeight(100.0);
        scheme.setStatus(AssessmentScheme.SchemeStatus.ACTIVE);
        scheme = schemeRepo.save(scheme);

        comp.setScheme(scheme);
        comp = componentRepo.save(comp);
        scheme.setComponents(List.of(comp));

        BulkMarksEntryRequest bulkReq = new BulkMarksEntryRequest(
                comp.getId(), course.getId(), term.getId(), null, false,
                List.of(new BulkMarksEntryRequest.MarkRow(student1.getId(), 85.0, 100.0, "Good"))
        );

        IllegalStateException schemeMarksEx = assertThrows(IllegalStateException.class,
                () -> assessmentMarksService.recordBulkMarks(bulkReq));
        assertTrue(schemeMarksEx.getMessage().contains("LOCKED"));
    }

    @Test
    @DisplayName("Hardening Invariant 2: Invalid result lifecycle transitions are strictly rejected")
    void testInvalidStateTransitionsRejected() {
        authenticate(adminUser);

        Exam draftExam = new Exam();
        draftExam.setAcademicTerm(term);
        draftExam.setCourse(course);
        draftExam.setExamType(ExamType.MIDTERM);
        draftExam.setTitle("Draft Midterm");
        draftExam.setExamDate(LocalDate.of(2026, 4, 10));
        draftExam.setStartTime(LocalTime.of(10, 0));
        draftExam.setEndTime(LocalTime.of(12, 0));
        draftExam.setMaxMarks(50.0);
        draftExam.setPassingMarks(20.0);
        draftExam.setWeightage(1.0);
        draftExam.setStatus(ExamStatus.DRAFT);
        draftExam = examRepo.save(draftExam);

        final UUID draftExamId = draftExam.getId();

        // Cannot SUBMIT from DRAFT
        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "SUBMIT", "test")));

        // Cannot APPROVE from DRAFT
        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "APPROVE", "test")));

        // Cannot PUBLISH from DRAFT
        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "PUBLISH", "test")));

        // Cannot LOCK from DRAFT
        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "LOCK", "test")));

        // Switch to CALCULATED: Cannot directly APPROVE without SUBMITTING
        draftExam.setStatus(ExamStatus.CALCULATED);
        examRepo.save(draftExam);

        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "APPROVE", "test")));

        assertThrows(IllegalStateException.class, () ->
                resultWorkflowService.executeWorkflowAction(new ResultWorkflowActionRequest(draftExamId, "PUBLISH", "test")));
    }

    @Test
    @DisplayName("Hardening Invariant 3: Student IDOR isolation on assessment marks endpoint")
    void testAssessmentMarksStudentIdorBlocked() throws Exception {
        authenticate(student1User);

        // Student 1 can access their own record
        assertDoesNotThrow(() -> academicScopeService.checkStudentAccess(student1.getId()));

        // Student 1 cannot access Student 2's record
        assertThrows(AccessDeniedException.class, () -> academicScopeService.checkStudentAccess(student2.getId()));

        // Through Spring MVC endpoint, requesting another student's marks returns 403 Forbidden
        mockMvc.perform(get("/api/v1/assessment/marks/student")
                .param("studentId", student2.getId().toString())
                .param("courseId", course.getId().toString())
                .param("termId", term.getId().toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Hardening Invariant 4: SHA-256 transcript cryptographic hash generation and tamper detection")
    void testSha256TranscriptHashAndTamperDetection() {
        authenticate(adminUser);

        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setExamType(ExamType.END_SEMESTER);
        exam.setTitle("Final Exam Verification");
        exam.setExamDate(LocalDate.of(2026, 5, 20));
        exam.setStartTime(LocalTime.of(9, 0));
        exam.setEndTime(LocalTime.of(12, 0));
        exam.setMaxMarks(100.0);
        exam.setPassingMarks(40.0);
        exam.setWeightage(1.0);
        exam.setStatus(ExamStatus.PUBLISHED);
        exam = examRepo.save(exam);

        ExamResult result = new ExamResult();
        result.setExam(exam);
        result.setStudent(student1);
        result.setMarksObtained(88.0);
        result.setMaxMarks(100.0);
        result.setPercentage(88.0);
        result.setGrade("A");
        result.setGradePoint(9.0);
        result.setResultStatus(ResultStatus.PASS);
        result.setPublishedAt(Instant.now());
        result = examResultRepo.save(result);

        TranscriptVersionDTO version = transcriptVersioningService.generateOfficialTranscript(
                student1.getId(), adminUser, "Official Semester 1 Transcript"
        );

        assertNotNull(version);
        assertNotNull(version.sha256Hash());
        assertEquals(64, version.sha256Hash().length(), "SHA-256 hash must be exactly 64 hexadecimal characters");

        // Verify initial integrity passes
        boolean initialIntegrity = transcriptVersioningService.verifyTranscriptIntegrity(version.id());
        assertTrue(initialIntegrity, "Freshly issued transcript must pass cryptographic integrity check");

        // Public verification endpoint check
        var publicVerification = transcriptVersioningService.verifyTranscriptPublic(version.verificationCode());
        assertEquals("VERIFIED_VALID", publicVerification.verificationStatus());
        assertEquals(version.sha256Hash(), publicVerification.sha256Hash());

        // Tamper with marks in database
        result.setMarksObtained(99.0);
        result.setGrade("O");
        result.setGradePoint(10.0);
        examResultRepo.saveAndFlush(result);

        // Tamper detection must trigger!
        boolean tamperedIntegrity = transcriptVersioningService.verifyTranscriptIntegrity(version.id());
        assertFalse(tamperedIntegrity, "Cryptographic integrity check must fail when underlying exam results are altered!");
    }

    @Test
    @DisplayName("Hardening Invariant 5: Deterministic assessment calculation prevents missing-component grade inflation")
    void testCalculationEngineMissingComponentNotInflated() {
        AssessmentComponent comp1 = new AssessmentComponent();
        comp1.setName("Internal CIA");
        comp1.setComponentType(AssessmentComponent.ComponentType.INTERNAL);
        comp1.setWeightage(40.0);
        comp1.setMaxMarks(100.0);
        comp1.setPassingMarks(40.0);
        comp1.setDisplayOrder(1);
        comp1.setIsMandatory(true);

        AssessmentComponent comp2 = new AssessmentComponent();
        comp2.setName("End Sem Theory");
        comp2.setComponentType(AssessmentComponent.ComponentType.END_SEMESTER);
        comp2.setWeightage(60.0);
        comp2.setMaxMarks(100.0);
        comp2.setPassingMarks(40.0);
        comp2.setDisplayOrder(2);
        comp2.setIsMandatory(true);

        AssessmentScheme scheme = new AssessmentScheme();
        scheme.setName("Weighted Scheme 40-60");
        scheme.setCourse(course);
        scheme.setAcademicTerm(term);
        scheme.setTotalWeight(100.0);
        scheme.setStatus(AssessmentScheme.SchemeStatus.ACTIVE);
        scheme = schemeRepo.save(scheme);

        comp1.setScheme(scheme);
        comp1 = componentRepo.save(comp1);
        comp2.setScheme(scheme);
        comp2 = componentRepo.save(comp2);
        scheme.setComponents(List.of(comp1, comp2));

        // Student has only internal mark: 80 out of 100.
        // Internal weight is 40. End Sem (60%) is not yet attended / missing.
        StudentAssessmentMark mark1 = new StudentAssessmentMark();
        mark1.setComponent(comp1);
        mark1.setStudent(student1);
        mark1.setCourse(course);
        mark1.setAcademicTerm(term);
        mark1.setMarksObtained(80.0);
        mark1.setMaxMarks(100.0);
        mark1.setPercentage(80.0);
        mark1.setStatus(StudentAssessmentMark.AssessmentMarkStatus.SUBMITTED);
        mark1 = markRepo.save(mark1);

        Double calculated = calculationService.calculateCourseScore(scheme, List.of(mark1));
        assertNotNull(calculated);

        // Correct: 80% of 40% = 32.0% out of total scheme 100%.
        // Old buggy logic divided by 40% accounted weight = 80.0% (inflated!).
        assertEquals(32.0, calculated, 0.001, "Percentage must be 32.0% (32/100), not inflated to 80%!");
    }

    @Test
    @DisplayName("Hardening Invariant 6: Academic anomaly detection is idempotent across recalculations")
    void testAnomalyDetectorIdempotency() {
        authenticate(adminUser);

        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setExamType(ExamType.END_SEMESTER);
        exam.setTitle("Difficult Exam");
        exam.setExamDate(LocalDate.of(2026, 5, 20));
        exam.setStartTime(LocalTime.of(9, 0));
        exam.setEndTime(LocalTime.of(12, 0));
        exam.setMaxMarks(100.0);
        exam.setPassingMarks(40.0);
        exam.setWeightage(1.0);
        exam.setStatus(ExamStatus.CALCULATED);
        exam = examRepo.save(exam);

        // Create 10 students: 6 fail (60% failure rate -> triggers HIGH_FAILURE_RATE)
        for (int i = 1; i <= 10; i++) {
            Student s = new Student();
            s.setEnrollmentNo("EN-IDEMP-" + UUID.randomUUID().toString().substring(0, 5));
            s.setFirstName("Cohort");
            s.setLastName(String.valueOf(i));
            s.setEmail("cohort" + UUID.randomUUID().toString().substring(0, 4) + "@test.edu");
            s.setDepartment(dept);
            s.setSemester(1);
            s.setSection("A");
            s = studentRepo.save(s);

            ExamResult r = new ExamResult();
            r.setExam(exam);
            r.setStudent(s);
            r.setMaxMarks(100.0);
            if (i <= 6) {
                r.setMarksObtained(20.0);
                r.setPercentage(20.0);
                r.setGrade("F");
                r.setGradePoint(0.0);
                r.setResultStatus(ResultStatus.FAIL);
            } else {
                r.setMarksObtained(75.0);
                r.setPercentage(75.0);
                r.setGrade("B+");
                r.setGradePoint(8.0);
                r.setResultStatus(ResultStatus.PASS);
            }
            examResultRepo.save(r);
        }

        // Run anomaly detection pass 1
        anomalyDetector.detectAnomalies(exam);
        long countPass1 = anomalyRepo.count();
        assertTrue(countPass1 > 0, "Anomaly must be detected for >40% failure cohort");

        // Run anomaly detection pass 2 (recalculation)
        anomalyDetector.detectAnomalies(exam);
        long countPass2 = anomalyRepo.count();

        assertEquals(countPass1, countPass2, "Anomaly count must remain identical on subsequent calculations (idempotent)");
    }

    @Test
    @DisplayName("Hardening Invariant 7: Assessment scheme component uniqueness and single-active invariant")
    void testAssessmentSchemeDuplicateComponentNameAndSingleActiveInvariant() {
        authenticate(adminUser);

        // 1. Duplicate component name rejected
        AssessmentComponentDTO c1 = new AssessmentComponentDTO(
                null, null, "Midterm Exam",
                AssessmentComponent.ComponentType.MIDTERM, 50.0, 100.0, 40.0, 1, true
        );
        AssessmentComponentDTO c2 = new AssessmentComponentDTO(
                null, null, "Midterm Exam", // Duplicate name!
                AssessmentComponent.ComponentType.MIDTERM, 50.0, 100.0, 40.0, 2, true
        );
        AssessmentSchemeDTO dupRequest = new AssessmentSchemeDTO(
                null, "Duplicate Comp Scheme", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(c1, c2)
        );
        assertThrows(ValidationException.class, () -> assessmentSchemeService.createScheme(dupRequest));

        // 2. Single active scheme invariant: creating scheme B deactivates existing scheme A
        AssessmentComponentDTO v1Comp = new AssessmentComponentDTO(
                null, null, "Scheme A Component",
                AssessmentComponent.ComponentType.END_SEMESTER, 100.0, 100.0, 40.0, 1, true
        );
        AssessmentSchemeDTO schemeA = assessmentSchemeService.createScheme(new AssessmentSchemeDTO(
                null, "Active Scheme A", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(v1Comp)
        ));
        assertEquals(AssessmentScheme.SchemeStatus.ACTIVE, schemeA.status());

        AssessmentComponentDTO v2Comp = new AssessmentComponentDTO(
                null, null, "Scheme B Component",
                AssessmentComponent.ComponentType.END_SEMESTER, 100.0, 100.0, 40.0, 1, true
        );
        AssessmentSchemeDTO schemeB = assessmentSchemeService.createScheme(new AssessmentSchemeDTO(
                null, "Active Scheme B", course.getId(), course.getCode(), course.getName(),
                term.getId(), term.getTermName(), null, null, 100.0, AssessmentScheme.SchemeStatus.ACTIVE,
                List.of(v2Comp)
        ));
        assertEquals(AssessmentScheme.SchemeStatus.ACTIVE, schemeB.status());

        // Verify scheme A was deactivated
        AssessmentScheme fetchedA = schemeRepo.findById(schemeA.id()).orElseThrow();
        assertEquals(AssessmentScheme.SchemeStatus.INACTIVE, fetchedA.getStatus(), "Previous scheme must be transitioned to INACTIVE");
    }
}

