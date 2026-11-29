package com.campus.erp.ai.tool;

import com.campus.erp.attendance.AttendanceDashboardService;
import com.campus.erp.attendance.AttendanceSummaryDTO;
import com.campus.erp.auth.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

/**
 * getMyAttendance — returns the authenticated student's attendance summary.
 * No studentId param — uses SecurityUser via ToolContext -> User.studentId.
 */
@Component
public class GetMyAttendanceTool implements Tool {

    private final AttendanceDashboardService dashboardService;
    private final UserRepository userRepository;

    public GetMyAttendanceTool(AttendanceDashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() { return "getMyAttendance"; }

    @Override
    public String getDescription() {
        return "Returns the attendance summary for the currently authenticated student. Requires no input. Use when the user asks about their own attendance (e.g., 'What is my attendance?', 'Am I at risk?').";
    }

    @Override
    public String getInputSchema() { return "{}"; }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context.principal() == null) return false;
        var user = userRepository.findByUsername(context.principal().getUsername()).orElse(null);
        if (user == null) return false;
        if (!"STUDENT".equals(user.getRole().name())) return false;
        return user.getStudentId() != null;
    }

    @Override
    public String validateInput(JsonNode input) {
        // No-op tool — reject if LLM tries to pass studentId
        if (input != null && !input.isEmpty() && !input.isNull()) {
            if (input.has("studentId") || input.has("student_id") || input.has("enrollmentNo") || input.has("username")) {
                return "getMyAttendance does not accept studentId/enrollmentNo/username — it uses the authenticated identity only.";
            }
            if (input.size() > 0) {
                return "getMyAttendance expects no input (empty object).";
            }
        }
        return null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) return ToolResult.invalidInput(validation);
        if (!isAuthorized(context, input)) {
            var user = userRepository.findByUsername(context.principal().getUsername()).orElse(null);
            if (user == null) return ToolResult.unauthorized("User not found.");
            if (!"STUDENT".equals(user.getRole().name())) return ToolResult.unauthorized("Only students can view their own attendance via this tool.");
            if (user.getStudentId() == null) return ToolResult.notFound("Your account is not linked to a student record, so I can't retrieve your attendance.");
            return ToolResult.unauthorized("You are not authorized to access this information.");
        }
        try {
            var user = userRepository.findByUsername(context.principal().getUsername()).orElse(null);
            if (user == null || user.getStudentId() == null) return ToolResult.notFound("Student record not linked.");
            AttendanceSummaryDTO summary = dashboardService.getPersonalSummary(user.getId(), user.getRole().name(), user.getStudentId());
            if (summary == null) return ToolResult.notFound("No attendance data found yet.");
            var threshold = dashboardService.getThreshold();
            var data = new java.util.LinkedHashMap<String, Object>();
            data.put("studentId", summary.studentId().toString());
            data.put("totalSessions", summary.totalSessions());
            data.put("presentCount", summary.presentCount());
            data.put("absentCount", summary.absentCount());
            data.put("excusedCount", summary.excusedCount());
            data.put("attendancePercentage", summary.attendancePercentage());
            data.put("threshold", threshold);
            data.put("belowThreshold", summary.belowThreshold());
            data.put("status", summary.belowThreshold() ? "AT_RISK" : "SAFE");
            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Failed to retrieve attendance: " + e.getMessage());
        }
    }
}
