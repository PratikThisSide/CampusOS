package com.campus.erp;

import com.campus.erp.ai.tool.*;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.ExamDTO;
import com.campus.erp.exam.ExamService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ExamAiToolTests {

    @Autowired private ToolRegistry toolRegistry;
    @Autowired private UserRepository userRepo;
    @Autowired private ObjectMapper objectMapper;

    private User adminUser;
    private User studentUser;

    @BeforeEach
    void setUp() {
        adminUser = userRepo.findByUsername("aiAdmin").orElseGet(() -> {
            User u = new User("aiAdmin", "admin@campus.edu", "pass123", UserRole.ADMIN);
            return userRepo.save(u);
        });

        studentUser = userRepo.findByUsername("aiStudent").orElseGet(() -> {
            User u = new User("aiStudent", "student@campus.edu", "pass123", UserRole.STUDENT);
            return userRepo.save(u);
        });
    }

    @Test
    @DisplayName("AI Assessment Tools: ToolRegistry discovery")
    void testAssessmentToolsRegistered() {
        assertTrue(toolRegistry.get("getStudentAcademicPerformance").isPresent());
        assertTrue(toolRegistry.get("getCoursePerformance").isPresent());
        assertTrue(toolRegistry.get("getExamStatistics").isPresent());
        assertTrue(toolRegistry.get("getAcademicRiskStudents").isPresent());
        assertTrue(toolRegistry.get("getStudentResultHistory").isPresent());
        assertTrue(toolRegistry.get("getGradeDistribution").isPresent());
    }

    @Test
    @DisplayName("AI Tool: getExamStatistics execution returns valid map")
    void testGetExamStatisticsTool() {
        Tool tool = toolRegistry.get("getExamStatistics").orElseThrow();
        ToolContext ctx = new ToolContext(new SecurityUser(adminUser));

        ToolResult result = tool.execute(ctx, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());
        assertTrue(result.data() instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result.data();
        assertTrue(map.containsKey("statusCounts"));
        assertTrue(map.containsKey("totalExamsConfigured"));
    }

    @Test
    @DisplayName("AI Tool: getAcademicRiskStudents returns students list for Admin")
    void testGetAcademicRiskStudentsTool() {
        Tool tool = toolRegistry.get("getAcademicRiskStudents").orElseThrow();
        ToolContext ctx = new ToolContext(new SecurityUser(adminUser));

        ObjectNode input = objectMapper.createObjectNode();
        input.put("threshold", 6.0);

        ToolResult result = tool.execute(ctx, input);
        assertEquals(ToolResult.Status.SUCCESS, result.status());
        Map<?, ?> map = (Map<?, ?>) result.data();
        assertTrue(map.containsKey("riskCount"));
        assertTrue(map.containsKey("students"));
    }

    @Test
    @DisplayName("AI Tool: getAcademicRiskStudents forbidden for Student role")
    void testGetAcademicRiskStudentsForbiddenForStudent() {
        Tool tool = toolRegistry.get("getAcademicRiskStudents").orElseThrow();
        ToolContext ctx = new ToolContext(new SecurityUser(studentUser));

        ToolResult result = tool.execute(ctx, objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.UNAUTHORIZED, result.status());
    }
}

