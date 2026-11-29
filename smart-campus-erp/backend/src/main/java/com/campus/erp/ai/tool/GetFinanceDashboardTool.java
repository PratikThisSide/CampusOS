package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.FinanceAnalyticsService;
import com.campus.erp.finance.FinanceDashboardDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GetFinanceDashboardTool implements Tool {

    private final FinanceAnalyticsService analyticsService;

    public GetFinanceDashboardTool(FinanceAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getFinanceDashboard";
    }

    @Override
    public String getDescription() {
        return "Retrieves university-wide finance dashboard KPIs including total billed, total collected, outstanding dues, overdue amounts, and collection percentage. Input: {} or {\"departmentId\":\"<uuid>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"departmentId\":\"uuid-optional\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        UUID deptId = null;
        if (input != null && input.has("departmentId") && !input.get("departmentId").asText().isBlank()) {
            try {
                deptId = UUID.fromString(input.get("departmentId").asText().trim());
            } catch (Exception ignored) {}
        }

        FinanceDashboardDTO dashboard = analyticsService.getFinanceDashboard(deptId);

        Map<String, Object> data = new HashMap<>();
        data.put("totalBilled", dashboard.getTotalBilled());
        data.put("totalCollected", dashboard.getTotalCollected());
        data.put("totalOutstanding", dashboard.getTotalOutstanding());
        data.put("totalOverdue", dashboard.getTotalOverdue());
        data.put("collectionRate", dashboard.getCollectionRate() + "%");
        data.put("totalInvoices", dashboard.getTotalInvoices());
        data.put("paidInvoicesCount", dashboard.getPaidInvoicesCount());
        data.put("pendingInvoicesCount", dashboard.getPendingInvoicesCount());
        data.put("overdueInvoicesCount", dashboard.getOverdueInvoicesCount());
        data.put("totalTransactionsCount", dashboard.getTotalTransactionsCount());
        data.put("insights", dashboard.getAiFinancialInsights());

        return ToolResult.success(data);
    }
}
