package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.finance.PaymentDTO;
import com.campus.erp.finance.StudentFinanceSummaryDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetPaymentHistoryTool implements Tool {

    private final FinanceAnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetPaymentHistoryTool(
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
        return "getPaymentHistory";
    }

    @Override
    public String getDescription() {
        return "Retrieves payment history, receipts, amounts paid, and payment methods for a student. Staff must provide enrollmentNo or studentId; student users are always scoped to their own linked record.";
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
        if (!isAuthorized(context, input)) return ToolResult.unauthorized("You are not authorized to view student payment details.");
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
            UUID studentId = UUID.fromString(input.get("studentId").asText().trim());
            targetStudent = studentRepository.findById(studentId).orElse(null);
        } else {
            return ToolResult.invalidInput("Specify enrollmentNo or studentId to retrieve payment history.");
        }

        if (targetStudent == null) {
            return ToolResult.notFound("Student not found for the provided identifier.");
        }

        StudentFinanceSummaryDTO summary = analyticsService.getStudentFinanceSummary(targetStudent.getId());

        List<Map<String, Object>> payments = new ArrayList<>();
        for (PaymentDTO p : summary.getRecentPayments()) {
            Map<String, Object> row = new HashMap<>();
            row.put("amount", p.getAmount());
            row.put("method", p.getPaymentMethod());
            row.put("transactionRef", p.getTransactionReference());
            row.put("receiptNumber", p.getReceiptNumber());
            row.put("status", p.getPaymentStatus());
            row.put("date", p.getPaidAt() != null ? p.getPaidAt().toString() : null);
            payments.add(row);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("student", summary.getStudentName() + " (" + summary.getEnrollmentNo() + ")");
        data.put("totalPaid", summary.getTotalPaid());
        data.put("payments", payments);

        return ToolResult.success(data);
    }
}
