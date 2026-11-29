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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
public class TranscriptVersioningAndVerificationTests {

    @Autowired private TranscriptVersioningService transcriptService;
    @Autowired private StudentRepository studentRepo;
    @Autowired private ExamRepository examRepo;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private DepartmentRepository deptRepo;

    private Student student;
    private AcademicTerm term;
    private Course course;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() ->
                deptRepo.save(new Department("CSE", "Computer Science", "CSE Dept")));

        term = new AcademicTerm();
        term.setTermName("Term Trans 1");
        term.setAcademicYear("2026-2027");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepo.save(term);

        student = new Student();
        student.setEnrollmentNo("EN-TRANS-001");
        student.setFirstName("Priya");
        student.setLastName("Iyer");
        student.setEmail("priya.iyer.trans@campus.edu");
        student.setDepartment(dept);
        student.setSemester(1);
        student.setSection("A");
        student = studentRepo.save(student);

        course = courseRepo.findByCode("CS101").orElseGet(() -> {
            Course c = new Course();
            c.setCode("CS101");
            c.setName("Intro to CS");
            c.setCredits(4);
            c.setDepartment(dept);
            return courseRepo.save(c);
        });

        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setExamType(ExamType.END_SEMESTER);
        exam.setTitle("CS101 Exam");
        exam.setExamDate(LocalDate.of(2026, 5, 10));
        exam.setStartTime(LocalTime.of(10, 0));
        exam.setEndTime(LocalTime.of(13, 0));
        exam.setMaxMarks(100.0);
        exam.setPassingMarks(40.0);
        exam.setWeightage(1.0);
        exam.setStatus(ExamStatus.PUBLISHED);
        exam = examRepo.save(exam);

        ExamResult res = new ExamResult();
        res.setExam(exam);
        res.setStudent(student);
        res.setMarksObtained(90.0);
        res.setMaxMarks(100.0);
        res.setPercentage(90.0);
        res.setGrade("O");
        res.setGradePoint(10.0);
        res.setResultStatus(ResultStatus.PASS);
        res.setPublishedAt(Instant.now());
        resultRepo.save(res);
    }

    @Test
    @DisplayName("Should generate version 1 official transcript with cryptographically secure verification code")
    void testInitialTranscriptGeneration() {
        TranscriptVersionDTO v1 = transcriptService.generateOfficialTranscript(student.getId(), null, "Initial issuance");
        assertNotNull(v1);
        assertEquals(1, v1.versionNumber());
        assertTrue(v1.isOfficial());
        assertFalse(v1.isInvalidated());
        assertNotNull(v1.verificationCode());
        assertTrue(v1.verificationCode().startsWith("TR-"));

        PublicTranscriptVerificationDTO verification = transcriptService.verifyTranscriptPublic(v1.verificationCode());
        assertEquals("VERIFIED_VALID", verification.verificationStatus());
        assertEquals(v1.verificationCode(), verification.verificationCode());
        assertEquals(student.getEnrollmentNo(), verification.enrollmentNo());
    }

    @Test
    @DisplayName("Should generate revision v2, invalidating v1 while keeping historical traceability")
    void testTranscriptVersioningAndInvalidation() {
        TranscriptVersionDTO v1 = transcriptService.generateOfficialTranscript(student.getId(), null, "First issuance");
        TranscriptVersionDTO v2 = transcriptService.generateOfficialTranscript(student.getId(), null, "Administrative correction applied");

        assertEquals(1, v1.versionNumber());
        assertEquals(2, v2.versionNumber());
        assertTrue(v2.isOfficial());
        assertFalse(v2.isInvalidated());

        List<TranscriptVersionDTO> allVersions = transcriptService.getStudentTranscriptVersions(student.getId());
        assertEquals(2, allVersions.size());

        // Verify v1 is now marked invalidated
        PublicTranscriptVerificationDTO v1Check = transcriptService.verifyTranscriptPublic(v1.verificationCode());
        assertEquals("REVOKED_INVALIDATED", v1Check.verificationStatus());

        // Verify v2 is verified valid
        PublicTranscriptVerificationDTO v2Check = transcriptService.verifyTranscriptPublic(v2.verificationCode());
        assertEquals("VERIFIED_VALID", v2Check.verificationStatus());
    }
}

