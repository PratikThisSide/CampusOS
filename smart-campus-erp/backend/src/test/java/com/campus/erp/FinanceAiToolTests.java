package com.campus.erp;

import com.campus.erp.ai.tool.*;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FinanceAiToolTests {

    @Autowired private ToolRegistry toolRegistry;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    private User adminUser;
    private User studentUser;

    @BeforeEach
    void setUp() {
        adminUser = userRepository.save(new User("fin_ai_admin", "finadmin@test.edu", passwordEncoder.encode("pass"), UserRole.ADMIN));
        studentUser = userRepository.save(new User("fin_ai_student", "finstudent@test.edu", passwordEncoder.encode("pass"), UserRole.STUDENT));
    }

    private ToolContext ctx(User u) {
        return new ToolContext(new SecurityUser(u));
    }

    @Test
    void testFinanceToolsRegistered() {
        assertTrue(toolRegistry.get("getStudentFeeSummary").isPresent());
        assertTrue(toolRegistry.get("getOutstandingFees").isPresent());
        assertTrue(toolRegistry.get("getPaymentHistory").isPresent());
        assertTrue(toolRegistry.get("getFinanceDashboard").isPresent());
        assertTrue(toolRegistry.get("getOverdueStudents").isPresent());
        assertTrue(toolRegistry.get("getCollectionTrend").isPresent());
        assertTrue(toolRegistry.get("getFeeCategoryBreakdown").isPresent());
        assertTrue(toolRegistry.get("getScholarshipSummary").isPresent());
    }

    @Test
    void testGetFinanceDashboardTool_adminAuthorized_studentUnauthorized() {
        Tool tool = toolRegistry.get("getFinanceDashboard").orElseThrow();
        ObjectNode input = objectMapper.createObjectNode();

        assertTrue(tool.isAuthorized(ctx(adminUser), input));
        assertFalse(tool.isAuthorized(ctx(studentUser), input));

        ToolResult result = tool.execute(ctx(adminUser), input);
        assertEquals(ToolResult.Status.SUCCESS, result.status());
    }

    @Test
    void testGetOverdueStudentsTool_adminExecution() {
        Tool tool = toolRegistry.get("getOverdueStudents").orElseThrow();
        ObjectNode input = objectMapper.createObjectNode().put("limit", 5);

        ToolResult result = tool.execute(ctx(adminUser), input);
        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());
    }

    @Test
    void testGetCollectionTrendTool_execution() {
        Tool tool = toolRegistry.get("getCollectionTrend").orElseThrow();
        ToolResult result = tool.execute(ctx(adminUser), objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, result.status());
    }

    @Test
    void testGetFeeCategoryBreakdownTool_execution() {
        Tool tool = toolRegistry.get("getFeeCategoryBreakdown").orElseThrow();
        ToolResult result = tool.execute(ctx(adminUser), objectMapper.createObjectNode());
        assertEquals(ToolResult.Status.SUCCESS, result.status());
    }
}

