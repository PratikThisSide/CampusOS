package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.finance.StudentFinanceSummaryDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GetStudentFeeSummaryTool implements Tool {

    private final FinanceAnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetStudentFeeSummaryTool(
        FinanceAnalyticsService analyticsService,
        StudentRepository studentRepository,
        UserRepository userRepository
    ) {
        this.analyticsService = analyticsService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getStudentFeeSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves comprehensive fee summary, total payable, total paid, outstanding balance, overdue fees, and active invoices for a student. Staff must provide enrollmentNo or studentId; student users are always scoped to their own linked record.";
    }

    @Override
    public String getInputSchema() {
        return "{\"enrollmentNo\":\"STU-2023-0001\"} or {\"studentId\":\"<uuid>\"}";
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input == null || input.isNull() || input.isEmpty()) return null;
        if (!input.isObject() || input.size() != 1) return "Provide exactly one student identifier.";
        if (input.has("enrollmentNo") && input.get("enrollmentNo").isTextual() && !input.get("enrollmentNo").asText().isBlank()) return null;
        if (input.has("studentId") && input.get("studentId").isTextual()) {
            try { UUID.fromString(input.get("studentId").asText().trim()); return null; }
            catch (IllegalArgumentException ignored) { return "studentId must be a valid UUID."; }
        }
        return "Provide enrollmentNo or a valid studentId.";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) return ToolResult.invalidInput(validation);
        if (!isAuthorized(context, input)) return ToolResult.unauthorized("You are not authorized to view student fee details.");
        UserRole callerRole = context.principal().getRole();
        UUID callerUserId = context.getUserId();

        Student targetStudent = null;

        if (callerRole == UserRole.STUDENT) {
            User user = userRepository.findById(callerUserId).orElse(null);
            if (user != null && user.getStudentId() != null) {
                targetStudent = studentRepository.findById(user.getStudentId()).orElse(null);
            }
        } else if (input != null && input.has("enrollmentNo")) {
            String enrollNo = input.get("enrollmentNo").asText().trim();
            targetStudent = studentRepository.findByEnrollmentNo(enrollNo).orElse(null);
        } else if (input != null && input.has("studentId")) {
            UUID sId = UUID.fromString(input.get("studentId").asText().trim());
            targetStudent = studentRepository.findById(sId).orElse(null);
        } else {
            return ToolResult.invalidInput("Specify enrollmentNo or studentId to retrieve a student's fee summary.");
        }

        if (targetStudent == null) {
            return ToolResult.notFound("Student not found for the provided identifier.");
        }

        StudentFinanceSummaryDTO summary = analyticsService.getStudentFinanceSummary(targetStudent.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("studentId", summary.getStudentId());
        data.put("enrollmentNo", summary.getEnrollmentNo());
        data.put("studentName", summary.getStudentName());
        data.put("department", summary.getDepartmentName());
        data.put("semester", summary.getSemester());
        data.put("totalBilled", summary.getTotalBilled());
        data.put("totalPaid", summary.getTotalPaid());
        data.put("outstandingBalance", summary.getOutstandingBalance());
        data.put("overdueBalance", summary.getOverdueBalance());
        data.put("nextDueDate", summary.getNextDueDate() != null ? summary.getNextDueDate().toString() : "None");
        data.put("riskLevel", summary.getRiskLevel());
        data.put("activeInvoicesCount", summary.getActiveInvoices().size());
        data.put("activeScholarshipsCount", summary.getActiveScholarships().size());
        data.put("insights", summary.getAiFinancialInsights());

        return ToolResult.success(data);
    }
}
