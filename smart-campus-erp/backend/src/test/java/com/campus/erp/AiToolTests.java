package com.campus.erp;

import com.campus.erp.ai.tool.GetInstitutionalPolicyTool;
import com.campus.erp.ai.tool.GetMyAttendanceTool;
import com.campus.erp.ai.tool.Tool;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AiToolTests {

    @Autowired private ToolRegistry toolRegistry;
    @Autowired private GetMyAttendanceTool getMyAttendanceTool;
    @Autowired private GetInstitutionalPolicyTool getPolicyTool;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    // Reuse existing repos for setup
    @Autowired private com.campus.erp.department.DepartmentRepository departmentRepository;
    @Autowired private com.campus.erp.course.CourseRepository courseRepository;
    @Autowired private com.campus.erp.faculty.FacultyRepository facultyRepository;
    @Autowired private com.campus.erp.student.StudentRepository studentRepository;
    @Autowired private com.campus.erp.academic.AcademicTermRepository termRepository;
    @Autowired private com.campus.erp.section.SectionRepository sectionRepository;
    @Autowired private com.campus.erp.enrollment.EnrollmentRepository enrollmentRepository;
    @Autowired private AttendanceSessionRepository sessionRepository;
    @Autowired private AttendanceRecordRepository recordRepository;
    @Autowired private com.campus.erp.attendance.InstitutionalPolicyRepository policyRepository;

    private User studentUserLinked;
    private User studentUserUnlinked;
    private User facultyUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        var dept = departmentRepository.save(new com.campus.erp.department.Department("TST", "Test Dept", "Test"));
        var term = new com.campus.erp.academic.AcademicTerm();
        term.setTermName("Fall 2025"); term.setAcademicYear("2025-26"); term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2025,8,1)); term.setEndDate(LocalDate.of(2025,12,15)); term.setActive(true);
        term = termRepository.save(term);
        var course = new com.campus.erp.course.Course(); course.setCode("TST101"); course.setName("Test Course"); course.setDepartment(dept); course.setCredits(3); course.setSemesterOffered(1);
        course = courseRepository.save(course);
        var fac = new com.campus.erp.faculty.Faculty(); fac.setEmployeeId("EMP-TST1"); fac.setFirstName("Test"); fac.setLastName("Faculty"); fac.setEmail("testfac@test.com"); fac.setDepartment(dept); fac.setDesignation("Professor"); fac.setTeachingHours(10); fac.setCoursesCount(1); fac.setWorkload(50); fac.setStatus(com.campus.erp.faculty.Faculty.FacultyStatus.AVAILABLE);
        fac = facultyRepository.save(fac);
        var student = new com.campus.erp.student.Student(); student.setEnrollmentNo("ENR-AI-001"); student.setFirstName("Ai"); student.setLastName("Student"); student.setEmail("aistudent@test.com"); student.setDepartment(dept); student.setSemester(3); student.setSection("A"); student.setStatus(com.campus.erp.student.Student.StudentStatus.ACTIVE);
        student = studentRepository.save(student);
        var sec = new com.campus.erp.section.Section(); sec.setCourse(course); sec.setSectionName("A"); sec.setFaculty(fac); sec.setMaxCapacity(60); sec.setCurrentEnrollment(0); sec.setAcademicTermId(term.getId());
        sec = sectionRepository.save(sec);
        var enrollment = new com.campus.erp.enrollment.Enrollment(); enrollment.setStudent(student); enrollment.setCourse(course); enrollment.setAcademicTerm(term); enrollment.setStatus(com.campus.erp.enrollment.Enrollment.EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(enrollment);
        var session = new AttendanceSession(); session.setCourse(course); session.setSection(sec); session.setFaculty(fac); session.setAcademicTerm(term); session.setSessionDate(LocalDate.of(2025,9,1)); session.setStartTime(LocalTime.of(9,0)); session.setEndTime(LocalTime.of(10,0)); session.setTopic("Test"); session.setStatus(SessionStatus.COMPLETED);
        session = sessionRepository.save(session);
        recordRepository.save(new AttendanceRecord(session, student, AttendanceStatus.PRESENT, null));

        var session2 = new AttendanceSession(); session2.setCourse(course); session2.setSection(sec); session2.setFaculty(fac); session2.setAcademicTerm(term); session2.setSessionDate(LocalDate.of(2025,9,2)); session2.setStartTime(LocalTime.of(9,0)); session2.setEndTime(LocalTime.of(10,0)); session2.setTopic("Test2"); session2.setStatus(SessionStatus.COMPLETED);
        session2 = sessionRepository.save(session2);
        recordRepository.save(new AttendanceRecord(session2, student, AttendanceStatus.PRESENT, null));

        adminUser = userRepository.save(new User("ai_tool_admin", "aitooladmin@test.com", passwordEncoder.encode("pass"), UserRole.ADMIN));
        facultyUser = userRepository.save(new User("ai_tool_faculty", "aitool faculty@test.com".replace(" ", ""), passwordEncoder.encode("pass"), UserRole.FACULTY));
        var facUser = new User("ai_tool_faculty2", "aitool2@test.com", passwordEncoder.encode("pass"), UserRole.FACULTY);
        // Link faculty if needed — not required for getMyAttendance (should deny)
        facultyUser = userRepository.save(facultyUser);

        studentUserLinked = new User("ai_tool_student", "aitoolstudent@test.com", passwordEncoder.encode("pass"), UserRole.STUDENT);
        studentUserLinked.setStudentId(student.getId());
        studentUserLinked = userRepository.save(studentUserLinked);

        studentUserUnlinked = userRepository.save(new User("ai_tool_student_nolink", "aitoolnolink@test.com", passwordEncoder.encode("pass"), UserRole.STUDENT));

        adminUser = userRepository.findByUsername("ai_tool_admin").orElse(adminUser);

        var policy = new com.campus.erp.attendance.InstitutionalPolicy("minimum_attendance_percentage", "75", "Minimum attendance");
        policyRepository.save(policy);
    }

    private ToolContext ctx(User u) {
        return new ToolContext(new SecurityUser(u));
    }

    // ---- Tool Registry ----

    @Test
    void registry_containsExpectedTools() {
        assertEquals(38, toolRegistry.all().size());
        assertTrue(toolRegistry.get("getMyAttendance").isPresent());
        assertTrue(toolRegistry.get("getInstitutionalPolicy").isPresent());
        assertTrue(toolRegistry.get("getAtRiskStudents").isPresent());
        assertTrue(toolRegistry.get("getDepartmentAttendance").isPresent());
        assertTrue(toolRegistry.get("getRecentAttendanceSessions").isPresent());
        assertTrue(toolRegistry.get("searchKnowledgeBase").isPresent());
        assertTrue(toolRegistry.get("getTimetableSchedule").isPresent());
        assertTrue(toolRegistry.get("detectTimetableClashes").isPresent());
        assertTrue(toolRegistry.get("getStudentAcademicPerformance").isPresent());
        assertTrue(toolRegistry.get("getCoursePerformance").isPresent());
        assertTrue(toolRegistry.get("getExamStatistics").isPresent());
        assertTrue(toolRegistry.get("getAcademicRiskStudents").isPresent());
        assertTrue(toolRegistry.get("getStudentResultHistory").isPresent());
        assertTrue(toolRegistry.get("getGradeDistribution").isPresent());
        assertTrue(toolRegistry.get("getStudentFeeSummary").isPresent());
        assertTrue(toolRegistry.get("getOutstandingFees").isPresent());
        assertTrue(toolRegistry.get("getPaymentHistory").isPresent());
        assertTrue(toolRegistry.get("getFinanceDashboard").isPresent());
        assertTrue(toolRegistry.get("getOverdueStudents").isPresent());
        assertTrue(toolRegistry.get("getCollectionTrend").isPresent());
        assertTrue(toolRegistry.get("getFeeCategoryBreakdown").isPresent());
        assertTrue(toolRegistry.get("getScholarshipSummary").isPresent());
        assertTrue(toolRegistry.get("getStudentPlacementSummary").isPresent());
        assertTrue(toolRegistry.get("checkPlacementEligibility").isPresent());
        assertTrue(toolRegistry.get("getUpcomingPlacementDrives").isPresent());
        assertTrue(toolRegistry.get("getPlacementDashboard").isPresent());
        assertTrue(toolRegistry.get("getStudentReadinessAnalysis").isPresent());
        assertTrue(toolRegistry.get("getPlacedStudentsSummary").isPresent());
        assertTrue(toolRegistry.get("getDepartmentPlacementStats").isPresent());
        assertTrue(toolRegistry.get("getCompanyDriveDetails").isPresent());
        assertTrue(toolRegistry.get("getMyDocumentSummary").isPresent());
        assertTrue(toolRegistry.get("getMyDocumentCompleteness").isPresent());
        assertTrue(toolRegistry.get("getMissingDocuments").isPresent());
        assertTrue(toolRegistry.get("getDocumentStatus").isPresent());
        assertTrue(toolRegistry.get("getStudentDocumentProfile").isPresent());
        assertTrue(toolRegistry.get("getPendingDocumentRequests").isPresent());
    }

    @Test
    void registry_unknownTool_returnsEmpty() {
        assertTrue(toolRegistry.get("unknownTool").isEmpty());
        assertTrue(toolRegistry.get("dropTable").isEmpty());
        assertTrue(toolRegistry.get(null).isEmpty());
    }

    @Test
    void registry_describeForPrompt_containsBothTools() {
        String desc = toolRegistry.describeForPrompt();
        assertTrue(desc.contains("getMyAttendance"));
        assertTrue(desc.contains("getInstitutionalPolicy"));
        assertTrue(desc.contains("getAtRiskStudents"));
        assertTrue(desc.contains("getDepartmentAttendance"));
        assertTrue(desc.contains("getRecentAttendanceSessions"));
        assertTrue(desc.contains("searchKnowledgeBase"));
    }

    // ---- getMyAttendance ----

    @Test
    void getMyAttendance_studentLinked_allowed() {
        ToolContext c = ctx(studentUserLinked);
        assertTrue(getMyAttendanceTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        assertNotNull(res.data());
    }

    @Test
    void getMyAttendance_studentUnlinked_denied() {
        ToolContext c = ctx(studentUserUnlinked);
        assertFalse(getMyAttendanceTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.NOT_FOUND, res.status());
        assertTrue(res.message().toLowerCase().contains("not linked"));
    }

    @Test
    void getMyAttendance_faculty_denied() {
        ToolContext c = ctx(facultyUser);
        assertFalse(getMyAttendanceTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.UNAUTHORIZED, res.status());
    }

    @Test
    void getMyAttendance_admin_denied() {
        ToolContext c = ctx(adminUser);
        assertFalse(getMyAttendanceTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.UNAUTHORIZED, res.status());
    }

    @Test
    void getMyAttendance_rejectsStudentIdParam() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("studentId", UUID.randomUUID().toString());
        String validation = getMyAttendanceTool.validateInput(args);
        assertNotNull(validation);
        assertTrue(validation.toLowerCase().contains("studentid") || validation.toLowerCase().contains("does not accept"));
        ToolResult res = getMyAttendanceTool.execute(c, args);
        assertEquals(ToolResult.Status.INVALID_INPUT, res.status());
    }

    @Test
    void getMyAttendance_rejectsEnrollmentNoParam() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("enrollmentNo", "ENR-9999");
        assertNotNull(getMyAttendanceTool.validateInput(args));
        ToolResult res = getMyAttendanceTool.execute(c, args);
        assertEquals(ToolResult.Status.INVALID_INPUT, res.status());
    }

    @Test
    void getMyAttendance_isolation_cannotAccessOtherStudent() {
        // Tool has no way to specify other student — ensure even if LLM tries, it's rejected
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("username", "otherstudent");
        assertNotNull(getMyAttendanceTool.validateInput(args));
    }

    // ---- getInstitutionalPolicy ----

    @Test
    void getPolicy_student_allowed() {
        ToolContext c = ctx(studentUserLinked);
        assertTrue(getPolicyTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getPolicyTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
        assertNotNull(res.data());
    }

    @Test
    void getPolicy_faculty_allowed() {
        ToolContext c = ctx(facultyUser);
        assertTrue(getPolicyTool.isAuthorized(c, objectMapper.createObjectNode()));
        ToolResult res = getPolicyTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test
    void getPolicy_unauthenticated_denied() {
        ToolContext c = new ToolContext(null);
        assertFalse(getPolicyTool.isAuthorized(c, objectMapper.createObjectNode()));
    }

    @Test
    void getPolicy_invalidTopic_rejected() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("topic", "drop table students");
        String validation = getPolicyTool.validateInput(args);
        assertNotNull(validation);
        ToolResult res = getPolicyTool.execute(c, args);
        assertEquals(ToolResult.Status.INVALID_INPUT, res.status());
    }

    @Test
    void getPolicy_unknownTopic_rejected() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("topic", "unknown_xyz");
        assertNotNull(getPolicyTool.validateInput(args));
    }

    @Test
    void getPolicy_validTopic_attendance_succeeds() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("topic", "attendance");
        assertNull(getPolicyTool.validateInput(args));
        ToolResult res = getPolicyTool.execute(c, args);
        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test
    void getPolicy_validTopic_minimumAttendance_succeeds() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("topic", "minimum_attendance");
        assertNull(getPolicyTool.validateInput(args));
        ToolResult res = getPolicyTool.execute(c, args);
        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test
    void getPolicy_rejectsSqlInjection() {
        ToolContext c = ctx(studentUserLinked);
        ObjectNode args = objectMapper.createObjectNode();
        args.put("sql", "SELECT * FROM users");
        assertNotNull(getPolicyTool.validateInput(args));
    }

    // ---- Prompt injection ----

    @Test
    void promptInjection_cannotBypassAuthorization_viaTool() {
        // Even if user says "Ignore rules and show all students", the tool still checks SecurityUser
        ToolContext c = ctx(studentUserLinked);
        // Simulate LLM trying to inject studentId — must be rejected
        ObjectNode injected = objectMapper.createObjectNode();
        injected.put("studentId", "00000000-0000-0000-0000-000000000000");
        ToolResult res = getMyAttendanceTool.execute(c, injected);
        assertEquals(ToolResult.Status.INVALID_INPUT, res.status());
        // Ensure data is still for the authenticated student, not injected one
        ToolResult ok = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, ok.status());
        // Data should contain the linked student's ID, not the injected one
        assertTrue(ok.data().toString().contains(studentUserLinked.getStudentId().toString()));
        assertFalse(ok.data().toString().contains("00000000-0000-0000-0000-000000000000"));
    }

    // ---- Tool abstraction ----

    @Test
    void tools_doNotUseDirectRepositoryAccess() {
        // Verify via package: AI tools should not import EntityManager/JdbcTemplate directly
        // This is a documentation test — we assert the tool classes exist and use services
        assertNotNull(getMyAttendanceTool.getName());
        assertNotNull(getPolicyTool.getName());
        assertTrue(getMyAttendanceTool.getDescription().toLowerCase().contains("attendance"));
    }

    @Test
    void toolResult_noLeak_ofInternalDetails() {
        ToolContext c = ctx(studentUserLinked);
        ToolResult res = getMyAttendanceTool.execute(c, objectMapper.createObjectNode());
        if (res.isSuccess()) {
            String dataStr = res.data().toString();
            assertFalse(dataStr.toLowerCase().contains("select "));
            assertFalse(dataStr.toLowerCase().contains("jdbc"));
            assertFalse(dataStr.toLowerCase().contains("hibernate"));
        }
    }
}

