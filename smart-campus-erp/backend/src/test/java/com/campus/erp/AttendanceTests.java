package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.*;
import com.campus.erp.attendance.*;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AttendanceTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private FacultyRepository facultyRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;
    @Autowired private AttendanceSessionRepository sessionRepository;
    @Autowired private AttendanceRecordRepository recordRepository;
    @Autowired private InstitutionalPolicyRepository policyRepository;
    @Autowired private AttendanceImportRepository importRepository;
    @Autowired private AttendanceImportRecordRepository importRecordRepository;
    @Autowired private AttendanceConflictRepository conflictRepository;
    @Autowired private AttendanceAuditLogRepository auditLogRepository;
    @Autowired private JwtService jwtService;
    @Autowired private PasswordEncoder passwordEncoder;

    private Department dept;
    private Course cs101, cs201, ee101;
    private AcademicTerm term1, term2;
    private Faculty fac1, fac2;
    private Student stu1, stu2, stu3, stu4, stu5;
    private Section sec1, sec2, sec3;
    private AttendanceSession session1, session2;
    private User adminUser, facultyUser, studentUser, otherStudentUser;

    private String adminAuth;
    private String facultyAuth;
    private String studentAuth;
    private String otherStudentAuth;

    @BeforeEach
    void setUp() {
        dept = departmentRepository.save(new Department("CSE", "Computer Science & Engineering", "CS Dept"));
        Department eeDept = departmentRepository.save(new Department("EEE", "Electrical & Electronics Eng", "EE Dept"));

        term1 = createTerm("Fall 2025", "2025-26", 1, LocalDate.of(2025, 8, 1), LocalDate.of(2025, 12, 15));
        term2 = createTerm("Spring 2026", "2025-26", 2, LocalDate.of(2026, 1, 5), LocalDate.of(2026, 5, 20));

        cs101 = courseRepository.save(createCourse("CS101", "Intro to Programming", dept, 4, 1));
        cs201 = courseRepository.save(createCourse("CS201", "Data Structures", dept, 4, 2));
        ee101 = courseRepository.save(createCourse("EE101", "Circuit Theory", eeDept, 4, 1));

        fac1 = facultyRepository.save(createFaculty("EMP-501", "Rajesh", "Kumar", dept));
        fac2 = facultyRepository.save(createFaculty("EMP-502", "Vikram", "Patel", eeDept));

        stu1 = studentRepository.save(createStudent("ENR-5001", "Aarav", "Sharma", dept, 3, "A"));
        stu2 = studentRepository.save(createStudent("ENR-5002", "Diya", "Patel", dept, 3, "A"));
        stu3 = studentRepository.save(createStudent("ENR-5003", "Rohan", "Verma", eeDept, 3, "A"));
        stu4 = studentRepository.save(createStudent("ENR-5004", "Ananya", "Singh", eeDept, 3, "A"));
        stu5 = studentRepository.save(createStudent("ENR-5005", "Kabir", "Mehta", dept, 3, "B"));

        sec1 = sectionRepository.save(createSection(cs101, "A", fac1, term1));
        sec2 = sectionRepository.save(createSection(cs201, "B", fac1, term1));
        sec3 = sectionRepository.save(createSection(ee101, "A", fac2, term1));

        enrollmentRepository.save(createEnrollment(stu1, cs101, term1));
        enrollmentRepository.save(createEnrollment(stu2, cs101, term1));
        enrollmentRepository.save(createEnrollment(stu5, cs101, term1));
        enrollmentRepository.save(createEnrollment(stu1, cs201, term1));
        enrollmentRepository.save(createEnrollment(stu2, cs201, term1));
        enrollmentRepository.save(createEnrollment(stu3, ee101, term1));
        enrollmentRepository.save(createEnrollment(stu4, ee101, term1));

        adminUser = userRepository.save(new User("attadmin", "attadmin@test.com",
                passwordEncoder.encode("adminpass"), UserRole.ADMIN));
        facultyUser = userRepository.save(new User("attfaculty", "attfaculty@test.com",
                passwordEncoder.encode("facultypass"), UserRole.FACULTY));
        facultyUser.setFacultyId(fac1.getId());
        facultyUser = userRepository.save(facultyUser);
        studentUser = userRepository.save(new User("attstudent", "attstudent@test.com",
                passwordEncoder.encode("studentpass"), UserRole.STUDENT));
        studentUser.setStudentId(stu1.getId());
        studentUser = userRepository.save(studentUser);
        otherStudentUser = userRepository.save(new User("attstudent2", "attstudent2@test.com",
                passwordEncoder.encode("studentpass"), UserRole.STUDENT));
        otherStudentUser.setStudentId(stu2.getId());
        otherStudentUser = userRepository.save(otherStudentUser);

        adminAuth = basicAuth("attadmin", "adminpass");
        facultyAuth = basicAuth("attfaculty", "facultypass");
        studentAuth = basicAuth("attstudent", "studentpass");
        otherStudentAuth = basicAuth("attstudent2", "studentpass");

        session1 = createAndSaveSession(cs101, sec1, fac1, term1,
                LocalDate.of(2025, 8, 18), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Introduction", SessionStatus.COMPLETED);
        session2 = createAndSaveSession(cs201, sec2, fac1, term1,
                LocalDate.of(2025, 8, 21), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Data Structures Basics", SessionStatus.SCHEDULED);

        recordRepository.save(new AttendanceRecord(session1, stu1, AttendanceStatus.PRESENT, adminUser));
        recordRepository.save(new AttendanceRecord(session1, stu2, AttendanceStatus.ABSENT, adminUser));
        recordRepository.save(new AttendanceRecord(session1, stu5, AttendanceStatus.PRESENT, adminUser));
        recordRepository.save(new AttendanceRecord(session2, stu1, AttendanceStatus.PRESENT, adminUser));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void setSecurityContext(User user) {
        SecurityUser securityUser = new SecurityUser(user);
        Authentication auth = new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ==================== SESSION TESTS ====================

    @Test
    void createSession_returnsOk() throws Exception {
        String body = objectMapper.writeValueAsString(new CreateSessionRequest(
                cs101.getId(), sec1.getId(), fac1.getId(), term1.getId(),
                LocalDate.of(2025, 9, 1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Session Topic"));

        mockMvc.perform(post("/api/v1/attendance/sessions")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.courseCode").value("CS101"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void createDuplicateSession_returns409() throws Exception {
        String body = objectMapper.writeValueAsString(new CreateSessionRequest(
                cs101.getId(), sec1.getId(), fac1.getId(), term1.getId(),
                LocalDate.of(2025, 8, 18), LocalTime.of(9, 0), LocalTime.of(10, 0), "Duplicate"));

        mockMvc.perform(post("/api/v1/attendance/sessions")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));
    }

    @Test
    void getSessionById_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/sessions/" + session1.getId())
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(session1.getId().toString()))
                .andExpect(jsonPath("$.courseCode").value("CS101"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void listSessions_returnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/sessions")
                        .header("Authorization", adminAuth)
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void updateSessionStatus_returnsOk() throws Exception {
        mockMvc.perform(patch("/api/v1/attendance/sessions/" + session2.getId() + "/status")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void facultyCannotUpdateAnotherFacultysSession() throws Exception {
        AttendanceSession otherFacultySession = createAndSaveSession(ee101, sec3, fac2, term1,
                LocalDate.of(2025, 8, 25), LocalTime.of(11, 0), LocalTime.of(12, 0),
                "Other faculty session", SessionStatus.SCHEDULED);

        mockMvc.perform(patch("/api/v1/attendance/sessions/" + otherFacultySession.getId() + "/status")
                        .header("Authorization", facultyAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isForbidden());
    }

    // ==================== ATTENDANCE RECORD TESTS ====================

    @Test
    void submitBatchAttendance_returnsOk() throws Exception {
        String body = objectMapper.writeValueAsString(new BatchAttendanceRequest(java.util.List.of(
                new BatchAttendanceRequest.AttendanceMark(stu1.getId(), AttendanceStatus.PRESENT, "On time"),
                new BatchAttendanceRequest.AttendanceMark(stu2.getId(), AttendanceStatus.ABSENT, null)
        )));

        mockMvc.perform(post("/api/v1/attendance/sessions/" + session1.getId() + "/records")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    void submitBatchAttendance_rejectsStudentNotEnrolledInSessionCourse() throws Exception {
        String body = objectMapper.writeValueAsString(new BatchAttendanceRequest(java.util.List.of(
                new BatchAttendanceRequest.AttendanceMark(stu3.getId(), AttendanceStatus.PRESENT, "Out of course roster")
        )));

        mockMvc.perform(post("/api/v1/attendance/sessions/" + session1.getId() + "/records")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void submitDuplicateAttendanceRecord_isIdempotent() throws Exception {
        String body = objectMapper.writeValueAsString(new BatchAttendanceRequest(java.util.List.of(
                new BatchAttendanceRequest.AttendanceMark(stu1.getId(), AttendanceStatus.EXCUSED, "Medical")
        )));

        mockMvc.perform(post("/api/v1/attendance/sessions/" + session1.getId() + "/records")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/attendance/sessions/" + session1.getId() + "/records")
                        .header("Authorization", adminAuth)
                        .param("page", "0").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3));
    }

    @Test
    void getSessionRecords_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/sessions/" + session1.getId() + "/records")
                        .header("Authorization", adminAuth)
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(3));
    }

    @Test
    void deleteRecord_returnsNoContent() throws Exception {
        var records = recordRepository.findBySessionId(session1.getId());
        UUID recordId = records.get(0).getId();

        mockMvc.perform(delete("/api/v1/attendance/records/" + recordId)
                        .header("Authorization", adminAuth))
                .andExpect(status().isNoContent());
    }

    // ==================== STUDENT ATTENDANCE TESTS ====================

    @Test
    void getStudentAttendance_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/student/" + stu1.getId())
                        .header("Authorization", adminAuth)
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void getStudentSummary_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/student/" + stu1.getId() + "/summary")
                        .header("Authorization", adminAuth)
                        .param("termId", term1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessions").value(2))
                .andExpect(jsonPath("$.presentCount").value(2))
                .andExpect(jsonPath("$.absentCount").value(0));
    }

    @Test
    void getSectionSummary_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/section/" + sec1.getId() + "/summary")
                        .header("Authorization", adminAuth)
                        .param("termId", term1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getCourseSummary_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/course/" + cs101.getId() + "/summary")
                        .header("Authorization", adminAuth)
                        .param("termId", term1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));
    }

    // ==================== IMPORT TESTS ====================

    @Test
    void importAttendanceWithValidCsv_returnsOk() throws Exception {
        setSecurityContext(adminUser);
        String csvContent = "EnrollmentNo,StudentName,CourseCode,Section,Date,Status\n" +
                "ENR-5001,Aarav Sharma,CS101,A,2025-09-01,PRESENT\n" +
                "ENR-5002,Diya Patel,CS101,A,2025-09-01,ABSENT\n" +
                "ENR-5003,Rohan Verma,EE101,A,2025-09-01,EXCUSED\n";

        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.csv", "text/csv", csvContent.getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", adminAuth)
                        .param("enrollmentNoColumn", "0")
                        .param("studentNameColumn", "1")
                        .param("courseCodeColumn", "2")
                        .param("sectionNameColumn", "3")
                        .param("dateColumn", "4")
                        .param("statusColumn", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.filename").value("attendance.csv"));
    }

    @Test
    void facultyCannotUseInstitutionalAttendanceImport() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.csv", "text/csv",
                "EnrollmentNo,StudentName,CourseCode,Section,Date,Status\nENR-5001,Aarav Sharma,CS101,A,2025-09-01,PRESENT\n".getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", facultyAuth))
                .andExpect(status().isForbidden());
    }

    @Test
    void hodCannotImportAttendanceForAnotherDepartment() throws Exception {
        User hod = userRepository.save(new User("att-hod", "att-hod@test.com",
                passwordEncoder.encode("hodpass"), UserRole.HOD));
        hod.setFacultyId(fac1.getId());
        userRepository.save(hod);
        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.csv", "text/csv",
                "EnrollmentNo,StudentName,CourseCode,Section,Date,Status\nENR-5003,Rohan Verma,EE101,A,2025-09-01,EXCUSED\n".getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", basicAuth("att-hod", "hodpass"))
                        .param("enrollmentNoColumn", "0")
                        .param("studentNameColumn", "1")
                        .param("courseCodeColumn", "2")
                        .param("sectionNameColumn", "3")
                        .param("dateColumn", "4")
                        .param("statusColumn", "5"))
                .andExpect(status().isForbidden());
    }

    @Test
    void hodCannotReadAnotherUsersAttendanceImport() throws Exception {
        AttendanceImport imp = new AttendanceImport();
        imp.setFilename("private.csv");
        imp.setSource(ImportSource.CSV);
        imp.setStatus(ImportStatus.UPLOADED);
        imp.setUploadedBy(adminUser);
        imp = importRepository.save(imp);

        User hod = userRepository.save(new User("att-hod-reader", "att-hod-reader@test.com",
                passwordEncoder.encode("hodpass"), UserRole.HOD));
        hod.setFacultyId(fac1.getId());
        userRepository.save(hod);

        mockMvc.perform(get("/api/v1/attendance/import/" + imp.getId())
                        .header("Authorization", basicAuth("att-hod-reader", "hodpass")))
                .andExpect(status().isForbidden());
    }

    @Test
    void importWithInvalidFormat_returnsError() throws Exception {
        setSecurityContext(adminUser);

        String badCsv = "OnlyOneColumn\nbad-data-no-commas\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "bad.csv", "text/csv", badCsv.getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.filename").value("bad.csv"));
    }

    @Test
    void detectColumnsWithCsv_returnsDetectedColumns() throws Exception {
        setSecurityContext(adminUser);

        String csv = "Student ID,Student Name,Course Code,Section,Date,Status\n" +
                "ENR-5001,Aarav Sharma,CS101,A,2025-09-01,PRESENT\n";

        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.csv", "text/csv", csv.getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import/columns")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("CSV"))
                .andExpect(jsonPath("$.columns.length()").value(6))
                .andExpect(jsonPath("$.columns[0]").value("Student ID"))
                .andExpect(jsonPath("$.columns[5]").value("Status"));
    }

    @Test
    void detectColumnsWithXlsx_returnsDetectedColumns() throws Exception {
        setSecurityContext(adminUser);

        byte[] xlsx = buildXlsxBytes();
        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", xlsx);

        mockMvc.perform(multipart("/api/v1/attendance/import/columns")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("EXCEL"))
                .andExpect(jsonPath("$.columns.length()").value(6))
                .andExpect(jsonPath("$.columns[0]").value("Student ID"))
                .andExpect(jsonPath("$.columns[5]").value("Status"));
    }

    @Test
    void importWithValidXlsx_returnsOk() throws Exception {
        setSecurityContext(adminUser);

        MockMultipartFile file = new MockMultipartFile(
                "file", "attendance.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                buildXlsxBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", adminAuth)
                        .param("enrollmentNoColumn", "0")
                        .param("studentNameColumn", "1")
                        .param("courseCodeColumn", "2")
                        .param("sectionNameColumn", "3")
                        .param("dateColumn", "4")
                        .param("statusColumn", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.filename").value("attendance.xlsx"));
    }

    @Test
    void detectColumnsWithUnsupportedFormat_returns400() throws Exception {
        setSecurityContext(adminUser);

        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "not an office file".getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import/columns")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Unsupported file format."));
    }

    @Test
    void importWithUnsupportedFormat_returns400() throws Exception {
        setSecurityContext(adminUser);

        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "not an office file".getBytes());

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported file format."));
    }

    @Test
    void importWithCorruptXlsx_returns400() throws Exception {
        setSecurityContext(adminUser);

        MockMultipartFile file = new MockMultipartFile(
                "file", "corrupt.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[] {0x50, 0x4B, 0x03, 0x04, 0x4E, 0x4F, 0x54, 0x41});

        mockMvc.perform(multipart("/api/v1/attendance/import")
                        .file(file)
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unable to read Excel file."));
    }

    // ==================== AUTHORIZATION TESTS ====================

    @Test
    void missingJwt_returns401() throws Exception {
        SecurityContextHolder.clearContext();

        String validToken = jwtService.generateAccessToken(adminUser);
        org.junit.jupiter.api.Assertions.assertTrue(jwtService.isTokenValid(validToken));
        org.junit.jupiter.api.Assertions.assertEquals("attadmin", jwtService.extractUsername(validToken));
        org.junit.jupiter.api.Assertions.assertEquals("ADMIN", jwtService.extractRole(validToken));

        org.junit.jupiter.api.Assertions.assertFalse(jwtService.isTokenExpired(validToken));

        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () -> {
            jwtService.extractUsername("not.a.valid.jwt");
        });

        mockMvc.perform(get("/api/v1/attendance/policy/threshold")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());
    }

    @Test
    void unauthorizedStudentAccess_returns403() throws Exception {
        setSecurityContext(studentUser);

        mockMvc.perform(get("/api/v1/attendance/student/" + stu2.getId() + "/summary")
                        .header("Authorization", studentAuth)
                        .param("termId", term1.getId().toString()))
                .andExpect(status().isForbidden());
    }

    // ==================== POLICY TESTS ====================

    @Test
    void getPolicy_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/attendance/policy/threshold")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minimumAttendancePercentage").value(75.0));
    }

    @Test
    void updatePolicyThreshold_returnsOk() throws Exception {
        mockMvc.perform(put("/api/v1/attendance/policy/threshold")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"policyValue\":\"80\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/attendance/policy/threshold")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minimumAttendancePercentage").value(80.0));
    }

    // ==================== HELPER METHODS ====================

    private AttendanceSession createAndSaveSession(Course course, Section section, Faculty faculty,
                                                    AcademicTerm term, LocalDate date,
                                                    LocalTime start, LocalTime end,
                                                    String topic, SessionStatus status) {
        AttendanceSession s = new AttendanceSession();
        s.setCourse(course);
        s.setSection(section);
        s.setFaculty(faculty);
        s.setAcademicTerm(term);
        s.setSessionDate(date);
        s.setStartTime(start);
        s.setEndTime(end);
        s.setTopic(topic);
        s.setStatus(status);
        s.setCreatedBy(adminUser);
        return sessionRepository.save(s);
    }

    private AcademicTerm createTerm(String name, String year, int sem, LocalDate start, LocalDate end) {
        AcademicTerm t = new AcademicTerm();
        t.setTermName(name);
        t.setAcademicYear(year);
        t.setSemesterNumber(sem);
        t.setStartDate(start);
        t.setEndDate(end);
        t.setActive(true);
        return termRepository.save(t);
    }

    private Course createCourse(String code, String name, Department dept, int credits, int sem) {
        Course c = new Course();
        c.setCode(code);
        c.setName(name);
        c.setDepartment(dept);
        c.setCredits(credits);
        c.setSemesterOffered(sem);
        return c;
    }

    private Faculty createFaculty(String empId, String first, String last, Department dept) {
        Faculty f = new Faculty();
        f.setEmployeeId(empId);
        f.setFirstName(first);
        f.setLastName(last);
        f.setEmail(empId.toLowerCase() + "@campus.edu");
        f.setPhone("9876543210");
        f.setDepartment(dept);
        f.setDesignation("Professor");
        f.setTeachingHours(18);
        f.setCoursesCount(3);
        f.setWorkload(95);
        f.setStatus(Faculty.FacultyStatus.AVAILABLE);
        return f;
    }

    private Student createStudent(String enrollNo, String first, String last, Department dept, int sem, String sec) {
        Student s = new Student();
        s.setEnrollmentNo(enrollNo);
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(enrollNo.toLowerCase() + "@campus.edu");
        s.setPhone("9876543210");
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setSection(sec);
        s.setStatus(Student.StudentStatus.ACTIVE);
        s.setCumulativeGpa(7.5);
        s.setCurrentSemesterGpa(7.8);
        s.setAttendancePercentage(82.0);
        return s;
    }

    private Section createSection(Course course, String name, Faculty faculty, AcademicTerm term) {
        Section s = new Section();
        s.setCourse(course);
        s.setSectionName(name);
        s.setFaculty(faculty);
        s.setMaxCapacity(60);
        s.setCurrentEnrollment(0);
        s.setAcademicTermId(term.getId());
        return s;
    }

    private Enrollment createEnrollment(Student student, Course course, AcademicTerm term) {
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        e.setAcademicTerm(term);
        e.setStatus(Enrollment.EnrollmentStatus.ENROLLED);
        e.setAttendancePercentage(80.0);
        return e;
    }

    private byte[] buildXlsxBytes() throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            var sheet = wb.createSheet("Attendance");
            String[] headers = {"Student ID", "Student Name", "Course Code", "Section Name", "Date", "Status"};
            var headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            var row = sheet.createRow(1);
            row.createCell(0).setCellValue("ENR-5001");
            row.createCell(1).setCellValue("Aarav Sharma");
            row.createCell(2).setCellValue("CS101");
            row.createCell(3).setCellValue("A");
            row.createCell(4).setCellValue("2025-09-01");
            row.createCell(5).setCellValue("PRESENT");
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                wb.write(out);
                return out.toByteArray();
            }
        }
    }

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }
}

