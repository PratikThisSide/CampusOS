package com.campus.erp.ai.tool;

import com.campus.erp.academic.intervention.dto.AcademicCaseDetailDTO;
import com.campus.erp.academic.intervention.service.AcademicCaseManagementService;
import com.campus.erp.auth.UserRole;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GetAcademicCaseSummaryTool implements Tool {

    private final AcademicCaseManagementService caseManagementService;

    public GetAcademicCaseSummaryTool(AcademicCaseManagementService caseManagementService) {
        this.caseManagementService = caseManagementService;
    }

    @Override
    public String getName() {
        return "getAcademicCaseSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves the closed-loop case detail and fact-grounded AI summary for an academic intervention case. Input: {\"caseId\": \"<UUID>\"}. Role-scoped.";
    }

    @Override
    public String getInputSchema() {
        return "{\"caseId\": \"<UUID>\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (!isAuthorized(context, input)) {
            return ToolResult.unauthorized("Authentication required");
        }

        if (input == null || !input.has("caseId")) {
            return ToolResult.error("Missing caseId parameter");
        }

        try {
            UUID caseId = UUID.fromString(input.get("caseId").asText());
            AcademicCaseDetailDTO detail = caseManagementService.getCaseDetail(caseId);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("caseId", detail.intervention().getId());
            data.put("studentName", detail.intervention().getStudentName());
            data.put("enrollmentNo", detail.intervention().getEnrollmentNo());
            data.put("title", detail.intervention().getTitle());
            data.put("status", detail.intervention().getStatus());
            data.put("health", detail.intervention().getHealth());
            data.put("priority", detail.intervention().getPriority());
            data.put("assignedFaculty", detail.intervention().getAssignedFacultyName());
            data.put("dueDate", detail.intervention().getDueDate());
            data.put("outcome", detail.intervention().getOutcome());
            data.put("aiSummary", detail.aiSummary() != null ? detail.aiSummary().summary() : null);
            data.put("recommendedNextStep", detail.aiSummary() != null ? detail.aiSummary().recommendedNextStep() : null);

            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Failed to retrieve academic case summary: " + e.getMessage());
        }
    }
}
