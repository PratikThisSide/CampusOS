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

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
public class AcademicProgressionTests {

    @Autowired private AcademicProgressionService progressionService;
    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private DepartmentRepository deptRepo;

    private Student student;
    private AcademicTerm term;
    private Course course1;
    private Course course2;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() ->
                deptRepo.save(new Department("CSE", "Computer Science", "CSE Dept")));

        term = new AcademicTerm();
        term.setTermName("Term Prog 1");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(2);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepo.save(term);

        student = new Student();
        student.setEnrollmentNo("EN-PROG-001");
        student.setFirstName("Rohan");
        student.setLastName("Sharma");
        student.setEmail("rohan.sharma.prog@campus.edu");
        student.setDepartment(dept);
        student.setSemester(2);
        student.setSection("A");
        student = studentRepo.save(student);

        course1 = courseRepo.findByCode("CS201").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS201");
            c.setName("Data Structures");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });

        course2 = courseRepo.findByCode("CS202").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS202");
            c.setName("Operating Systems");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });
    }

    @Test
    @DisplayName("Should evaluate student as ELIGIBLE when all courses passed and CGPA >= 5.0")
    void testEligibleProgression() {
        Exam exam1 = new Exam();
        exam1.setAcademicTerm(term);
        exam1.setCourse(course1);
        exam1.setExamType(ExamType.END_SEMESTER);
        exam1.setTitle("Final Exam CS201");
        exam1.setExamDate(LocalDate.of(2026, 5, 10));
        exam1.setStartTime(LocalTime.of(10, 0));
        exam1.setEndTime(LocalTime.of(13, 0));
        exam1.setMaxMarks(100.0);
        exam1.setPassingMarks(40.0);
        exam1.setWeightage(1.0);
        exam1.setStatus(ExamStatus.PUBLISHED);
        exam1 = examRepo.save(exam1);

        ExamResult res1 = new ExamResult();
        res1.setExam(exam1);
        res1.setStudent(student);
        res1.setMarksObtained(85.0);
        res1.setMaxMarks(100.0);
        res1.setPercentage(85.0);
        res1.setGrade("A+");
        res1.setGradePoint(9.0);
        res1.setResultStatus(ResultStatus.PASS);
        res1.setPublishedAt(Instant.now());
        resultRepo.save(res1);

        AcademicProgressionDTO prog = progressionService.evaluateAndPersistProgression(student.getId(), term.getId());
        assertNotNull(prog);
        assertEquals(AcademicProgression.ProgressionStatus.ELIGIBLE, prog.progressionStatus());
        assertEquals(0, prog.activeBacklogsCount());
        assertTrue(prog.cumulativeCgpa() >= 5.0);
    }

    @Test
    @DisplayName("Should evaluate student as CONDITIONALLY_ELIGIBLE when backlogs exist but <= 2")
    void testConditionallyEligibleProgression() {
        Exam examPass = new Exam();
        examPass.setAcademicTerm(term);
        examPass.setCourse(course1);
        examPass.setExamType(ExamType.END_SEMESTER);
        examPass.setTitle("CS201 Final");
        examPass.setExamDate(LocalDate.of(2026, 5, 10));
        examPass.setStartTime(LocalTime.of(10, 0));
        examPass.setEndTime(LocalTime.of(13, 0));
        examPass.setMaxMarks(100.0);
        examPass.setPassingMarks(40.0);
        examPass.setWeightage(1.0);
        examPass.setStatus(ExamStatus.PUBLISHED);
        examPass = examRepo.save(examPass);

        ExamResult resPass = new ExamResult();
        resPass.setExam(examPass);
        resPass.setStudent(student);
        resPass.setMarksObtained(95.0);
        resPass.setMaxMarks(100.0);
        resPass.setPercentage(95.0);
        resPass.setGrade("O");
        resPass.setGradePoint(10.0);
        resPass.setResultStatus(ResultStatus.PASS);
        resPass.setPublishedAt(Instant.now());
        resultRepo.save(resPass);

        Exam examFail = new Exam();
        examFail.setAcademicTerm(term);
        examFail.setCourse(course2);
        examFail.setExamType(ExamType.END_SEMESTER);
        examFail.setTitle("CS202 Final");
        examFail.setExamDate(LocalDate.of(2026, 5, 15));
        examFail.setStartTime(LocalTime.of(10, 0));
        examFail.setEndTime(LocalTime.of(13, 0));
        examFail.setMaxMarks(100.0);
        examFail.setPassingMarks(40.0);
        examFail.setWeightage(1.0);
        examFail.setStatus(ExamStatus.PUBLISHED);
        examFail = examRepo.save(examFail);

        ExamResult resFail = new ExamResult();
        resFail.setExam(examFail);
        resFail.setStudent(student);
        resFail.setMarksObtained(25.0);
        resFail.setMaxMarks(100.0);
        resFail.setPercentage(25.0);
        resFail.setGrade("F");
        resFail.setGradePoint(0.0);
        resFail.setResultStatus(ResultStatus.FAIL);
        resFail.setPublishedAt(Instant.now());
        resultRepo.save(resFail);

        AcademicProgressionDTO prog = progressionService.evaluateAndPersistProgression(student.getId(), term.getId());
        assertNotNull(prog);
        assertEquals(AcademicProgression.ProgressionStatus.CONDITIONALLY_ELIGIBLE, prog.progressionStatus());
        assertEquals(1, prog.activeBacklogsCount());
    }
}

