package com.campus.erp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AcademicResultsSecurityTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    @DisplayName("Students cannot create assessment schemes (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotCreateAssessmentScheme() throws Exception {
        Map<String, Object> body = Map.of(
                "name", "Unauthorized Scheme",
                "totalWeight", 100.0
        );

        mockMvc.perform(post("/api/v1/assessment/schemes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Students cannot execute result workflow actions (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotExecuteResultWorkflow() throws Exception {
        Map<String, Object> body = Map.of(
                "examId", UUID.randomUUID().toString(),
                "action", "PUBLISH"
        );

        mockMvc.perform(post("/api/v1/results/workflow/action")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Students cannot trigger official transcript generation (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotGenerateTranscript() throws Exception {
        mockMvc.perform(post("/api/v1/results/workflow/transcripts/generate")
                .param("studentId", UUID.randomUUID().toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Students cannot resolve academic anomalies (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotResolveAnomalies() throws Exception {
        mockMvc.perform(post("/api/v1/results/workflow/anomalies/" + UUID.randomUUID() + "/resolve"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Public transcript verification endpoint is accessible without authentication (200 OK)")
    void testPublicTranscriptVerificationPermitted() throws Exception {
        mockMvc.perform(get("/api/v1/verification/transcript/NON-EXISTENT-CODE"))
                .andExpect(status().isOk());
    }
}

