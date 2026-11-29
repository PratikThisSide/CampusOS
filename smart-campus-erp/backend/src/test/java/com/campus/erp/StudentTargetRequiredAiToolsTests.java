package com.campus.erp;

import com.campus.erp.ai.tool.GetOutstandingFeesTool;
import com.campus.erp.ai.tool.GetPaymentHistoryTool;
import com.campus.erp.ai.tool.GetStudentAcademicPerformanceTool;
import com.campus.erp.ai.tool.GetStudentFeeSummaryTool;
import com.campus.erp.ai.tool.GetStudentResultHistoryTool;
import com.campus.erp.ai.tool.Tool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.ResultPublicationService;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class StudentTargetRequiredAiToolsTests {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ResultPublicationService publicationService = mock(ResultPublicationService.class);
    private final FinanceAnalyticsService financeAnalyticsService = mock(FinanceAnalyticsService.class);
    private final ToolContext adminContext = adminContext();
    private List<Tool> tools;

    @BeforeEach
    void setUp() {
        tools = List.of(
                new GetStudentAcademicPerformanceTool(publicationService, studentRepository, userRepository),
                new GetStudentResultHistoryTool(publicationService, studentRepository, userRepository),
                new GetOutstandingFeesTool(financeAnalyticsService, studentRepository, userRepository),
                new GetPaymentHistoryTool(financeAnalyticsService, studentRepository, userRepository),
                new GetStudentFeeSummaryTool(financeAnalyticsService, studentRepository, userRepository)
        );
    }

    @Test
    void staffQueriesWithoutStudentTargetFailClosed() {
        ObjectNode emptyInput = objectMapper.createObjectNode();

        for (Tool tool : tools) {
            assertEquals(ToolResult.Status.INVALID_INPUT, tool.execute(adminContext, emptyInput).status(), tool.getName());
        }

        verify(studentRepository, never()).findAll();
        verifyNoInteractions(publicationService, financeAnalyticsService, userRepository);
    }

    @Test
    void unknownStudentTargetDoesNotFallBackToFirstStudent() {
        ObjectNode missingEnrollment = objectMapper.createObjectNode().put("enrollmentNo", "NO-SUCH-STUDENT");
        when(studentRepository.findByEnrollmentNo("NO-SUCH-STUDENT")).thenReturn(Optional.empty());

        for (Tool tool : tools) {
            assertEquals(ToolResult.Status.NOT_FOUND, tool.execute(adminContext, missingEnrollment).status(), tool.getName());
        }

        verify(studentRepository, never()).findAll();
        verifyNoInteractions(publicationService, financeAnalyticsService, userRepository);
    }

    private static ToolContext adminContext() {
        User admin = new User("target_test_admin", "target-admin@test.edu", "synthetic-test-hash", UserRole.ADMIN);
        return new ToolContext(new SecurityUser(admin));
    }
}

