package com.campus.erp;

import com.campus.erp.auth.*;
import com.campus.erp.auth.MfaController.RecoveryCodesResponse;
import com.campus.erp.department.DepartmentController;
import com.campus.erp.department.DepartmentService;
import com.campus.erp.faculty.FacultyController;
import com.campus.erp.faculty.FacultyService;
import com.campus.erp.student.StudentController;
import com.campus.erp.student.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("security-test")
class SecurityTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private UserRepository userRepository;
    @Autowired private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @Autowired private AuthSessionService authSessionService;
    @Autowired private AuthSessionRepository authSessionRepository;
    @Autowired private MfaService mfaService;
    @Autowired private MfaRecoveryCodeRepository mfaRecoveryCodeRepository;
    @Autowired private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @MockitoBean private StudentService studentService;
    @MockitoBean private FacultyService facultyService;
    @MockitoBean private DepartmentService departmentService;

    @BeforeEach
    void setUp() {
        mfaRecoveryCodeRepository.deleteAll();
        userRepository.deleteAll();

        User adminUser = new User("secadmin", "secadmin@test.com",
            passwordEncoder.encode("adminpass"), UserRole.ADMIN);
        userRepository.save(adminUser);

        User studentUser = new User("secstudent", "secstudent@test.com",
            passwordEncoder.encode("studentpass"), UserRole.STUDENT);
        userRepository.save(studentUser);

        when(studentService.list(any(), any(), any(), any(), any(), any()))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));
        when(facultyService.list(any(), any(), any(), any()))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));
        when(departmentService.list(any(), any()))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));
    }

    @Test
    void unauthenticatedAccessToStudentsReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void unauthenticatedAccessToFacultyReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/faculty"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void unauthenticatedAccessToDepartmentsReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/departments"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void authLoginEndpointIsPublic() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secadmin\",\"password\":\"adminpass\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("ADMIN"))
            .andExpect(result -> {
                var access = result.getResponse().getCookie("campus_access");
                var refresh = result.getResponse().getCookie("campus_refresh");
                org.junit.jupiter.api.Assertions.assertNotNull(access);
                org.junit.jupiter.api.Assertions.assertNotNull(refresh);
                org.junit.jupiter.api.Assertions.assertTrue(access.isHttpOnly());
                org.junit.jupiter.api.Assertions.assertTrue(refresh.isHttpOnly());
            });
    }

    @Test
    void authMeEndpointReturns401WithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void validAdminTokenAllowsAccessToStudents() throws Exception {
        User adminUser = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(adminUser);

        mockMvc.perform(get("/api/v1/students")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void validAdminTokenAllowsAccessToFaculty() throws Exception {
        User adminUser = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(adminUser);

        mockMvc.perform(get("/api/v1/faculty")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void studentCannotMutateCourseDepartmentOrFacultyCatalogs() throws Exception {
        User student = userRepository.findByUsername("secstudent").orElseThrow();
        String token = jwtService.generateAccessToken(student);
        String origin = "http://localhost:5173";
        String departmentId = UUID.randomUUID().toString();
        String facultyId = UUID.randomUUID().toString();
        String courseId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/courses")
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"code":"SEC101","name":"Security Test Course","credits":3,"departmentId":"%s"}
                    """.formatted(departmentId)))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/courses/" + courseId)
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/departments")
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"SEC\",\"name\":\"Security Test Department\"}"))
            .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/departments/" + departmentId)
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Changed Department\"}"))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/departments/" + departmentId)
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/faculty")
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"employeeId":"SEC-F1","firstName":"Test","lastName":"Faculty","email":"sec-f1@example.test","departmentId":"%s"}
                    """.formatted(departmentId)))
            .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/faculty/" + facultyId)
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Changed\"}"))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/faculty/" + facultyId)
                .header("Authorization", "Bearer " + token)
                .header("Origin", origin))
            .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotMutateStudentDirectory() throws Exception {
        User student = userRepository.findByUsername("secstudent").orElseThrow();
        String token = jwtService.generateAccessToken(student);
        String origin = "http://localhost:5173";
        String studentId = UUID.randomUUID().toString();
        String payload = """
            {"enrollmentNo":"SEC-001","firstName":"Synthetic","lastName":"Student","email":"synthetic@example.test","departmentId":"%s","semester":1,"section":"A"}
            """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/students").header("Authorization", "Bearer " + token)
                .header("Origin", origin).contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/students/" + studentId).header("Authorization", "Bearer " + token)
                .header("Origin", origin).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/students/" + studentId).header("Authorization", "Bearer " + token)
                .header("Origin", origin))
            .andExpect(status().isForbidden());
    }

    @Test
    void facultyCannotReadInstitutionWideFinancialRecords() throws Exception {
        User faculty = userRepository.save(new User("finance_faculty", "finance-faculty@test.com",
            passwordEncoder.encode("pass"), UserRole.FACULTY));
        String token = jwtService.generateAccessToken(faculty);

        mockMvc.perform(get("/api/v1/payments").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/invoices/" + UUID.randomUUID()).header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/fees/assignments/" + UUID.randomUUID()).header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/receipts/number/REC-PRIVATE").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/scholarships/student/" + UUID.randomUUID())
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/finance/students/" + UUID.randomUUID())
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/finance/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotListInstitutionWidePayments() throws Exception {
        User student = userRepository.findByUsername("secstudent").orElseThrow();
        String token = jwtService.generateAccessToken(student);

        mockMvc.perform(get("/api/v1/payments").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotReadAttendanceImportRecords() throws Exception {
        User student = userRepository.findByUsername("secstudent").orElseThrow();
        String token = jwtService.generateAccessToken(student);

        mockMvc.perform(get("/api/v1/attendance/import").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void facultyCannotReadInstitutionWideRiskOrUnscopedTranscriptData() throws Exception {
        User faculty = userRepository.save(new User("exam_faculty", "exam-faculty@test.com",
            passwordEncoder.encode("pass"), UserRole.FACULTY));
        String token = jwtService.generateAccessToken(faculty);

        mockMvc.perform(get("/api/v1/results/analytics/risk-students")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/results/student/" + UUID.randomUUID())
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                .header("Authorization", "Bearer invalidtoken123"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshTokenCannotAuthenticateApiRequests() throws Exception {
        User user = userRepository.findByUsername("secadmin").orElseThrow();
        String refreshToken = jwtService.generateRefreshToken(user);
        mockMvc.perform(get("/api/v1/students").header("Authorization", "Bearer " + refreshToken))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void authRefreshEndpointIsPublic() throws Exception {
        User user = new User("refreshtest", "refresh@test.com",
            passwordEncoder.encode("pass"), UserRole.ADMIN);
        user = userRepository.save(user);
        UUID sessionId = authSessionService.newSessionId();
        String refreshToken = jwtService.generateRefreshToken(user, sessionId);
        authSessionService.create(user, sessionId, refreshToken, jwtService.extractExpiration(refreshToken).toInstant());

        mockMvc.perform(post("/api/v1/auth/refresh")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
            .andExpect(status().isOk())
            .andExpect(result -> org.junit.jupiter.api.Assertions.assertNotNull(
                    result.getResponse().getCookie("campus_access")));
    }

    @Test
    void refreshTokensRotateAndReuseRevokesTheSessionFamily() throws Exception {
        var login = mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secadmin\",\"password\":\"adminpass\"}"))
            .andExpect(status().isOk())
            .andReturn();
        String initialRefreshToken = login.getResponse().getCookie("campus_refresh").getValue();

        var refreshed = mockMvc.perform(post("/api/v1/auth/refresh")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RefreshTokenRequest(initialRefreshToken))))
            .andExpect(status().isOk())
            .andReturn();
        String rotatedRefreshToken = refreshed.getResponse().getCookie("campus_refresh").getValue();
        org.junit.jupiter.api.Assertions.assertNotEquals(initialRefreshToken, rotatedRefreshToken);

        mockMvc.perform(post("/api/v1/auth/refresh")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RefreshTokenRequest(initialRefreshToken))))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/students").cookie(refreshed.getResponse().getCookie("campus_access")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void usersCanListAndRevokeAllTheirOwnSessions() throws Exception {
        var login = mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secadmin\",\"password\":\"adminpass\"}"))
            .andExpect(status().isOk())
            .andReturn();
        var accessCookie = login.getResponse().getCookie("campus_access");

        mockMvc.perform(get("/api/v1/auth/sessions").cookie(accessCookie))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").exists())
            .andExpect(jsonPath("$[0].expiresAt").exists());

        mockMvc.perform(post("/api/v1/auth/logout-all").header("Origin", "http://localhost:5173").cookie(accessCookie))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.revokedSessions").value(1));

        mockMvc.perform(get("/api/v1/students").cookie(accessCookie))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void adminsCanDisableAccountsAndIssueOneTimePasswordResets() throws Exception {
        User managed = userRepository.save(new User("managed", "managed@test.com",
                passwordEncoder.encode("Managed!Password123"), UserRole.STUDENT));
        User admin = userRepository.findByUsername("secadmin").orElseThrow();
        String adminToken = jwtService.generateAccessToken(admin);

        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.username == 'managed')].passwordHash").doesNotExist());

        mockMvc.perform(patch("/api/v1/admin/users/{id}/status", managed.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"enabled\":false}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.enabled").value(false));

        mockMvc.perform(post("/api/v1/admin/users/{id}/reset-password", managed.getId())
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.temporaryPassword").isNotEmpty())
            .andExpect(jsonPath("$.requiresPasswordChange").value(true));

        mockMvc.perform(patch("/api/v1/admin/users/{id}/status", managed.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"enabled\":true}"))
            .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertTrue(userRepository.findById(managed.getId()).orElseThrow().mustChangePassword());
    }

    @Test
    void bulkAccountImportPreviewsRowsAndCommitsAtomically() throws Exception {
        User admin = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(admin);
        byte[] csv = ("username,email,role,studentId,facultyId\n"
                + "bulkadmin,bulkadmin@test.edu,ADMIN,,\n"
                + "bulkprincipal,bulkprincipal@test.edu,PRINCIPAL,,\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        MockMultipartFile dryRunFile = new MockMultipartFile("file", "accounts.csv", "text/csv", csv);

        mockMvc.perform(multipart("/api/v1/admin/users/bulk-import")
                .file(dryRunFile).param("dryRun", "true")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dryRun").value(true))
            .andExpect(jsonPath("$.validCount").value(2))
            .andExpect(jsonPath("$.createdCount").value(0));
        org.junit.jupiter.api.Assertions.assertFalse(userRepository.existsByUsername("bulkadmin"));

        mockMvc.perform(multipart("/api/v1/admin/users/bulk-import")
                .file(new MockMultipartFile("file", "accounts.csv", "text/csv", csv))
                .param("dryRun", "false")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.createdCount").value(2))
            .andExpect(jsonPath("$.createdUsers[0].temporaryPassword").isNotEmpty())
            .andExpect(jsonPath("$.createdUsers[0].requiresPasswordChange").value(true));

        byte[] invalidCsv = ("username,email,role,studentId,facultyId\n"
                + "rollbackuser,rollback@test.edu,ADMIN,,\n"
                + "secadmin,duplicate@test.edu,ADMIN,,\n").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        mockMvc.perform(multipart("/api/v1/admin/users/bulk-import")
                .file(new MockMultipartFile("file", "invalid.csv", "text/csv", invalidCsv))
                .param("dryRun", "false")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.createdCount").value(0))
            .andExpect(jsonPath("$.rows[1].valid").value(false));
        org.junit.jupiter.api.Assertions.assertFalse(userRepository.existsByUsername("rollbackuser"));
    }

    @Test
    void bulkAccountImportAcceptsXlsxWorkbooks() throws Exception {
        byte[] workbookBytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Accounts");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("username");
            header.createCell(1).setCellValue("email");
            header.createCell(2).setCellValue("role");
            var account = sheet.createRow(1);
            account.createCell(0).setCellValue("xlsxadmin");
            account.createCell(1).setCellValue("xlsxadmin@test.edu");
            account.createCell(2).setCellValue("ADMIN");
            workbook.write(output);
            workbookBytes = output.toByteArray();
        }
        String token = jwtService.generateAccessToken(userRepository.findByUsername("secadmin").orElseThrow());
        mockMvc.perform(multipart("/api/v1/admin/users/bulk-import")
                .file(new MockMultipartFile("file", "accounts.xlsx",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", workbookBytes))
                .param("dryRun", "true").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.dryRun").value(true))
            .andExpect(jsonPath("$.validCount").value(1))
            .andExpect(jsonPath("$.rows[0].username").value("xlsxadmin"));
    }

    @Test
    void loginProgressivelyLocksAccountAndSourceAfterRepeatedFailures() throws Exception {
        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post("/api/v1/auth/login")
                    .header("Origin", "http://localhost:5173")
                    .with(request -> { request.setRemoteAddr("203.0.113.77"); return request; })
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"secstudent\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .with(request -> { request.setRemoteAddr("203.0.113.77"); return request; })
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secstudent\",\"password\":\"wrong-password\"}"))
            .andExpect(status().isTooManyRequests());
    }

    @Test
    void idleSessionsAreRevokedForApiRequestsAndRefresh() {
        User admin = userRepository.findByUsername("secadmin").orElseThrow();
        UUID apiSessionId = UUID.randomUUID();
        authSessionService.create(admin, apiSessionId, "idle-api-refresh", Instant.now().plus(Duration.ofHours(1)));
        AuthSession apiSession = authSessionRepository.findById(apiSessionId).orElseThrow();
        apiSession.setLastUsedAt(Instant.now().minus(Duration.ofHours(1)));
        authSessionRepository.saveAndFlush(apiSession);
        org.junit.jupiter.api.Assertions.assertFalse(authSessionService.isActive(apiSessionId));
        org.junit.jupiter.api.Assertions.assertTrue(authSessionRepository.findById(apiSessionId).orElseThrow().isRevoked());

        UUID refreshSessionId = UUID.randomUUID();
        authSessionService.create(admin, refreshSessionId, "idle-refresh-token", Instant.now().plus(Duration.ofHours(1)));
        AuthSession refreshSession = authSessionRepository.findById(refreshSessionId).orElseThrow();
        refreshSession.setLastUsedAt(Instant.now().minus(Duration.ofHours(1)));
        authSessionRepository.saveAndFlush(refreshSession);
        org.junit.jupiter.api.Assertions.assertTrue(authSessionService.rotate("idle-refresh-token", UUID.randomUUID(),
                "rotated-refresh-token", Instant.now().plus(Duration.ofHours(1))).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(authSessionRepository.findById(refreshSessionId).orElseThrow().isRevoked());
    }

    @Test
    void administratorsMustEnrollTotpAndRecoveryCodesAreSingleUse() throws Exception {
        User admin = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(admin);
        String setupJson = mockMvc.perform(post("/api/v1/auth/mfa/setup")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        MfaService.MfaSetup setup = objectMapper.readValue(setupJson, MfaService.MfaSetup.class);
        org.junit.jupiter.api.Assertions.assertTrue(setup.otpauthUrl().startsWith("otpauth://totp/"));
        String totp = MfaService.totpCode(setup.secret(), Instant.now());
        String codesJson = mockMvc.perform(post("/api/v1/auth/mfa/confirm")
                .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new MfaController.MfaCodeRequest(totp))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.recoveryCodes.length()").value(10))
            .andReturn().getResponse().getContentAsString();
        RecoveryCodesResponse recovery = objectMapper.readValue(codesJson, RecoveryCodesResponse.class);
        org.junit.jupiter.api.Assertions.assertTrue(userRepository.findByUsername("secadmin").orElseThrow().isMfaEnabled());

        mockMvc.perform(post("/api/v1/auth/login").header("Origin", "http://localhost:5173").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secadmin\",\"password\":\"adminpass\"}"))
            .andExpect(status().isUnauthorized());
        String loginWithTotp = "{\"username\":\"secadmin\",\"password\":\"adminpass\",\"mfaCode\":\""
                + MfaService.totpCode(setup.secret(), Instant.now()) + "\"}";
        mockMvc.perform(post("/api/v1/auth/login").header("Origin", "http://localhost:5173").contentType(MediaType.APPLICATION_JSON).content(loginWithTotp))
            .andExpect(status().isOk());

        String recoveryCode = recovery.recoveryCodes().getFirst();
        String loginWithRecovery = "{\"username\":\"secadmin\",\"password\":\"adminpass\",\"mfaCode\":\""
                + recoveryCode + "\"}";
        mockMvc.perform(post("/api/v1/auth/login").header("Origin", "http://localhost:5173").contentType(MediaType.APPLICATION_JSON).content(loginWithRecovery))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/auth/login").header("Origin", "http://localhost:5173").contentType(MediaType.APPLICATION_JSON).content(loginWithRecovery))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void authLogoutReturnsSuccess() throws Exception {
        User user = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(user);
        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    @Test
    void logoutRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void temporaryPasswordRequiresChangeAndRestrictsOtherEndpoints() throws Exception {
        User temporary = new User("temporary", "temporary@test.com",
                passwordEncoder.encode("Initial!Temporary123"), UserRole.ADMIN);
        temporary.setMustChangePassword(true);
        userRepository.save(temporary);

        mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"temporary\",\"password\":\"Initial!Temporary123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.requiresPasswordChange").value(true));

        String token = jwtService.generateAccessToken(temporary);
        mockMvc.perform(get("/api/v1/students").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));

        var passwordChange = mockMvc.perform(post("/api/v1/auth/change-password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"Initial!Temporary123\",\"newPassword\":\"Strong!Permanent123\"}"))
            .andReturn();
        org.junit.jupiter.api.Assertions.assertEquals(200, passwordChange.getResponse().getStatus(),
                passwordChange.getResponse().getContentAsString());

        org.junit.jupiter.api.Assertions.assertFalse(userRepository.findByUsername("temporary").orElseThrow().mustChangePassword());

        mockMvc.perform(post("/api/v1/auth/change-password")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"Strong!Permanent123\",\"newPassword\":\"Initial!Temporary123\"}"))
            .andExpect(status().isBadRequest());

        var result = mockMvc.perform(get("/api/v1/students").header("Authorization", "Bearer " + token))
            .andReturn();
        org.junit.jupiter.api.Assertions.assertEquals(200, result.getResponse().getStatus(), result.getResponse().getContentAsString());
    }

    @Test
    void invalidCredentialsReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"secadmin\",\"password\":\"wrongpassword\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownUsernameReturnsSameGenericLoginFailure() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .header("Origin", "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"unknown-user\",\"password\":\"wrongpassword\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("Authentication failed"));
    }

    @Test
    void accountCreationRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/admin/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"newadmin\",\"email\":\"newadmin@test.com\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void accountCreationRequiresUsersCreatePermission() throws Exception {
        User student = userRepository.findByUsername("secstudent").orElseThrow();
        String token = jwtService.generateAccessToken(student);

        mockMvc.perform(post("/api/v1/admin/users")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"newadmin\",\"email\":\"newadmin@test.com\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesAccountWithOneTimeTemporaryPassword() throws Exception {
        User admin = userRepository.findByUsername("secadmin").orElseThrow();
        String token = jwtService.generateAccessToken(admin);

        mockMvc.perform(post("/api/v1/admin/users")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"newadmin\",\"email\":\"newadmin@test.com\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("newadmin"))
            .andExpect(jsonPath("$.temporaryPassword").isNotEmpty());
    }

    @Test
    void missingBearerPrefixReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                .header("Authorization", "Token sometoken"))
            .andExpect(status().isUnauthorized());
    }
}

