package com.campus.erp;

import com.campus.erp.auth.MfaController;
import com.campus.erp.auth.MfaRecoveryCodeRepository;
import com.campus.erp.auth.MfaService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.security.mfa.admin-required=true")
@AutoConfigureMockMvc
@ActiveProfiles("security-test")
class AdminMfaEnforcementTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private MfaRecoveryCodeRepository recoveryCodeRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        recoveryCodeRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(new User("mfaadmin", "mfaadmin@example.edu",
                passwordEncoder.encode("Admin!Password123"), UserRole.ADMIN));
    }

    @Test
    void unenrolledAdminIsLimitedToMfaSetupUntilEnrollmentCompletes() throws Exception {
        var login = mockMvc.perform(post("/api/v1/auth/login").header("Origin", "http://localhost:5173").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"mfaadmin\",\"password\":\"Admin!Password123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.requiresMfaSetup").value(true))
            .andReturn();
        Cookie access = login.getResponse().getCookie("campus_access");
        org.junit.jupiter.api.Assertions.assertNotNull(access);

        mockMvc.perform(get("/api/v1/admin/users").cookie(access))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("MFA_SETUP_REQUIRED"));

        String setupJson = mockMvc.perform(post("/api/v1/auth/mfa/setup").header("Origin", "http://localhost:5173").cookie(access))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var setup = objectMapper.readValue(setupJson, MfaService.MfaSetup.class);
        String code = MfaService.totpCode(setup.secret(), Instant.now());
        mockMvc.perform(post("/api/v1/auth/mfa/confirm").header("Origin", "http://localhost:5173").cookie(access).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new MfaController.MfaCodeRequest(code))))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/users").cookie(access)).andExpect(status().isOk());
    }
}

