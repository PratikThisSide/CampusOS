package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.JwtService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.ExamDTO;
import com.campus.erp.exam.ExamService;
import com.campus.erp.exam.ExamType;
import com.campus.erp.exam.CreateExamRequest;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ExamControllerTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ExamService examService;
    @Autowired private UserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private JwtService jwtService;

    private String adminToken;
    private String studentToken;
    private AcademicTerm term;
    private Course course;
    private Student student;

    @BeforeEach
    void setUp() {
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

        course = new Course();
        course.setCode("CS701-C");
        course.setName("Distributed Systems");
        course.setDepartment(dept);
        course.setCredits(4);
        course = courseRepo.save(course);

        student = new Student();
        student.setEnrollmentNo("STU-CTRL-001");
        student.setFirstName("Sunil");
        student.setLastName("Kumar");
        student.setEmail("sunil.ctrl@campus.edu");
        student.setDepartment(dept);
        student.setSemester(7);
        student.setSection("A");
        student = studentRepo.save(student);

        User adminUser = userRepo.findByUsername("examAdmin").orElseGet(() -> {
            User u = new User("examAdmin", "admin@campus.edu", "pass123", UserRole.ADMIN);
            return userRepo.save(u);
        });
        adminToken = "Bearer " + jwtService.generateAccessToken(adminUser);

        User studentUser = userRepo.findByUsername("examStudent").orElseGet(() -> {
            User u = new User("examStudent", "student@campus.edu", "pass123", UserRole.STUDENT);
            u.setStudentId(student.getId());
            return userRepo.save(u);
        });
        studentToken = "Bearer " + jwtService.generateAccessToken(studentUser);
    }

    @Test
    @DisplayName("GET /api/v1/exams: Returns list of exams")
    void testListExams() throws Exception {
        mockMvc.perform(get("/api/v1/exams")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("POST /api/v1/exams: Admin creates exam successfully")
    void testCreateExamAdmin() throws Exception {
        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.MIDTERM);
        req.setTitle("Distributed Systems Midterm");
        req.setExamDate(LocalDate.of(2026, 4, 15));
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));
        req.setMaxMarks(100.0);
        req.setPassingMarks(40.0);

        mockMvc.perform(post("/api/v1/exams")
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Distributed Systems Midterm"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("POST /api/v1/exams: Student forbidden from creating exam")
    void testCreateExamStudentForbidden() throws Exception {
        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.MIDTERM);
        req.setTitle("Unauthorized Exam Creation");
        req.setExamDate(LocalDate.of(2026, 4, 15));
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));

        mockMvc.perform(post("/api/v1/exams")
                .header("Authorization", studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/results/me: Returns student's own transcript")
    void testGetMyTranscript() throws Exception {
        mockMvc.perform(get("/api/v1/results/me")
                .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Sunil Kumar"))
                .andExpect(jsonPath("$.enrollmentNo").value("STU-CTRL-001"));
    }

    @Test
    @DisplayName("GET /api/v1/results/analytics/risk-students: Returns list for Admin")
    void testGetRiskStudentsAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/results/analytics/risk-students")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}

