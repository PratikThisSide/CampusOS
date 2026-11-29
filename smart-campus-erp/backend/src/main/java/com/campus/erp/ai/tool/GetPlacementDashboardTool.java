package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.placement.PlacementAnalyticsService;
import com.campus.erp.placement.PlacementDashboardDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class GetPlacementDashboardTool implements Tool {

    private final PlacementAnalyticsService analyticsService;

    public GetPlacementDashboardTool(PlacementAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getPlacementDashboard";
    }

    @Override
    public String getDescription() {
        return "Retrieves university-wide executive placement dashboard metrics including placement rate %, average CTC, highest package, active drives, and tier distribution. Input: {}.";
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
        PlacementDashboardDTO dashboard = analyticsService.getDashboardAnalytics();

        Map<String, Object> data = new HashMap<>();
        data.put("totalStudents", dashboard.getTotalStudents());
        data.put("totalPlacedStudents", dashboard.getTotalPlacedStudents());
        data.put("placementRate", dashboard.getPlacementRatePercentage());
        data.put("averageCtcLpa", dashboard.getAverageCtcLpa());
        data.put("highestCtcLpa", dashboard.getHighestCtcLpa());
        data.put("totalDrives", dashboard.getTotalDrivesConducted());
        data.put("upcomingDrives", dashboard.getUpcomingDrivesCount());
        data.put("totalOffers", dashboard.getTotalOffersReleased());
        data.put("averageReadinessScore", dashboard.getAverageReadinessScore());
        data.put("aiInsights", dashboard.getAiPlacementInsights());

        return ToolResult.success(data);
    }
}
