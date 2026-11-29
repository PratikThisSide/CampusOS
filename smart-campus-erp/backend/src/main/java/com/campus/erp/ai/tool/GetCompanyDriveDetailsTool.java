package com.campus.erp.ai.tool;

import com.campus.erp.placement.PlacementDrive;
import com.campus.erp.placement.PlacementDriveRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GetCompanyDriveDetailsTool implements Tool {

    private final PlacementDriveRepository driveRepository;

    public GetCompanyDriveDetailsTool(PlacementDriveRepository driveRepository) {
        this.driveRepository = driveRepository;
    }

    @Override
    public String getName() {
        return "getCompanyDriveDetails";
    }

    @Override
    public String getDescription() {
        return "Retrieves detailed job specifications, selection criteria, company profile, and requirements for a placement drive. Input: {\"driveId\":\"<uuid>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"driveId\":\"uuid-required\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (input == null || !input.has("driveId") || input.get("driveId").asText().isBlank()) {
            return ToolResult.error("driveId is required.");
        }

        UUID driveId;
        try {
            driveId = UUID.fromString(input.get("driveId").asText().trim());
        } catch (Exception e) {
            return ToolResult.error("Invalid driveId UUID format.");
        }

        PlacementDrive drive = driveRepository.findById(driveId).orElse(null);
        if (drive == null) {
            return ToolResult.error("Placement drive not found: " + driveId);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("driveId", drive.getId());
        data.put("companyName", drive.getCompany() != null ? drive.getCompany().getName() : "Unknown");
        data.put("companyCode", drive.getCompany() != null ? drive.getCompany().getCode() : "N/A");
        data.put("companyTier", drive.getCompany() != null ? drive.getCompany().getTier().name() : "N/A");
        data.put("industry", drive.getCompany() != null ? drive.getCompany().getIndustry() : "Technology");
        data.put("jobRole", drive.getJobRole());
        data.put("jobDescription", drive.getJobDescription());
        data.put("ctcLpa", drive.getCtcLpa() + " LPA");
        data.put("minCgpa", drive.getMinCgpa());
        data.put("minAttendance", drive.getMinAttendancePct() + "%");
        data.put("maxBacklogs", drive.getMaxBacklogs());
        data.put("eligibleDepartments", drive.getEligibleDepartments());
        data.put("driveDate", drive.getDriveDate().toString());
        data.put("registrationDeadline", drive.getRegistrationDeadline().toString());
        data.put("status", drive.getStatus().name());

        return ToolResult.success(data);
    }
}
