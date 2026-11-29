package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class GradingAndGpaCalculationTests {

    @Autowired private GradingService gradingService;
    @Autowired private GpaCalculationService gpaService;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private StudentSemesterGpaRepository gpaRepo;

    private Student testStudent;
    private AcademicTerm term1;
    private Course course1;
    private Course course2;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        testStudent = new Student();
        testStudent.setEnrollmentNo("TEST-EXAM-001");
        testStudent.setFirstName("Arjun");
        testStudent.setLastName("Sharma");
        testStudent.setEmail("arjun.exam@campus.edu");
        testStudent.setDepartment(dept);
        testStudent.setSemester(3);
        testStudent.setSection("A");
        testStudent = studentRepo.save(testStudent);

        term1 = new AcademicTerm();
        term1.setTermName("Spring 2026");
        term1.setAcademicYear("2025-2026");
        term1.setSemesterNumber(1);
        term1.setStartDate(LocalDate.of(2026, 1, 15));
        term1.setEndDate(LocalDate.of(2026, 5, 30));
        term1.setActive(true);
        term1 = termRepo.save(term1);

        course1 = new Course();
        course1.setCode("CS301-TEST");
        course1.setName("Operating Systems");
        course1.setDepartment(dept);
        course1.setCredits(4);
        course1 = courseRepo.save(course1);

        course2 = new Course();
        course2.setCode("CS302-TEST");
        course2.setName("Database Systems");
        course2.setDepartment(dept);
        course2.setCredits(3);
        course2 = courseRepo.save(course2);
    }

    @Test
    @DisplayName("GradingService: Correct percentage calculation and letter grade mapping")
    void testGradingResolution() {
        assertEquals(85.0, gradingService.calculatePercentage(85.0, 100.0));
        assertEquals(94.5, gradingService.calculatePercentage(189.0, 200.0));

        GradingPolicy oPolicy = gradingService.resolveGradingPolicy(95.0, ResultStatus.PASS);
        assertEquals("O", oPolicy.getGrade());
        assertEquals(10.0, oPolicy.getGradePoint());
        assertTrue(oPolicy.getIsPassing());

        GradingPolicy aPlusPolicy = gradingService.resolveGradingPolicy(82.0, ResultStatus.PASS);
        assertEquals("A+", aPlusPolicy.getGrade());
        assertEquals(9.0, aPlusPolicy.getGradePoint());

        GradingPolicy failPolicy = gradingService.resolveGradingPolicy(34.0, ResultStatus.FAIL);
        assertEquals("F", failPolicy.getGrade());
        assertEquals(0.0, failPolicy.getGradePoint());
        assertFalse(failPolicy.getIsPassing());

        GradingPolicy absPolicy = gradingService.resolveGradingPolicy(0.0, ResultStatus.ABSENT);
        assertEquals("AB", absPolicy.getGrade());
        assertFalse(absPolicy.getIsPassing());
    }

    @Test
    @DisplayName("GpaCalculationService: Credit-weighted SGPA and CGPA computation")
    void testCreditWeightedSgpaAndCgpa() {
        // Create Exam 1 (Course 1, 4 credits, Grade A+ = 9.0)
        Exam exam1 = new Exam();
        exam1.setAcademicTerm(term1);
        exam1.setCourse(course1);
        exam1.setExamType(ExamType.END_SEMESTER);
        exam1.setTitle("CS301 Final");
        exam1.setExamDate(LocalDate.of(2026, 5, 20));
        exam1.setStartTime(LocalTime.of(10, 0));
        exam1.setEndTime(LocalTime.of(13, 0));
        exam1.setMaxMarks(100.0);
        exam1.setPassingMarks(40.0);
        exam1.setStatus(ExamStatus.PUBLISHED);
        exam1 = examRepo.save(exam1);

        ExamResult res1 = new ExamResult();
        res1.setExam(exam1);
        res1.setStudent(testStudent);
        res1.setMarksObtained(85.0);
        res1.setMaxMarks(100.0);
        res1.setPercentage(85.0);
        res1.setGrade("A+");
        res1.setGradePoint(9.0);
        res1.setResultStatus(ResultStatus.PASS);
        res1.setPublishedAt(Instant.now());
        resultRepo.save(res1);

        // Create Exam 2 (Course 2, 3 credits, Grade A = 8.0)
        Exam exam2 = new Exam();
        exam2.setAcademicTerm(term1);
        exam2.setCourse(course2);
        exam2.setExamType(ExamType.END_SEMESTER);
        exam2.setTitle("CS302 Final");
        exam2.setExamDate(LocalDate.of(2026, 5, 22));
        exam2.setStartTime(LocalTime.of(10, 0));
        exam2.setEndTime(LocalTime.of(13, 0));
        exam2.setMaxMarks(100.0);
        exam2.setPassingMarks(40.0);
        exam2.setStatus(ExamStatus.PUBLISHED);
        exam2 = examRepo.save(exam2);

        ExamResult res2 = new ExamResult();
        res2.setExam(exam2);
        res2.setStudent(testStudent);
        res2.setMarksObtained(75.0);
        res2.setMaxMarks(100.0);
        res2.setPercentage(75.0);
        res2.setGrade("A");
        res2.setGradePoint(8.0);
        res2.setResultStatus(ResultStatus.PASS);
        res2.setPublishedAt(Instant.now());
        resultRepo.save(res2);

        // Expected SGPA = ((4 * 9.0) + (3 * 8.0)) / (4 + 3) = (36 + 24) / 7 = 60 / 7 = 8.57
        StudentSemesterGpa snapshot = gpaService.calculateAndSaveStudentTermGpa(testStudent.getId(), term1.getId());

        assertNotNull(snapshot);
        assertEquals(7, snapshot.getTotalCredits());
        assertEquals(7, snapshot.getEarnedCredits());
        assertEquals(8.57, snapshot.getSgpa());
        assertEquals(8.57, snapshot.getCgpa());
        assertEquals(2, snapshot.getTotalCourses());
        assertEquals(2, snapshot.getPassedCourses());
        assertEquals(0, snapshot.getFailedCourses());
        assertEquals(AcademicStanding.GOOD, snapshot.getStanding());

        // Verify Student entity updated
        Student updatedStudent = studentRepo.findById(testStudent.getId()).orElseThrow();
        assertEquals(8.57, updatedStudent.getCurrentSemesterGpa());
        assertEquals(8.57, updatedStudent.getCumulativeGpa());
    }

    @Test
    @DisplayName("GpaCalculationService: Correct standing classification for failing/probation students")
    void testStandingClassification() {
        assertEquals(AcademicStanding.EXEMPLARY, gpaService.determineStanding(9.2, 0));
        assertEquals(AcademicStanding.GOOD, gpaService.determineStanding(7.5, 0));
        assertEquals(AcademicStanding.SATISFACTORY, gpaService.determineStanding(5.8, 0));
        assertEquals(AcademicStanding.ACADEMIC_PROBATION, gpaService.determineStanding(4.5, 0));
        assertEquals(AcademicStanding.ACADEMIC_PROBATION, gpaService.determineStanding(6.5, 1));
        assertEquals(AcademicStanding.CRITICAL_RISK, gpaService.determineStanding(3.5, 0));
        assertEquals(AcademicStanding.CRITICAL_RISK, gpaService.determineStanding(7.0, 3));
    }
}

