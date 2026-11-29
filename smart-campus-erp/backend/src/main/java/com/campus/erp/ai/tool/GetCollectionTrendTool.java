package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.CollectionTrendDTO;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetCollectionTrendTool implements Tool {

    private final FinanceAnalyticsService analyticsService;

    public GetCollectionTrendTool(FinanceAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getCollectionTrend";
    }

    @Override
    public String getDescription() {
        return "Retrieves periodic and monthly fee collection trajectory and projected revenue. Input: {}.";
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
        List<CollectionTrendDTO> trend = analyticsService.getFinanceDashboard(null).getMonthlyTrend();

        Map<String, Object> data = new HashMap<>();
        data.put("monthlyTrend", trend);

        return ToolResult.success(data);
    }
}
