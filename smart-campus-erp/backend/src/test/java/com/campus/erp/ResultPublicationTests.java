package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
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
@WithMockUser(username = "admin", roles = {"ADMIN", "HOD", "PRINCIPAL"})
public class ResultPublicationTests {

    @Autowired private ExamService examService;
    @Autowired private MarksEntryService marksEntryService;
    @Autowired private ResultPublicationService publicationService;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private StudentSemesterGpaRepository gpaRepo;
    @Autowired private UserRepository userRepo;

    private ExamDTO exam;
    private Student student;
    private AcademicTerm term;

    @BeforeEach
    void setUp() {
        userRepo.findByUsername("admin").orElseGet(() -> userRepo.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        term = new AcademicTerm();
        term.setTermName("Spring 2026");
        term.setAcademicYear("2025-2026");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 15));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepo.save(term);

        Course course = new Course();
        course.setCode("CS501-P");
        course.setName("Cloud Computing");
        course.setDepartment(dept);
        course.setCredits(4);
        course = courseRepo.save(course);

        student = new Student();
        student.setEnrollmentNo("STU-PUB-001");
        student.setFirstName("Vikram");
        student.setLastName("Aditya");
        student.setEmail("vikram.pub@campus.edu");
        student.setDepartment(dept);
        student.setSemester(6);
        student.setSection("A");
        student = studentRepo.save(student);

        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.END_SEMESTER);
        req.setTitle("Cloud Computing Final");
        req.setExamDate(LocalDate.of(2026, 5, 25));
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(13, 0));
        req.setMaxMarks(100.0);
        req.setPassingMarks(40.0);
        exam = examService.createExam(req);

        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.SCHEDULED));
        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_OPEN));

        BatchRegisterRequest regReq = new BatchRegisterRequest();
        regReq.setStudentIds(List.of(student.getId()));
        examService.registerStudents(exam.getId(), regReq);

        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_CLOSED));
        examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.ONGOING));

        MarksEntryRowDTO row = new MarksEntryRowDTO(student.getId(), 85.0, ResultStatus.PASS);
        marksEntryService.submitBatchMarks(exam.getId(), new BatchMarksEntryRequest(List.of(row)));
    }

    @Test
    @DisplayName("ResultPublicationService: Process results and publish locks with SGPA recalculation")
    void testProcessAndPublishResults() {
        ExamDTO processed = publicationService.processResults(exam.getId());
        assertEquals(ExamStatus.RESULT_PROCESSING, processed.getStatus());

        ExamDTO published = publicationService.publishResults(exam.getId());
        assertEquals(ExamStatus.PUBLISHED, published.getStatus());

        // Verify SGPA calculated and snapshot created
        var gpaOpt = gpaRepo.findByStudentIdAndAcademicTermId(student.getId(), term.getId());
        assertTrue(gpaOpt.isPresent());
        StudentSemesterGpa gpa = gpaOpt.get();
        assertEquals(9.0, gpa.getSgpa()); // 85% -> A+ -> 9.0
        assertEquals(4, gpa.getEarnedCredits());
        assertEquals(AcademicStanding.EXEMPLARY, gpa.getStanding());

        // Verify student transcript
        StudentTranscriptDTO transcript = publicationService.getStudentTranscript(student.getId());
        assertNotNull(transcript);
        assertEquals("Vikram Aditya", transcript.getStudentName());
        assertEquals(9.0, transcript.getCumulativeGpa());
        assertEquals(1, transcript.getSemesters().size());
        assertEquals("CS501-P", transcript.getSemesters().get(0).getCourseResults().get(0).getCourseCode());
        assertFalse(transcript.getAiPerformanceInsights().isEmpty());
    }
}

