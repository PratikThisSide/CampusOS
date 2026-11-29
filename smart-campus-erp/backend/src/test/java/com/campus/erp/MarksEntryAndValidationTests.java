package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
import com.campus.erp.common.ValidationException;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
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
@WithMockUser(username = "admin", roles = {"ADMIN", "HOD", "FACULTY"})
public class MarksEntryAndValidationTests {

    @Autowired private MarksEntryService marksEntryService;
    @Autowired private ExamService examService;
    @Autowired private ExamResultAuditRepository auditRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private UserRepository userRepo;

    private ExamDTO exam;
    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        userRepo.findByUsername("admin").orElseGet(() -> userRepo.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Term 1");
        term.setAcademicYear("2025-2026");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 6, 1));
        term.setActive(true);
        term = termRepo.save(term);

        Course course = new Course();
        course.setCode("CS401-M");
        course.setName("Machine Learning");
        course.setDepartment(dept);
        course.setCredits(4);
        course = courseRepo.save(course);

        student1 = new Student();
        student1.setEnrollmentNo("STU-M-001");
        student1.setFirstName("Rohan");
        student1.setLastName("Verma");
        student1.setEmail("rohan.m@campus.edu");
        student1.setDepartment(dept);
        student1.setSemester(5);
        student1.setSection("A");
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("STU-M-002");
        student2.setFirstName("Neha");
        student2.setLastName("Singh");
        student2.setEmail("neha.m@campus.edu");
        student2.setDepartment(dept);
        student2.setSemester(5);
        student2.setSection("A");
        student2 = studentRepo.save(student2);

        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.MIDTERM);
        req.setTitle("ML Midterm Exam");
        req.setExamDate(LocalDate.of(2026, 3, 10));
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));
        req.setMaxMarks(100.0);
        req.setPassingMarks(40.0);
        exam = examService.createExam(req);

        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.SCHEDULED));
        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_OPEN));

        BatchRegisterRequest regReq = new BatchRegisterRequest();
        regReq.setStudentIds(List.of(student1.getId(), student2.getId()));
        examService.registerStudents(exam.getId(), regReq);

        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_CLOSED));
        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.ONGOING));
    }

    @Test
    @DisplayName("MarksEntryService: Fetch grid and batch save marks with auto grade and percentage")
    void testBatchMarksEntryAndGrades() {
        List<MarksEntryRowDTO> grid = marksEntryService.getMarksGrid(exam.getId());
        assertEquals(2, grid.size());

        MarksEntryRowDTO row1 = new MarksEntryRowDTO(student1.getId(), 88.0, ResultStatus.PASS);
        MarksEntryRowDTO row2 = new MarksEntryRowDTO(student2.getId(), 35.0, ResultStatus.PASS); // 35 < 40 -> FAIL

        BatchMarksEntryRequest batchReq = new BatchMarksEntryRequest(List.of(row1, row2));
        List<ExamResultDTO> results = marksEntryService.submitBatchMarks(exam.getId(), batchReq);

        assertEquals(2, results.size());

        ExamResultDTO r1 = results.stream().filter(r -> r.getStudentId().equals(student1.getId())).findFirst().orElseThrow();
        assertEquals(88.0, r1.getMarksObtained());
        assertEquals(88.0, r1.getPercentage());
        assertEquals("A+", r1.getGrade());
        assertEquals(9.0, r1.getGradePoint());
        assertEquals(ResultStatus.PASS, r1.getResultStatus());

        ExamResultDTO r2 = results.stream().filter(r -> r.getStudentId().equals(student2.getId())).findFirst().orElseThrow();
        assertEquals(35.0, r2.getMarksObtained());
        assertEquals("F", r2.getGrade());
        assertEquals(0.0, r2.getGradePoint());
        assertEquals(ResultStatus.FAIL, r2.getResultStatus());
    }

    @Test
    @DisplayName("MarksEntryService: Reject negative marks or marks exceeding maxMarks")
    void testMarksValidationBoundaryRejections() {
        MarksEntryRowDTO invalidHigh = new MarksEntryRowDTO(student1.getId(), 105.0, ResultStatus.PASS);
        assertThrows(IllegalArgumentException.class, () ->
                marksEntryService.submitBatchMarks(exam.getId(), new BatchMarksEntryRequest(List.of(invalidHigh))));

        MarksEntryRowDTO invalidNegative = new MarksEntryRowDTO(student1.getId(), -5.0, ResultStatus.PASS);
        assertThrows(IllegalArgumentException.class, () ->
                marksEntryService.submitBatchMarks(exam.getId(), new BatchMarksEntryRequest(List.of(invalidNegative))));
    }

    @Test
    @DisplayName("MarksEntryService: Reject a student who is not registered for the exam")
    void testCannotCreateResultForUnregisteredStudent() {
        Student unregistered = new Student();
        unregistered.setEnrollmentNo("STU-M-UNREGISTERED");
        unregistered.setFirstName("Test");
        unregistered.setLastName("Only");
        unregistered.setEmail("unregistered@test.local");
        unregistered.setDepartment(student1.getDepartment());
        unregistered.setSemester(5);
        unregistered.setSection("A");
        unregistered = studentRepo.save(unregistered);

        MarksEntryRowDTO row = new MarksEntryRowDTO(unregistered.getId(), 75.0, ResultStatus.PASS);
        Student finalUnregistered = unregistered;
        assertThrows(ValidationException.class, () -> marksEntryService.submitBatchMarks(
                exam.getId(), new BatchMarksEntryRequest(List.of(
                        new MarksEntryRowDTO(finalUnregistered.getId(), row.getMarksObtained(), row.getResultStatus())))));
    }

    @Test
    @DisplayName("MarksEntryService: Audit trail logged when marks modified")
    void testAuditTrailOnMarksUpdate() {
        // Initial submission
        MarksEntryRowDTO row1 = new MarksEntryRowDTO(student1.getId(), 80.0, ResultStatus.PASS);
        marksEntryService.submitBatchMarks(exam.getId(), new BatchMarksEntryRequest(List.of(row1)));

        // Update marks with reason
        MarksEntryRowDTO row1Update = new MarksEntryRowDTO(student1.getId(), 92.0, ResultStatus.PASS);
        BatchMarksEntryRequest updateReq = new BatchMarksEntryRequest(List.of(row1Update));
        updateReq.setAuditReason("Revaluation recalculation (+12 marks)");
        marksEntryService.submitBatchMarks(exam.getId(), updateReq);

        List<ExamResultAudit> audits = auditRepo.findByExamIdOrderByCreatedAtDesc(exam.getId());
        assertFalse(audits.isEmpty());
        ExamResultAudit audit = audits.get(0);
        assertEquals("MARKS_UPDATED", audit.getAction());
        assertEquals(80.0, audit.getOldMarks());
        assertEquals(92.0, audit.getNewMarks());
        assertEquals("A+", audit.getOldGrade());
        assertEquals("O", audit.getNewGrade());
        assertEquals("Revaluation recalculation (+12 marks)", audit.getReason());
    }
}

