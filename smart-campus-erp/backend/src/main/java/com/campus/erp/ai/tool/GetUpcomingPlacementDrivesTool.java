package com.campus.erp.ai.tool;

import com.campus.erp.placement.PlacementDrive;
import com.campus.erp.placement.PlacementDriveRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetUpcomingPlacementDrivesTool implements Tool {

    private final PlacementDriveRepository driveRepository;

    public GetUpcomingPlacementDrivesTool(PlacementDriveRepository driveRepository) {
        this.driveRepository = driveRepository;
    }

    @Override
    public String getName() {
        return "getUpcomingPlacementDrives";
    }

    @Override
    public String getDescription() {
        return "Retrieves a list of upcoming and active campus placement drives with CTC packages, eligibility criteria, and registration deadlines. Input: {}.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        List<PlacementDrive> drives = driveRepository.findActiveDrives();

        List<Map<String, Object>> driveList = new ArrayList<>();
        for (PlacementDrive d : drives) {
            Map<String, Object> map = new HashMap<>();
            map.put("driveId", d.getId());
            map.put("companyName", d.getCompany() != null ? d.getCompany().getName() : "Unknown");
            map.put("companyTier", d.getCompany() != null ? d.getCompany().getTier().name() : "TIER_2_CORE");
            map.put("jobRole", d.getJobRole());
            map.put("ctcLpa", d.getCtcLpa() + " LPA");
            map.put("minCgpa", d.getMinCgpa());
            map.put("minAttendance", d.getMinAttendancePct() + "%");
            map.put("eligibleDepartments", d.getEligibleDepartments());
            map.put("driveDate", d.getDriveDate().toString());
            map.put("deadline", d.getRegistrationDeadline().toString());
            map.put("status", d.getStatus().name());
            driveList.add(map);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalActiveDrives", driveList.size());
        result.put("drives", driveList);

        return ToolResult.success(result);
    }
}
