package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FeeCategoryBreakdownDTO;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetFeeCategoryBreakdownTool implements Tool {

    private final FinanceAnalyticsService analyticsService;

    public GetFeeCategoryBreakdownTool(FinanceAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getFeeCategoryBreakdown";
    }

    @Override
    public String getDescription() {
        return "Retrieves institutional fee collection statistics broken down by fee categories (Tuition, Hostel, Transport, Lab, Exam, etc.). Input: {}.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        List<FeeCategoryBreakdownDTO> breakdown = analyticsService.getFinanceDashboard(null).getCategoryBreakdown();

        Map<String, Object> data = new HashMap<>();
        data.put("categoryBreakdown", breakdown);

        return ToolResult.success(data);
    }
}
