package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.finance.OverdueStudentDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

@Component
public class GetOverdueStudentsTool implements Tool {

    private final FinanceAnalyticsService analyticsService;

    public GetOverdueStudentsTool(FinanceAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getOverdueStudents";
    }

    @Override
    public String getDescription() {
        return "Identifies students with overdue fee payments, days overdue, and financial risk indicators. Input: {\"limit\":5,\"minAmount\":1000} (optional).";
    }

    @Override
    public String getInputSchema() {
        return "{\"limit\":5,\"minAmount\":1000}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        int limit = 10;
        BigDecimal minAmount = null;

        if (input != null) {
            if (input.has("limit") && input.get("limit").isInt()) {
                limit = Math.min(Math.max(1, input.get("limit").asInt()), 50);
            }
            if (input.has("minAmount") && input.get("minAmount").isNumber()) {
                minAmount = BigDecimal.valueOf(input.get("minAmount").asDouble());
            }
        }

        List<OverdueStudentDTO> overdueList = analyticsService.getOverdueStudents(null, minAmount);
        List<Map<String, Object>> students = new ArrayList<>();

        for (int i = 0; i < Math.min(limit, overdueList.size()); i++) {
            OverdueStudentDTO s = overdueList.get(i);
            Map<String, Object> row = new HashMap<>();
            row.put("enrollmentNo", s.getEnrollmentNo());
            row.put("name", s.getStudentName());
            row.put("department", s.getDepartmentName());
            row.put("overdueAmount", s.getOverdueAmount());
            row.put("daysOverdue", s.getDaysOverdue());
            row.put("riskLevel", s.getRiskLevel());
            row.put("riskFactors", s.getRiskFactors());
            students.add(row);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalOverdueStudents", overdueList.size());
        data.put("students", students);

        return ToolResult.success(data);
    }
}
