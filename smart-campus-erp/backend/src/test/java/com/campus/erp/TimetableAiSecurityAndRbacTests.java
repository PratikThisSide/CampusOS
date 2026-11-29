package com.campus.erp;

import com.campus.erp.timetable.ai.TimetableAiConfigDTO;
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

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class TimetableAiSecurityAndRbacTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    @DisplayName("Students cannot trigger faculty absence or timetable vacancy events (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotTriggerVacancy() throws Exception {
        mockMvc.perform(post("/api/v1/timetable/ai/vacancies/trigger")
                .param("facultyId", UUID.randomUUID().toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Students cannot modify timetable AI configuration (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotUpdateConfig() throws Exception {
        TimetableAiConfigDTO dto = new TimetableAiConfigDTO(true, null, 0.8, "NONE", "TEST");
        mockMvc.perform(put("/api/v1/timetable/ai/config")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Students cannot revert autonomous actions (403 Forbidden)")
    @WithMockUser(username = "student_user", roles = {"STUDENT"})
    void testStudentCannotRevertAction() throws Exception {
        mockMvc.perform(post("/api/v1/timetable/ai/revert/" + UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Faculty can read timetable AI configuration (200 OK)")
    @WithMockUser(username = "faculty_user", roles = {"FACULTY"})
    void testFacultyCanReadConfig() throws Exception {
        mockMvc.perform(get("/api/v1/timetable/ai/config"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Admin can update timetable AI configuration (200 OK)")
    @WithMockUser(username = "admin_user", roles = {"ADMIN"})
    void testAdminCanUpdateConfig() throws Exception {
        TimetableAiConfigDTO dto = new TimetableAiConfigDTO(true, null, 0.85, "EXAM_PERIOD", "ADMIN");
        mockMvc.perform(put("/api/v1/timetable/ai/config")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }
}

