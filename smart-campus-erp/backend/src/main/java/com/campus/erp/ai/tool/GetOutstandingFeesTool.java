package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.finance.InvoiceDTO;
import com.campus.erp.finance.StudentFinanceSummaryDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetOutstandingFeesTool implements Tool {

    private final FinanceAnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetOutstandingFeesTool(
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
        return "getOutstandingFees";
    }

    @Override
    public String getDescription() {
        return "Retrieves outstanding fee amounts, unpaid invoices, and due dates. Staff must provide enrollmentNo or studentId; student users are always scoped to their own linked record.";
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
            UUID studentId = UUID.fromString(input.get("studentId").asText().trim());
            targetStudent = studentRepository.findById(studentId).orElse(null);
        } else {
            return ToolResult.invalidInput("Specify enrollmentNo or studentId to retrieve outstanding fees.");
        }

        if (targetStudent == null) {
            return ToolResult.notFound("Student not found for the provided identifier.");
        }

        StudentFinanceSummaryDTO summary = analyticsService.getStudentFinanceSummary(targetStudent.getId());

        List<Map<String, Object>> invoices = new ArrayList<>();
        for (InvoiceDTO inv : summary.getActiveInvoices()) {
            if (inv.getOutstandingBalance().compareTo(java.math.BigDecimal.ZERO) > 0) {
                Map<String, Object> row = new HashMap<>();
                row.put("invoiceNumber", inv.getInvoiceNumber());
                row.put("feeName", inv.getFeeStructureName());
                row.put("feeType", inv.getFeeType());
                row.put("amount", inv.getAmount());
                row.put("paidAmount", inv.getPaidAmount());
                row.put("outstanding", inv.getOutstandingBalance());
                row.put("dueDate", inv.getDueDate() != null ? inv.getDueDate().toString() : null);
                row.put("status", inv.getStatus());
                invoices.add(row);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("student", summary.getStudentName() + " (" + summary.getEnrollmentNo() + ")");
        data.put("totalOutstanding", summary.getOutstandingBalance());
        data.put("totalOverdue", summary.getOverdueBalance());
        data.put("unpaidInvoices", invoices);

        return ToolResult.success(data);
    }
}
