package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.placement.DepartmentPlacementDTO;
import com.campus.erp.placement.PlacementAnalyticsService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetDepartmentPlacementStatsTool implements Tool {

    private final PlacementAnalyticsService analyticsService;

    public GetDepartmentPlacementStatsTool(PlacementAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getDepartmentPlacementStats";
    }

    @Override
    public String getDescription() {
        return "Retrieves department-level placement statistics including enrolled count, placed count, placement percentage, and average CTC. Input: {}.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.PRINCIPAL || role == UserRole.FACULTY;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        List<DepartmentPlacementDTO> list = analyticsService.getDashboardAnalytics().getDepartmentPlacements();

        Map<String, Object> data = new HashMap<>();
        data.put("departments", list);

        return ToolResult.success(data);
    }
}
