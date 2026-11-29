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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
public class AcademicAnomalyAndAiTests {

    @Autowired private AcademicAnomalyDetector anomalyDetector;
    @Autowired private AcademicPerformanceAiService performanceAiService;
    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private DepartmentRepository deptRepo;

    private AcademicTerm term;
    private Course course;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() ->
                deptRepo.save(new Department("CSE", "Computer Science", "CSE Dept")));

        term = new AcademicTerm();
        term.setTermName("Term Anomaly");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepo.save(term);

        course = courseRepo.findByCode("CS101").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS101");
            c.setName("Intro to CS");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });
    }

    @Test
    @DisplayName("Should detect HIGH_FAILURE_RATE anomaly when >40% students fail")
    void testHighFailureRateDetection() {
        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setExamType(ExamType.END_SEMESTER);
        exam.setTitle("Hard CS101 Exam");
        exam.setExamDate(LocalDate.of(2026, 5, 10));
        exam.setStartTime(LocalTime.of(10, 0));
        exam.setEndTime(LocalTime.of(13, 0));
        exam.setMaxMarks(100.0);
        exam.setPassingMarks(40.0);
        exam.setWeightage(1.0);
        exam.setStatus(ExamStatus.COMPLETED);
        exam = examRepo.save(exam);

        Department dept = course.getDepartment();

        // Seed 10 students: 6 fail, 4 pass (60% failure rate)
        for (int i = 1; i <= 10; i++) {
            Student s = new Student();
            s.setEnrollmentNo("EN-FAIL-" + i);
            s.setFirstName("Student");
            s.setLastName(String.valueOf(i));
            s.setEmail("student.fail." + i + "@campus.edu");
            s.setDepartment(dept);
            s.setSemester(1);
            s.setSection("A");
            s = studentRepo.save(s);

            ExamResult res = new ExamResult();
            res.setExam(exam);
            res.setStudent(s);
            if (i <= 6) {
                res.setMarksObtained(28.0);
                res.setMaxMarks(100.0);
                res.setPercentage(28.0);
                res.setGrade("F");
                res.setGradePoint(0.0);
                res.setResultStatus(ResultStatus.FAIL);
            } else {
                res.setMarksObtained(75.0);
                res.setMaxMarks(100.0);
                res.setPercentage(75.0);
                res.setGrade("A");
                res.setGradePoint(8.0);
                res.setResultStatus(ResultStatus.PASS);
            }
            resultRepo.save(res);
        }

        List<AcademicAnomaly> anomalies = anomalyDetector.detectAnomalies(exam);
        assertFalse(anomalies.isEmpty());
        assertTrue(anomalies.stream().anyMatch(a -> "HIGH_FAILURE_RATE".equals(a.getAnomalyType())));
        AcademicAnomaly anomaly = anomalies.stream().filter(a -> "HIGH_FAILURE_RATE".equals(a.getAnomalyType())).findFirst().get();
        assertEquals("ADMINISTRATIVE_REVIEW", anomaly.getAiRecommendation());
    }

    @Test
    @DisplayName("Should generate structured performance insights with deterministic fallback when AI is offline")
    void testPerformanceInsightFallback() {
        AcademicPerformanceAiService.StudentAcademicInsightDTO insight =
                performanceAiService.analyzeStudentPerformance(4, 4.8, 5.1, 2, 60, "WATCH");

        assertNotNull(insight);
        assertNotNull(insight.performanceLevel());
        assertFalse(insight.factors().isEmpty());
        assertFalse(insight.recommendations().isEmpty());
        assertTrue(insight.confidence() >= 0.8);
        assertNotNull(insight.summary());
    }
}

