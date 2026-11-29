package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthoritativeCgpaEngineTests {

    @Autowired private AcademicResultCalculationService calculationService;
    @Autowired private GpaSimulationService simulationService;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private StudentSemesterGpaRepository gpaRepo;
    @Autowired private EnrollmentRepository enrollmentRepo;

    private Student student;
    private AcademicTerm term1;
    private AcademicTerm term2;
    private Course course1; // 4 credits
    private Course course2; // 3 credits
    private Exam exam1;
    private Exam exam2;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        student = new Student();
        student.setEnrollmentNo("TEST-CGPA-001");
        student.setFirstName("Rohan");
        student.setLastName("Verma");
        student.setEmail("rohan.cgpa@campus.edu");
        student.setDepartment(dept);
        student.setSemester(3);
        student.setSection("A");
        student.setCumulativeGpa(7.0);
        student.setAttendancePercentage(80.0);
        student = studentRepo.save(student);

        term1 = new AcademicTerm();
        term1.setTermName("Term 1");
        term1.setAcademicYear("2024-2025");
        term1.setSemesterNumber(1);
        term1.setStartDate(LocalDate.of(2025, 1, 1));
        term1.setEndDate(LocalDate.of(2025, 5, 30));
        term1.setActive(false);
        term1 = termRepo.save(term1);

        term2 = new AcademicTerm();
        term2.setTermName("Term 2");
        term2.setAcademicYear("2024-2025");
        term2.setSemesterNumber(2);
        term2.setStartDate(LocalDate.of(2025, 7, 1));
        term2.setEndDate(LocalDate.of(2025, 12, 30));
        term2.setActive(true);
        term2 = termRepo.save(term2);

        course1 = new Course();
        course1.setCode("CS301-TEST");
        course1.setName("Data Structures");
        course1.setCredits(4);
        course1.setSemesterOffered(3);
        course1.setDepartment(dept);
        course1 = courseRepo.save(course1);

        course2 = new Course();
        course2.setCode("CS302-TEST");
        course2.setName("Database Systems");
        course2.setCredits(3);
        course2.setSemesterOffered(3);
        course2.setDepartment(dept);
        course2 = courseRepo.save(course2);

        Enrollment enrollment1 = new Enrollment();
        enrollment1.setStudent(student);
        enrollment1.setCourse(course1);
        enrollment1.setAcademicTerm(term2);
        enrollmentRepo.save(enrollment1);

        Enrollment enrollment2 = new Enrollment();
        enrollment2.setStudent(student);
        enrollment2.setCourse(course2);
        enrollment2.setAcademicTerm(term2);
        enrollmentRepo.save(enrollment2);

        exam1 = new Exam();
        exam1.setTitle("DS EndSem");
        exam1.setCourse(course1);
        exam1.setAcademicTerm(term1);
        exam1.setExamDate(LocalDate.of(2025, 5, 10));
        exam1.setStartTime(LocalTime.of(10, 0));
        exam1.setEndTime(LocalTime.of(13, 0));
        exam1.setExamType(ExamType.END_SEMESTER);
        exam1 = examRepo.save(exam1);

        exam2 = new Exam();
        exam2.setTitle("DBMS EndSem");
        exam2.setCourse(course2);
        exam2.setAcademicTerm(term1);
        exam2.setExamDate(LocalDate.of(2025, 5, 15));
        exam2.setStartTime(LocalTime.of(10, 0));
        exam2.setEndTime(LocalTime.of(13, 0));
        exam2.setExamType(ExamType.END_SEMESTER);
        exam2 = examRepo.save(exam2);
    }

    @Test
    @DisplayName("Exact SGPA calculation with BigDecimal precision (no floating point drift)")
    void testExactSgpaCalculation() {
        // Course 1: 4 credits, Grade A (9.0 pts) -> 36.0 credit points
        // Course 2: 3 credits, Grade B+ (7.0 pts) -> 21.0 credit points
        // Total points = 57.0, Total credits = 7 -> SGPA = 57.0 / 7 = 8.142857... -> 8.14
        ExamResult r1 = new ExamResult();
        r1.setExam(exam1);
        r1.setStudent(student);
        r1.setMarksObtained(85.0);
        r1.setMaxMarks(100.0);
        r1.setGrade("A");
        r1.setGradePoint(9.0);
        r1.setResultStatus(ResultStatus.PASS);
        r1.setEffectiveForCgpa(true);
        r1.setAttemptNumber(1);
        r1.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r1);

        ExamResult r2 = new ExamResult();
        r2.setExam(exam2);
        r2.setStudent(student);
        r2.setMarksObtained(72.0);
        r2.setMaxMarks(100.0);
        r2.setGrade("B+");
        r2.setGradePoint(7.0);
        r2.setResultStatus(ResultStatus.PASS);
        r2.setEffectiveForCgpa(true);
        r2.setAttemptNumber(1);
        r2.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r2);

        BigDecimal sgpa = calculationService.calculateSgpaExact(student.getId(), term1.getId());
        assertEquals(new BigDecimal("8.14"), sgpa);
    }

    @Test
    @DisplayName("Multi-Attempt Tracking: Backlog attempt F superseded by cleared attempt B+ (flagged CA#)")
    void testBacklogClearedSupersedesFailure() {
        // Attempt 1 in Term 1: Failed F (0.0 pts)
        ExamResult r1 = new ExamResult();
        r1.setExam(exam1);
        r1.setStudent(student);
        r1.setMarksObtained(32.0);
        r1.setMaxMarks(100.0);
        r1.setGrade("F");
        r1.setGradePoint(0.0);
        r1.setResultStatus(ResultStatus.FAIL);
        r1.setAttemptNumber(1);
        r1.setAttemptType("REGULAR");
        r1.setEffectiveForCgpa(true);
        r1.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r1);

        // Attempt 2 in Term 2: Re-exam cleared with B+ (7.0 pts, CA#)
        Exam reExam = new Exam();
        reExam.setTitle("DS Re-appear");
        reExam.setCourse(course1);
        reExam.setAcademicTerm(term2);
        reExam.setExamDate(LocalDate.of(2025, 8, 10));
        reExam.setStartTime(LocalTime.of(10, 0));
        reExam.setEndTime(LocalTime.of(13, 0));
        reExam.setExamType(ExamType.END_SEMESTER);
        reExam = examRepo.save(reExam);

        ExamResult r2 = new ExamResult();
        r2.setExam(reExam);
        r2.setStudent(student);
        r2.setMarksObtained(74.0);
        r2.setMaxMarks(100.0);
        r2.setGrade("B+");
        r2.setGradePoint(7.0);
        r2.setResultStatus(ResultStatus.PASS);
        r2.setAttemptNumber(2);
        r2.setAttemptType("BACKLOG_CLEARANCE");
        r2.setAttemptFlag("CA#");
        r2.setIsClearedBacklog(true);
        r2.setEffectiveForCgpa(true);
        r2.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r2);

        // Authoritative totals must only take the cleared attempt for CGPA
        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(student.getId());
        assertEquals(new BigDecimal("7.00"), totals.cgpa());
        assertEquals(4, totals.completedCredits());
        assertEquals(0, totals.activeBacklogsCount());
        assertEquals(1, totals.clearedBacklogsCount());
    }

    @Test
    @DisplayName("Grade Improvement Attempt: Higher grade point supersedes lower grade point (flagged CA$)")
    void testGradeImprovementSupersedesLowerGrade() {
        // Attempt 1: B (6.0 pts)
        ExamResult r1 = new ExamResult();
        r1.setExam(exam1);
        r1.setStudent(student);
        r1.setMarksObtained(65.0);
        r1.setMaxMarks(100.0);
        r1.setGrade("B");
        r1.setGradePoint(6.0);
        r1.setResultStatus(ResultStatus.PASS);
        r1.setAttemptNumber(1);
        r1.setEffectiveForCgpa(true);
        r1.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r1);

        // Attempt 2: Improved to A+ (10.0 pts, CA$)
        Exam impExam = new Exam();
        impExam.setTitle("DS Improvement");
        impExam.setCourse(course1);
        impExam.setAcademicTerm(term2);
        impExam.setExamDate(LocalDate.of(2025, 8, 12));
        impExam.setStartTime(LocalTime.of(10, 0));
        impExam.setEndTime(LocalTime.of(13, 0));
        impExam.setExamType(ExamType.END_SEMESTER);
        impExam = examRepo.save(impExam);

        ExamResult r2 = new ExamResult();
        r2.setExam(impExam);
        r2.setStudent(student);
        r2.setMarksObtained(95.0);
        r2.setMaxMarks(100.0);
        r2.setGrade("A+");
        r2.setGradePoint(10.0);
        r2.setResultStatus(ResultStatus.PASS);
        r2.setAttemptNumber(2);
        r2.setAttemptType("GRADE_IMPROVEMENT");
        r2.setAttemptFlag("CA$");
        r2.setIsGradeImprovement(true);
        r2.setEffectiveForCgpa(true);
        r2.setPublishedAt(java.time.Instant.now());
        resultRepo.save(r2);

        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(student.getId());
        assertEquals(new BigDecimal("10.00"), totals.cgpa());
        assertEquals(4, totals.completedCredits());
        assertEquals(1, totals.improvementAttemptsCount());
    }

    @Test
    @DisplayName("Ephemeral GPA Simulation: Zero database mutation guaranteed")
    void testGpaSimulationZeroMutation() {
        long initialResultCount = resultRepo.count();
        long initialGpaCount = gpaRepo.count();

        GpaSimulationDTO.GpaSimulationRequest request = new GpaSimulationDTO.GpaSimulationRequest(
                List.of(
                        new GpaSimulationDTO.CourseSimulationItem("CS301-TEST", 88.0),
                        new GpaSimulationDTO.CourseSimulationItem("CS302-TEST", 75.0)
                )
        );

        GpaSimulationDTO.GpaSimulationResponse response = simulationService.simulateSemesterGpa(student.getId(), request);

        assertNotNull(response);
        assertNotNull(response.projectedSgpa());
        assertNotNull(response.projectedCgpa());
        assertEquals(2, response.subjectBreakdown().size());
        assertEquals(7, response.projectedSemesterCredits());

        // ZERO DB MUTATION GUARANTEE
        assertEquals(initialResultCount, resultRepo.count(), "Result repository must NOT be modified by simulation");
        assertEquals(initialGpaCount, gpaRepo.count(), "GPA repository must NOT be modified by simulation");
    }

    @Test
    @DisplayName("Simulation options use active enrollments and official course credits")
    void testSimulationOptionsUseActiveEnrollments() {
        List<GpaSimulationDTO.CourseSimulationOption> options = simulationService.getActiveCourseOptions(student.getId());

        assertEquals(2, options.size());
        assertEquals("CS301-TEST", options.get(0).courseCode());
        assertEquals(4, options.get(0).officialCredits());
        assertEquals("CS302-TEST", options.get(1).courseCode());
        assertEquals(3, options.get(1).officialCredits());
    }

    @Test
    @DisplayName("GPA simulation requires a score for every active course")
    void testGpaSimulationRequiresEveryActiveCourse() {
        GpaSimulationDTO.GpaSimulationRequest request = new GpaSimulationDTO.GpaSimulationRequest(
                List.of(new GpaSimulationDTO.CourseSimulationItem("CS301-TEST", 88.0))
        );

        assertThrows(IllegalArgumentException.class,
                () -> simulationService.simulateSemesterGpa(student.getId(), request));
    }

    @Test
    @DisplayName("GPA simulation rejects courses that are not enrolled by the student")
    void testGpaSimulationRejectsUnenrolledCourse() {
        GpaSimulationDTO.GpaSimulationRequest request = new GpaSimulationDTO.GpaSimulationRequest(
                List.of(new GpaSimulationDTO.CourseSimulationItem("CS999-UNENROLLED", 88.0))
        );

        assertThrows(IllegalArgumentException.class,
                () -> simulationService.simulateSemesterGpa(student.getId(), request));
    }
}

