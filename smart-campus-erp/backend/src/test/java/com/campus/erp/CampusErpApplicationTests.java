package com.campus.erp;

import com.campus.erp.department.*;
import com.campus.erp.student.*;
import com.campus.erp.faculty.*;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.common.DuplicateResourceException;
import com.campus.erp.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CampusErpApplicationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DepartmentService departmentService;
    @Autowired private StudentRepository studentRepository;
    @Autowired private StudentService studentService;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private FacultyService facultyService;
    @Autowired private UserRepository userRepository;

    private Department testDept;

    @BeforeEach
    void setUp() {
        testDept = departmentRepository.save(new Department("TST", "Test Department", "Test"));
        if (userRepository.findByUsername("user").isEmpty()) {
            userRepository.save(new User("user", "user@example.test", "test-hash", UserRole.ADMIN));
        }
    }

    @Test
    void contextLoads() {
        assertNotNull(departmentRepository);
        assertNotNull(studentRepository);
        assertNotNull(facultyRepository);
    }

    // ==================== DEPARTMENT TESTS ====================

    @Test
    void createDepartment() {
        var request = new CreateDepartmentRequest("EEE", "Electrical & Electronics", "Department of EEE");
        var result = departmentService.create(request);
        assertNotNull(result.id());
        assertEquals("EEE", result.code());
    }

    @Test
    void duplicateDepartmentCodeThrows() {
        var request = new CreateDepartmentRequest("TST", "Duplicate", "Desc");
        assertThrows(DuplicateResourceException.class, () -> departmentService.create(request));
    }

    @Test
    void listDepartments() {
        departmentRepository.save(new Department("AA", "Alpha", "Desc A"));
        departmentRepository.save(new Department("BB", "Beta", "Desc B"));
        var result = departmentService.list(null, PageRequest.of(0, 10, Sort.unsorted()));
        assertTrue(result.getTotalElements() >= 3);
    }

    @Test
    void searchDepartments() {
        departmentRepository.save(new Department("CS", "Computer Science", "Desc"));
        var result = departmentService.list("comp", PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getDepartmentNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/departments/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createDepartmentInvalidCode() throws Exception {
        String json = """
            {"code":"","name":"Test","description":"Desc"}
            """;
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateDepartmentViaApi() throws Exception {
        String json = """
            {"code":"TST","name":"Duplicate","description":"Desc"}
            """;
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteDepartment() throws Exception {
        var dept = departmentRepository.save(new Department("DEL", "To Delete", "Desc"));
        mockMvc.perform(delete("/api/v1/departments/" + dept.getId()))
            .andExpect(status().isNoContent());
    }

    // ==================== STUDENT TESTS ====================

    @Test
    void createStudent() {
        var request = new CreateStudentRequest(
            "STU-001", "Test", "Student", "test@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        );
        var result = studentService.create(request);
        assertNotNull(result.id());
        assertEquals("STU-001", result.enrollmentNo());
    }

    @Test
    void duplicateEnrollmentThrows() {
        var request = new CreateStudentRequest(
            "STU-DUP", "Test", "Student", "dup@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        );
        studentService.create(request);

        var dup = new CreateStudentRequest(
            "STU-DUP", "Test2", "Student2", "dup2@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        );
        assertThrows(DuplicateResourceException.class, () -> studentService.create(dup));
    }

    @Test
    void duplicateEmailThrows() {
        studentService.create(new CreateStudentRequest(
            "STU-E1", "Test", "Student", "same@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        ));
        assertThrows(DuplicateResourceException.class, () -> studentService.create(new CreateStudentRequest(
            "STU-E2", "Test2", "Student2", "same@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        )));
    }

    @Test
    void studentNotFound() {
        assertThrows(ResourceNotFoundException.class,
            () -> studentService.getById(UUID.randomUUID()));
    }

    @Test
    void listStudentsPagination() {
        for (int i = 1; i <= 30; i++) {
            studentService.create(new CreateStudentRequest(
                "STU-P" + i, "First" + i, "Last" + i, "p" + i + "@campus.edu",
                null, null, null, testDept.getId(), 3, "A"
            ));
        }
        var page1 = studentService.list(null, null, null, null, null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(10, page1.getContent().size());
        assertEquals(30, page1.getTotalElements());
        assertEquals(3, page1.getTotalPages());

        var page2 = studentService.list(null, null, null, null, null,
            PageRequest.of(1, 10, Sort.unsorted()));
        assertEquals(10, page2.getContent().size());
        assertEquals(1, page2.getNumber());
    }

    @Test
    void listStudentsFilterByDepartment() {
        var dept1 = departmentRepository.save(new Department("F1", "Filter Dept 1", "Desc"));
        var dept2 = departmentRepository.save(new Department("F2", "Filter Dept 2", "Desc"));
        studentService.create(new CreateStudentRequest(
            "STU-F1", "Alice", "Smith", "alice@f1.com",
            null, null, null, dept1.getId(), 3, "A"
        ));
        studentService.create(new CreateStudentRequest(
            "STU-F2", "Bob", "Jones", "bob@f2.com",
            null, null, null, dept2.getId(), 3, "A"
        ));

        var result = studentService.list(null, dept1.getId(), null, null, null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(1, result.getTotalElements());
        assertEquals("Alice", result.getContent().get(0).firstName());
    }

    @Test
    void listStudentsFilterBySemester() {
        studentService.create(new CreateStudentRequest(
            "STU-S3A", "A", "B", "s3a@campus.edu",
            null, null, null, testDept.getId(), 3, "A"
        ));
        studentService.create(new CreateStudentRequest(
            "STU-S3B", "C", "D", "s3b@campus.edu",
            null, null, null, testDept.getId(), 3, "B"
        ));
        studentService.create(new CreateStudentRequest(
            "STU-S5", "E", "F", "s5@campus.edu",
            null, null, null, testDept.getId(), 5, "A"
        ));

        var result = studentService.list(null, null, 3, null, null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void listStudentsSearchByName() {
        studentService.create(new CreateStudentRequest(
            "STU-SR1", "Alice", "Wonderland", "alice@search.com",
            null, null, null, testDept.getId(), 3, "A"
        ));
        studentService.create(new CreateStudentRequest(
            "STU-SR2", "Bob", "Builder", "bob@search.com",
            null, null, null, testDept.getId(), 3, "A"
        ));

        var result = studentService.list("alice", null, null, null, null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(1, result.getTotalElements());
        assertEquals("Alice", result.getContent().get(0).firstName());
    }

    @Test
    void getStudentSummary() {
        var summary = studentService.getSummary();
        assertNotNull(summary);
        assertTrue(summary.totalStudents() >= 0);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createStudentViaApi() throws Exception {
        String json = String.format("""
            {"enrollmentNo":"STU-API-001","firstName":"Api","lastName":"Test","email":"api@test.com","semester":3,"section":"A","departmentId":"%s"}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.enrollmentNo").value("STU-API-001"));
    }

    @Test
    void createStudentInvalidEmail() throws Exception {
        String json = String.format("""
            {"enrollmentNo":"STU-INV","firstName":"X","lastName":"Y","email":"not-an-email","semester":3,"section":"A","departmentId":"%s"}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest());
    }

    @Test
    void studentNotFoundViaApi() throws Exception {
        mockMvc.perform(get("/api/v1/students/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateStudentViaApi() throws Exception {
        String json = String.format("""
            {"enrollmentNo":"STU-DUP-API","firstName":"Dup","lastName":"Test","email":"dup@api.com","semester":3,"section":"A","departmentId":"%s"}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk());

        String json2 = String.format("""
            {"enrollmentNo":"STU-DUP-API","firstName":"Dup2","lastName":"Test2","email":"dup2@api.com","semester":3,"section":"A","departmentId":"%s"}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
            .andExpect(status().isConflict());
    }

    // ==================== FACULTY TESTS ====================

    @Test
    void createFaculty() {
        var request = new CreateFacultyRequest(
            "EMP-001", "Test", "Faculty", "fac@campus.edu",
            null, testDept.getId(), "Professor", 18, 90
        );
        var result = facultyService.create(request);
        assertNotNull(result.id());
        assertEquals("EMP-001", result.employeeId());
    }

    @Test
    void duplicateEmployeeIdThrows() {
        facultyService.create(new CreateFacultyRequest(
            "EMP-DUP", "Test", "Faculty", "fac1@campus.edu",
            null, testDept.getId(), "Professor", 18, 90
        ));
        assertThrows(DuplicateResourceException.class, () -> facultyService.create(new CreateFacultyRequest(
            "EMP-DUP", "Test2", "Faculty2", "fac2@campus.edu",
            null, testDept.getId(), "Professor", 18, 90
        )));
    }

    @Test
    void facultyNotFound() {
        assertThrows(ResourceNotFoundException.class,
            () -> facultyService.getById(UUID.randomUUID()));
    }

    @Test
    void listFacultyPagination() {
        for (int i = 1; i <= 15; i++) {
            facultyService.create(new CreateFacultyRequest(
                "EMP-P" + i, "First" + i, "Last" + i, "p" + i + "@fac.com",
                null, testDept.getId(), "Professor", 18, 90
            ));
        }
        var page1 = facultyService.list(null, null, null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(10, page1.getContent().size());
        assertEquals(15, page1.getTotalElements());
    }

    @Test
    void listFacultyFilterByDepartment() {
        var dept2 = departmentRepository.save(new Department("FAC", "Faculty Filter", "Desc"));
        facultyService.create(new CreateFacultyRequest(
            "EMP-F1", "A", "B", "f1@fac.com",
            null, testDept.getId(), "Professor", 18, 90
        ));
        facultyService.create(new CreateFacultyRequest(
            "EMP-F2", "C", "D", "f2@fac.com",
            null, dept2.getId(), "Professor", 18, 90
        ));

        var result = facultyService.list(null, testDept.getId(), null,
            PageRequest.of(0, 10, Sort.unsorted()));
        assertEquals(1, result.getTotalElements());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFacultyViaApi() throws Exception {
        String json = String.format("""
            {"employeeId":"EMP-API-001","firstName":"Api","lastName":"Faculty","email":"api@fac.com","departmentId":"%s","designation":"Professor","teachingHours":18,"workload":90}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/faculty")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeId").value("EMP-API-001"));
    }

    @Test
    void facultyNotFoundViaApi() throws Exception {
        mockMvc.perform(get("/api/v1/faculty/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateFacultyViaApi() throws Exception {
        String json = String.format("""
            {"employeeId":"EMP-DUP-API","firstName":"Dup","lastName":"Fac","email":"dup@fac.com","departmentId":"%s","designation":"Professor","teachingHours":18,"workload":90}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/faculty")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk());

        String json2 = String.format("""
            {"employeeId":"EMP-DUP-API","firstName":"Dup2","lastName":"Fac2","email":"dup2@fac.com","departmentId":"%s","designation":"Professor","teachingHours":18,"workload":90}
            """, testDept.getId());
        mockMvc.perform(post("/api/v1/faculty")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json2))
            .andExpect(status().isConflict());
    }

    // ==================== ERROR RESPONSE FORMAT ====================

    @Test
    void notFoundReturnsStandardFormat() throws Exception {
        mockMvc.perform(get("/api/v1/departments/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.code").value("NOT_FOUND"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.path").value("/api/v1/departments/00000000-0000-0000-0000-000000000000"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validationErrorReturnsStandardFormat() throws Exception {
        String json = """
            {"code":"","name":"","description":""}
            """;
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateReturnsStandardFormat() throws Exception {
        String json = """
            {"code":"TST","name":"Dup","description":"Desc"}
            """;
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));
    }
}

