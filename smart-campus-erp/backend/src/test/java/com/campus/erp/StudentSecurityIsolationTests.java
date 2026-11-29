package com.campus.erp;

import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class StudentSecurityIsolationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;

    private Student studentA;
    private Student studentB;
    private User userA;

    @BeforeEach
    void setUp() {
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        studentA = new Student();
        studentA.setEnrollmentNo("STU-ISOLATION-A");
        studentA.setFirstName("Alice");
        studentA.setLastName("Student");
        studentA.setEmail("alice.sec@campus.edu");
        studentA.setDepartment(dept);
        studentA.setSemester(7);
        studentA.setSection("A");
        studentA.setCumulativeGpa(7.5);
        studentA.setAttendancePercentage(85.0);
        studentA = studentRepo.save(studentA);

        studentB = new Student();
        studentB.setEnrollmentNo("STU-ISOLATION-B");
        studentB.setFirstName("Bob");
        studentB.setLastName("Peer");
        studentB.setEmail("bob.sec@campus.edu");
        studentB.setDepartment(dept);
        studentB.setSemester(7);
        studentB.setSection("B");
        studentB.setCumulativeGpa(6.8);
        studentB.setAttendancePercentage(78.0);
        studentB = studentRepo.save(studentB);

        userA = userRepo.findByUsername("alice_sec").orElseGet(() -> {
            User u = new User();
            u.setUsername("alice_sec");
            u.setPasswordHash("$2a$10$dummyHashForTestingPurposesOnly");
            u.setEmail("alice.sec@campus.edu");
            u.setRole(UserRole.STUDENT);
            return u;
        });
        userA.setRole(UserRole.STUDENT);
        userA.setStudentId(studentA.getId());
        userA = userRepo.save(userA);
    }

    @Test
    @DisplayName("Unauthenticated request to student portal is rejected with 401 or 403")
    void testUnauthenticatedAccessFails() throws Exception {
        mockMvc.perform(get("/api/v1/student/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student accessing own dashboard returns 200 OK")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentOwnDashboardAccess() throws Exception {
        mockMvc.perform(get("/api/v1/student/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Student accessing own results returns 200 OK")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentOwnResultsAccess() throws Exception {
        mockMvc.perform(get("/api/v1/student/results"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Cross-student IDOR blocked on ExamResultController: student accessing other student's results returns 403 Forbidden")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testCrossStudentResultsIdorBlocked() throws Exception {
        mockMvc.perform(get("/api/v1/results/student/" + studentB.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Cross-student IDOR blocked on StudentPortalController: student requesting other studentId param returns 403 Forbidden")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testCrossStudentPortalIdorBlocked() throws Exception {
        mockMvc.perform(get("/api/v1/student/dashboard")
                .param("studentId", studentB.getId().toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student cannot simulate GPA using another student's identity")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testCrossStudentGpaSimulationIdorBlocked() throws Exception {
        mockMvc.perform(post("/api/v1/student/cgpa-simulation/simulate")
                .param("studentId", studentB.getId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courses\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student role blocked from Attendance Audit logs (403 Forbidden)")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentCannotAccessAttendanceAudit() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/audit"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student role blocked from Academic Intervention recommendations (403 Forbidden)")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentCannotAccessInterventionRecommendations() throws Exception {
        mockMvc.perform(get("/api/v1/academic-interventions/recommend/" + studentB.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student role blocked from creating Academic Interventions (403 Forbidden)")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentCannotCreateInterventions() throws Exception {
        Map<String, Object> body = Map.of(
                "studentId", studentA.getId().toString(),
                "title", "Academic Assistance",
                "interventionType", "ACADEMIC_COUNSELLING",
                "notes", "Unauthorized creation attempt"
        );

        mockMvc.perform(post("/api/v1/academic-interventions/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Student role blocked from AI Agent events/policy endpoints (403 Forbidden)")
    @WithMockUser(username = "alice_sec", roles = {"STUDENT"})
    void testStudentCannotAccessAiAgentPolicy() throws Exception {
        mockMvc.perform(get("/api/v1/ai/events"))
                .andExpect(status().isForbidden());
    }
}

