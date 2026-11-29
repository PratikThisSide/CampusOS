package com.campus.erp.ai.tool;

import com.campus.erp.attendance.InstitutionalPolicy;
import com.campus.erp.attendance.InstitutionalPolicyRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * getInstitutionalPolicy — returns approved institutional attendance policy.
 * Uses institutional_policies table, not RAG. Validated topic.
 */
@Component
public class GetInstitutionalPolicyTool implements Tool {

    private static final Set<String> ALLOWED_TOPICS = Set.of("attendance", "minimum_attendance", "attendance_policy", "general");

    private final InstitutionalPolicyRepository policyRepo;

    public GetInstitutionalPolicyTool(InstitutionalPolicyRepository policyRepo) {
        this.policyRepo = policyRepo;
    }

    @Override
    public String getName() { return "getInstitutionalPolicy"; }

    @Override
    public String getDescription() {
        return "Returns the institutional attendance policy (e.g., minimum required attendance). Input: {\"topic\":\"attendance\"}. Allowed topics: attendance, minimum_attendance, attendance_policy, general.";
    }

    @Override
    public String getInputSchema() { return "{\"topic\":\"attendance\"}"; }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        // Any authenticated user can view institutional policy
        return context.principal() != null;
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input == null || input.isNull() || input.isEmpty()) return null; // default topic
        if (input.has("topic")) {
            String topic = input.get("topic").asText("").trim().toLowerCase();
            if (!ALLOWED_TOPICS.contains(topic)) {
                return "Invalid topic '" + topic + "'. Allowed: " + ALLOWED_TOPICS;
            }
        }
        // Reject unexpected fields that look like injection
        if (input.has("sql") || input.has("query") || input.has("table") || input.has("id")) {
            return "Invalid input fields.";
        }
        return null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) return ToolResult.invalidInput(validation);
        if (!isAuthorized(context, input)) return ToolResult.unauthorized("Authentication required.");

        try {
            // For now, attendance policy is the key "minimum_attendance_percentage"
            InstitutionalPolicy policy = policyRepo.findByPolicyKey("minimum_attendance_percentage").orElse(null);
            if (policy == null) return ToolResult.notFound("Attendance policy not found.");
            var data = new java.util.LinkedHashMap<String, Object>();
            data.put("policyKey", policy.getPolicyKey());
            data.put("policyValue", policy.getPolicyValue());
            data.put("description", policy.getDescription());
            data.put("threshold", policy.getPolicyValue());
            data.put("type", "ATTENDANCE_POLICY");
            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Failed to retrieve policy: " + e.getMessage());
        }
    }
}
