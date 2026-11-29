package com.campus.erp;

import com.campus.erp.department.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DepartmentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void getDepartments() throws Exception {
        departmentRepository.save(new Department("CS", "Computer Science", "Desc"));

        mockMvc.perform(get("/api/v1/departments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content[?(@.code == 'CS')]").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createDepartment() throws Exception {
        String json = """
            {"code":"EEE","name":"Electrical Engineering","description":"Dept of EEE"}
            """;

        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("EEE"))
            .andExpect(jsonPath("$.name").value("Electrical Engineering"));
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
            .andExpect(status().isBadRequest());
    }

    @Test
    void getDepartmentNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/departments/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteDepartment() throws Exception {
        var dept = departmentRepository.save(new Department("DEL", "To Delete", "Desc"));

        mockMvc.perform(delete("/api/v1/departments/" + dept.getId()))
            .andExpect(status().isNoContent());
    }
}

