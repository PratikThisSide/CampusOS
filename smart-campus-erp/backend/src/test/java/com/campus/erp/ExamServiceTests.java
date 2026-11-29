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
import com.campus.erp.timetable.Classroom;
import com.campus.erp.timetable.ClassroomRepository;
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
@WithMockUser(username = "admin", roles = {"ADMIN", "HOD"})
public class ExamServiceTests {

    @Autowired private ExamService examService;
    @Autowired private ExamRepository examRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private ClassroomRepository classroomRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private UserRepository userRepo;

    private AcademicTerm term;
    private Course course;
    private Classroom room;
    private Student student;

    @BeforeEach
    void setUp() {
        userRepo.findByUsername("admin").orElseGet(() -> userRepo.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        term = new AcademicTerm();
        term.setTermName("Term 1");
        term.setAcademicYear("2025-2026");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 6, 1));
        term.setActive(true);
        term = termRepo.save(term);

        course = new Course();
        course.setCode("CS201-SRV");
        course.setName("Algorithms");
        course.setDepartment(dept);
        course.setCredits(4);
        course = courseRepo.save(course);

        room = new Classroom("ROOM-EXAM-1", "Building X", 1, 60, com.campus.erp.timetable.RoomType.LECTURE_HALL, null, true);
        room = classroomRepo.save(room);

        student = new Student();
        student.setEnrollmentNo("STU-EXAM-SRV-1");
        student.setFirstName("Priya");
        student.setLastName("Patel");
        student.setEmail("priya.srv@campus.edu");
        student.setDepartment(dept);
        student.setSemester(4);
        student.setSection("A");
        student = studentRepo.save(student);
    }

    @Test
    @DisplayName("ExamService: Create exam and enforce room availability conflict")
    void testCreateExamAndRoomConflict() {
        CreateExamRequest req1 = new CreateExamRequest();
        req1.setAcademicTermId(term.getId());
        req1.setCourseId(course.getId());
        req1.setExamType(ExamType.MIDTERM);
        req1.setTitle("Algorithms Midterm");
        req1.setExamDate(LocalDate.of(2026, 3, 15));
        req1.setStartTime(LocalTime.of(10, 0));
        req1.setEndTime(LocalTime.of(12, 0));
        req1.setClassroomId(room.getId());
        req1.setMaxMarks(50.0);
        req1.setPassingMarks(20.0);

        ExamDTO created = examService.createExam(req1);
        assertNotNull(created.getId());
        assertEquals("Algorithms Midterm", created.getTitle());
        assertEquals(ExamStatus.DRAFT, created.getStatus());

        // Attempt to create second exam in the exact same room and overlapping time
        CreateExamRequest req2 = new CreateExamRequest();
        req2.setAcademicTermId(term.getId());
        req2.setCourseId(course.getId());
        req2.setExamType(ExamType.PRACTICAL);
        req2.setTitle("Algorithms Lab Exam");
        req2.setExamDate(LocalDate.of(2026, 3, 15));
        req2.setStartTime(LocalTime.of(11, 0)); // Overlaps 10:00 - 12:00
        req2.setEndTime(LocalTime.of(13, 0));
        req2.setClassroomId(room.getId());

        assertThrows(IllegalArgumentException.class, () -> examService.createExam(req2));
    }

    @Test
    @DisplayName("ExamService: Lifecycle state transitions validation")
    void testExamLifecycleTransitions() {
        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.END_SEMESTER);
        req.setTitle("Algorithms End Semester");
        req.setExamDate(LocalDate.of(2026, 5, 20));
        req.setStartTime(LocalTime.of(9, 0));
        req.setEndTime(LocalTime.of(12, 0));

        ExamDTO exam = examService.createExam(req);
        assertEquals(ExamStatus.DRAFT, exam.getStatus());

        // Invalid: DRAFT directly to PUBLISHED
        assertThrows(IllegalStateException.class, () ->
                examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.PUBLISHED)));

        // Valid: DRAFT -> SCHEDULED -> REGISTRATION_OPEN -> REGISTRATION_CLOSED -> ONGOING -> COMPLETED
        ExamDTO scheduled = examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.SCHEDULED));
        assertEquals(ExamStatus.SCHEDULED, scheduled.getStatus());

        ExamDTO regOpen = examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_OPEN));
        assertEquals(ExamStatus.REGISTRATION_OPEN, regOpen.getStatus());

        // Register student
        BatchRegisterRequest regReq = new BatchRegisterRequest();
        regReq.setStudentIds(List.of(student.getId()));
        List<ExamRegistrationDTO> registered = examService.registerStudents(exam.getId(), regReq);
        assertEquals(1, registered.size());
        assertEquals("REGISTERED", registered.get(0).getRegistrationStatus().name());

        ExamDTO regClosed = examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.REGISTRATION_CLOSED));
        assertEquals(ExamStatus.REGISTRATION_CLOSED, regClosed.getStatus());

        ExamDTO ongoing = examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.ONGOING));
        assertEquals(ExamStatus.ONGOING, ongoing.getStatus());

        ExamDTO completed = examService.updateExamStatus(exam.getId(), new UpdateExamStatusRequest(ExamStatus.COMPLETED));
        assertEquals(ExamStatus.COMPLETED, completed.getStatus());
    }
}

