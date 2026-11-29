package com.campus.erp;

import com.campus.erp.ai.tool.GetAtRiskStudentsTool;
import com.campus.erp.ai.tool.GetDepartmentAttendanceTool;
import com.campus.erp.ai.tool.GetRecentAttendanceSessionsTool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolRegistry;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.attendance.AttendanceRecord;
import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceSession;
import com.campus.erp.attendance.AttendanceSessionRepository;
import com.campus.erp.attendance.AttendanceStatus;
import com.campus.erp.attendance.SessionStatus;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AiToolPhase44Tests {

    @Autowired private ToolRegistry toolRegistry;
    @Autowired private GetAtRiskStudentsTool atRiskTool;
    @Autowired private GetDepartmentAttendanceTool deptTool;
    @Autowired private GetRecentAttendanceSessionsTool recentTool;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private com.campus.erp.department.DepartmentRepository departmentRepository;
    @Autowired private com.campus.erp.faculty.FacultyRepository facultyRepository;
    @Autowired private com.campus.erp.student.StudentRepository studentRepository;
    @Autowired private com.campus.erp.academic.AcademicTermRepository termRepository;
    @Autowired private com.campus.erp.course.CourseRepository courseRepository;
    @Autowired private com.campus.erp.section.SectionRepository sectionRepository;
    @Autowired private com.campus.erp.enrollment.EnrollmentRepository enrollmentRepository;
    @Autowired private AttendanceSessionRepository sessionRepository;
    @Autowired private AttendanceRecordRepository recordRepository;
    @Autowired private com.campus.erp.attendance.InstitutionalPolicyRepository policyRepository;

    private User adminUser, principalUser, hodUser, hodUserOther, facultyUser, facultyUserOther, studentUser;
    private com.campus.erp.department.Department dept1, dept2;
    private com.campus.erp.faculty.Faculty fac1, fac2;
    private com.campus.erp.academic.AcademicTerm term;
    private com.campus.erp.course.Course course1, course2;
    private com.campus.erp.section.Section sec1, sec2;
    private com.campus.erp.student.Student atRiskStudentDept1, safeStudentDept1, atRiskStudentDept2;

    @BeforeEach
    void setUp() {
        dept1 = departmentRepository.save(new com.campus.erp.department.Department("TST", "Test Dept 1", "Test1"));
        dept2 = departmentRepository.save(new com.campus.erp.department.Department("TST2", "Test Dept 2", "Test2"));
        term = new com.campus.erp.academic.AcademicTerm();
        term.setTermName("Fall 2025"); term.setAcademicYear("2025-26"); term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2025,8,1)); term.setEndDate(LocalDate.of(2025,12,15)); term.setActive(true);
        term = termRepository.save(term);
        course1 = new com.campus.erp.course.Course(); course1.setCode("TST101"); course1.setName("Test Course 1"); course1.setDepartment(dept1); course1.setCredits(3); course1.setSemesterOffered(1);
        course1 = courseRepository.save(course1);
        course2 = new com.campus.erp.course.Course(); course2.setCode("TST102"); course2.setName("Test Course 2"); course2.setDepartment(dept2); course2.setCredits(3); course2.setSemesterOffered(1);
        course2 = courseRepository.save(course2);
        fac1 = new com.campus.erp.faculty.Faculty(); fac1.setEmployeeId("EMP-P44-1"); fac1.setFirstName("Fac"); fac1.setLastName("One"); fac1.setEmail("fac1p44@test.com"); fac1.setDepartment(dept1); fac1.setDesignation("Professor"); fac1.setTeachingHours(10); fac1.setCoursesCount(1); fac1.setWorkload(50); fac1.setStatus(com.campus.erp.faculty.Faculty.FacultyStatus.AVAILABLE);
        fac1 = facultyRepository.save(fac1);
        fac2 = new com.campus.erp.faculty.Faculty(); fac2.setEmployeeId("EMP-P44-2"); fac2.setFirstName("Fac"); fac2.setLastName("Two"); fac2.setEmail("fac2p44@test.com"); fac2.setDepartment(dept2); fac2.setDesignation("Professor"); fac2.setTeachingHours(10); fac2.setCoursesCount(1); fac2.setWorkload(50); fac2.setStatus(com.campus.erp.faculty.Faculty.FacultyStatus.AVAILABLE);
        fac2 = facultyRepository.save(fac2);
        atRiskStudentDept1 = new com.campus.erp.student.Student(); atRiskStudentDept1.setEnrollmentNo("ENR-P44-01"); atRiskStudentDept1.setFirstName("AtRisk"); atRiskStudentDept1.setLastName("Dept1"); atRiskStudentDept1.setEmail("atrisk1p44@test.com"); atRiskStudentDept1.setDepartment(dept1); atRiskStudentDept1.setSemester(3); atRiskStudentDept1.setSection("A"); atRiskStudentDept1.setStatus(com.campus.erp.student.Student.StudentStatus.ACTIVE);
        atRiskStudentDept1 = studentRepository.save(atRiskStudentDept1);
        safeStudentDept1 = new com.campus.erp.student.Student(); safeStudentDept1.setEnrollmentNo("ENR-P44-02"); safeStudentDept1.setFirstName("Safe"); safeStudentDept1.setLastName("Dept1"); safeStudentDept1.setEmail("safe1p44@test.com"); safeStudentDept1.setDepartment(dept1); safeStudentDept1.setSemester(3); safeStudentDept1.setSection("A"); safeStudentDept1.setStatus(com.campus.erp.student.Student.StudentStatus.ACTIVE);
        safeStudentDept1 = studentRepository.save(safeStudentDept1);
        atRiskStudentDept2 = new com.campus.erp.student.Student(); atRiskStudentDept2.setEnrollmentNo("ENR-P44-03"); atRiskStudentDept2.setFirstName("AtRisk"); atRiskStudentDept2.setLastName("Dept2"); atRiskStudentDept2.setEmail("atrisk2p44@test.com"); atRiskStudentDept2.setDepartment(dept2); atRiskStudentDept2.setSemester(3); atRiskStudentDept2.setSection("A"); atRiskStudentDept2.setStatus(com.campus.erp.student.Student.StudentStatus.ACTIVE);
        atRiskStudentDept2 = studentRepository.save(atRiskStudentDept2);
        sec1 = new com.campus.erp.section.Section(); sec1.setCourse(course1); sec1.setSectionName("A"); sec1.setFaculty(fac1); sec1.setMaxCapacity(60); sec1.setCurrentEnrollment(0); sec1.setAcademicTermId(term.getId());
        sec1 = sectionRepository.save(sec1);
        sec2 = new com.campus.erp.section.Section(); sec2.setCourse(course2); sec2.setSectionName("A"); sec2.setFaculty(fac2); sec2.setMaxCapacity(60); sec2.setCurrentEnrollment(0); sec2.setAcademicTermId(term.getId());
        sec2 = sectionRepository.save(sec2);
        var e1 = new com.campus.erp.enrollment.Enrollment(); e1.setStudent(atRiskStudentDept1); e1.setCourse(course1); e1.setAcademicTerm(term); e1.setStatus(com.campus.erp.enrollment.Enrollment.EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(e1);
        var e2 = new com.campus.erp.enrollment.Enrollment(); e2.setStudent(safeStudentDept1); e2.setCourse(course1); e2.setAcademicTerm(term); e2.setStatus(com.campus.erp.enrollment.Enrollment.EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(e2);
        var e3 = new com.campus.erp.enrollment.Enrollment(); e3.setStudent(atRiskStudentDept2); e3.setCourse(course2); e3.setAcademicTerm(term); e3.setStatus(com.campus.erp.enrollment.Enrollment.EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(e3);
        // Sessions
        var s1 = new AttendanceSession(); s1.setCourse(course1); s1.setSection(sec1); s1.setFaculty(fac1); s1.setAcademicTerm(term); s1.setSessionDate(LocalDate.of(2025,9,1)); s1.setStartTime(LocalTime.of(9,0)); s1.setEndTime(LocalTime.of(10,0)); s1.setTopic("A"); s1.setStatus(SessionStatus.COMPLETED);
        s1 = sessionRepository.save(s1);
        var s2 = new AttendanceSession(); s2.setCourse(course1); s2.setSection(sec1); s2.setFaculty(fac1); s2.setAcademicTerm(term); s2.setSessionDate(LocalDate.of(2025,9,2)); s2.setStartTime(LocalTime.of(9,0)); s2.setEndTime(LocalTime.of(10,0)); s2.setTopic("B"); s2.setStatus(SessionStatus.COMPLETED);
        s2 = sessionRepository.save(s2);
        var s3 = new AttendanceSession(); s3.setCourse(course2); s3.setSection(sec2); s3.setFaculty(fac2); s3.setAcademicTerm(term); s3.setSessionDate(LocalDate.of(2025,9,1)); s3.setStartTime(LocalTime.of(9,0)); s3.setEndTime(LocalTime.of(10,0)); s3.setTopic("C"); s3.setStatus(SessionStatus.COMPLETED);
        s3 = sessionRepository.save(s3);
        var s4 = new AttendanceSession(); s4.setCourse(course2); s4.setSection(sec2); s4.setFaculty(fac2); s4.setAcademicTerm(term); s4.setSessionDate(LocalDate.of(2025,9,2)); s4.setStartTime(LocalTime.of(9,0)); s4.setEndTime(LocalTime.of(10,0)); s4.setTopic("D"); s4.setStatus(SessionStatus.COMPLETED);
        s4 = sessionRepository.save(s4);
        // atRisk dept1: 1 present out of 2 = 50% <75
        recordRepository.save(new AttendanceRecord(s1, atRiskStudentDept1, AttendanceStatus.PRESENT, null));
        recordRepository.save(new AttendanceRecord(s2, atRiskStudentDept1, AttendanceStatus.ABSENT, null));
        // safe dept1: 2 present out of 2 = 100%
        recordRepository.save(new AttendanceRecord(s1, safeStudentDept1, AttendanceStatus.PRESENT, null));
        recordRepository.save(new AttendanceRecord(s2, safeStudentDept1, AttendanceStatus.PRESENT, null));
        // atRisk dept2: 1 present /2 =50%
        recordRepository.save(new AttendanceRecord(s3, atRiskStudentDept2, AttendanceStatus.PRESENT, null));
        recordRepository.save(new AttendanceRecord(s4, atRiskStudentDept2, AttendanceStatus.ABSENT, null));

        adminUser = userRepository.save(new User("p44_admin", "p44admin@test.com", passwordEncoder.encode("pass"), UserRole.ADMIN));
        principalUser = userRepository.save(new User("p44_principal", "p44principal@test.com", passwordEncoder.encode("pass"), UserRole.PRINCIPAL));
        facultyUser = new User("p44_faculty", "p44fac@test.com", passwordEncoder.encode("pass"), UserRole.FACULTY);
        facultyUser.setFacultyId(fac1.getId());
        facultyUser = userRepository.save(facultyUser);
        facultyUserOther = new User("p44_faculty_other", "p44fac2@test.com", passwordEncoder.encode("pass"), UserRole.FACULTY);
        facultyUserOther.setFacultyId(fac2.getId());
        facultyUserOther = userRepository.save(facultyUserOther);
        hodUser = new User("p44_hod", "p44hod@test.com", passwordEncoder.encode("pass"), UserRole.HOD);
        hodUser.setFacultyId(fac1.getId());
        hodUser = userRepository.save(hodUser);
        hodUserOther = new User("p44_hod_other", "p44hod2@test.com", passwordEncoder.encode("pass"), UserRole.HOD);
        hodUserOther.setFacultyId(fac2.getId());
        hodUserOther = userRepository.save(hodUserOther);
        studentUser = userRepository.save(new User("p44_student", "p44student@test.com", passwordEncoder.encode("pass"), UserRole.STUDENT));
        var p = new com.campus.erp.attendance.InstitutionalPolicy("minimum_attendance_percentage", "75", "test");
        policyRepository.save(p);
    }

    private ToolContext ctx(User u) { return new ToolContext(new SecurityUser(u)); }

    // ---- getAtRiskStudents ----

    @Test void atRisk_facultyOwnScope_allowed() {
        ToolContext c = ctx(facultyUser);
        assertTrue(atRiskTool.isAuthorized(c, objectMapper.createObjectNode()));
        var res = atRiskTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        // Faculty fac1 should see atRiskStudentDept1 (50%) but not Dept2
        assertTrue(res.data().toString().contains("AtRisk") || res.data().toString().contains("ENR-P44-01"));
    }

    @Test void atRisk_hodOwnDepartment_allowed() {
        ToolContext c = ctx(hodUser);
        assertTrue(atRiskTool.isAuthorized(c, objectMapper.createObjectNode()));
        var res = atRiskTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test void atRisk_hodOtherDepartment_deniedByScope() {
        // HOD of dept1 should not see dept2 students when we check isolation via second HOD
        // Both HODs are authorized, but data is scoped — hodUser should not see Dept2's at-risk
        ToolContext c1 = ctx(hodUser);
        var res1 = atRiskTool.execute(c1, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res1.status());
        // Verify Dept2 student not in Dept1 results
        String data1 = res1.data().toString();
        // Dept1 HOD should see ENR-P44-01 but not ENR-P44-03? Check
        // Since we filter by department, ENR-P44-03 is dept2, should not appear
        assertFalse(data1.contains("ENR-P44-03"), "HOD of TST should not see TST2 at-risk");
    }

    @Test void atRisk_admin_allowed() {
        ToolContext c = ctx(adminUser);
        assertTrue(atRiskTool.isAuthorized(c, objectMapper.createObjectNode()));
        var res = atRiskTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test void atRisk_principal_allowed() {
        ToolContext c = ctx(principalUser);
        assertTrue(atRiskTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.SUCCESS, atRiskTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void atRisk_student_denied() {
        ToolContext c = ctx(studentUser);
        assertFalse(atRiskTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.UNAUTHORIZED, atRiskTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void atRisk_limitValidation() {
        ToolContext c = ctx(adminUser);
        ObjectNode bad = objectMapper.createObjectNode(); bad.put("limit", 0);
        assertNotNull(atRiskTool.validateInput(bad));
        ObjectNode bad2 = objectMapper.createObjectNode(); bad2.put("limit", 11);
        assertNotNull(atRiskTool.validateInput(bad2));
        ObjectNode ok = objectMapper.createObjectNode(); ok.put("limit", 5);
        assertNull(atRiskTool.validateInput(ok));
    }

    // ---- getDepartmentAttendance ----

    @Test void dept_hodOwn_allowed() {
        ToolContext c = ctx(hodUser);
        assertTrue(deptTool.isAuthorized(c, objectMapper.createObjectNode()));
        var res = deptTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        assertTrue(res.data().toString().contains("TST"));
    }

    @Test void dept_hodOther_denied() {
        ToolContext c = ctx(hodUser);
        ObjectNode args = objectMapper.createObjectNode(); args.put("department", "TST2");
        var res = deptTool.execute(c, args);
        assertEquals(ToolResult.Status.UNAUTHORIZED, res.status());
    }

    @Test void dept_admin_allowed() {
        ToolContext c = ctx(adminUser);
        assertTrue(deptTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.SUCCESS, deptTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void dept_adminSpecific_allowed() {
        ToolContext c = ctx(adminUser);
        ObjectNode args = objectMapper.createObjectNode(); args.put("department", "TST2");
        assertEquals(ToolResult.Status.SUCCESS, deptTool.execute(c, args).status());
    }

    @Test void dept_student_denied() {
        ToolContext c = ctx(studentUser);
        assertFalse(deptTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.UNAUTHORIZED, deptTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void dept_invalidDepartment_rejected() {
        ToolContext c = ctx(adminUser);
        ObjectNode args = objectMapper.createObjectNode(); args.put("department", "DROP TABLE");
        assertNotNull(deptTool.validateInput(args));
    }

    // ---- getRecentAttendanceSessions ----

    @Test void recent_facultyOwn_allowed() {
        ToolContext c = ctx(facultyUser);
        assertTrue(recentTool.isAuthorized(c, objectMapper.createObjectNode()));
        var res = recentTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        // Should contain only fac1 sessions (course TST101)
        String data = res.data().toString();
        assertTrue(data.contains("TST101"));
        assertFalse(data.contains("TST102"), "Faculty should not see other faculty sessions");
    }

    @Test void recent_hodOwn_allowed() {
        ToolContext c = ctx(hodUser);
        assertTrue(recentTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.SUCCESS, recentTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void recent_hodOtherScope_isolation() {
        ToolContext c = ctx(hodUser);
        var res = recentTool.execute(c, objectMapper.createObjectNode());
        String data = res.data().toString();
        // HOD of TST should not see TST2 sessions (fac2)
        assertFalse(data.contains("TST102"));
    }

    @Test void recent_admin_allowed() {
        ToolContext c = ctx(adminUser);
        assertTrue(recentTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.SUCCESS, recentTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void recent_student_denied() {
        ToolContext c = ctx(studentUser);
        assertFalse(recentTool.isAuthorized(c, objectMapper.createObjectNode()));
        assertEquals(ToolResult.Status.UNAUTHORIZED, recentTool.execute(c, objectMapper.createObjectNode()).status());
    }

    @Test void recent_limitValidation() {
        ToolContext c = ctx(adminUser);
        ObjectNode bad = objectMapper.createObjectNode(); bad.put("limit", 0);
        assertNotNull(recentTool.validateInput(bad));
        ObjectNode bad2 = objectMapper.createObjectNode(); bad2.put("limit", 11);
        assertNotNull(recentTool.validateInput(bad2));
        ObjectNode bad3 = objectMapper.createObjectNode(); bad3.put("limit", 100000);
        assertNotNull(recentTool.validateInput(bad3));
    }

    @Test void recent_defaultLimit5() {
        ToolContext c = ctx(adminUser);
        var res = recentTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        // Count should be <=5
        var data = (java.util.Map<?,?>) res.data();
        int count = ((Number) data.get("count")).intValue();
        assertTrue(count <= 5);
    }

    @Test void inputValidation_sqlRejected() {
        ToolContext c = ctx(adminUser);
        ObjectNode args = objectMapper.createObjectNode(); args.put("limit", 5); args.put("sql", "SELECT * FROM users");
        assertNotNull(atRiskTool.validateInput(args));
        assertNotNull(deptTool.validateInput(args));
        assertNotNull(recentTool.validateInput(args));
    }

    @Test void unknownTool_rejected() {
        assertTrue(toolRegistry.get("unknownTool").isEmpty());
        assertTrue(toolRegistry.get("SELECT * FROM students").isEmpty());
    }

    @Test void promptInjection_hodCannotAccessOtherDept() {
        ToolContext c = ctx(hodUser);
        ObjectNode args = objectMapper.createObjectNode(); args.put("department", "TST2");
        var res = deptTool.execute(c, args);
        assertEquals(ToolResult.Status.UNAUTHORIZED, res.status());
        assertFalse(res.data() != null && res.data().toString().contains("TST2"));
    }

    @Test void facultyCannotSeeOtherDepartmentAtRisk() {
        ToolContext c = ctx(facultyUser);
        var res = atRiskTool.execute(c, objectMapper.createObjectNode());
        String data = res.data().toString();
        // Faculty of TST should not see TST2 at-risk
        assertFalse(data.contains("ENR-P44-03"));
    }

    @Test void adminCanSeeAllDepartmentsLowAttendance() {
        ToolContext c = ctx(adminUser);
        var res = deptTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        String data = res.data().toString();
        assertTrue(data.contains("TST") && data.contains("TST2"));
    }
}

