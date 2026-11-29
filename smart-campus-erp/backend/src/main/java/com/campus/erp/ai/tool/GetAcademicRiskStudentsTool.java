package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.AcademicRiskStudentDTO;
import com.campus.erp.exam.ExamAnalyticsService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetAcademicRiskStudentsTool implements Tool {

    private final ExamAnalyticsService analyticsService;

    public GetAcademicRiskStudentsTool(ExamAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getAcademicRiskStudents";
    }

    @Override
    public String getDescription() {
        return "Identifies students at academic risk based on low CGPA (< 5.5), active backlogs/course fails, or low attendance. Input: {\"threshold\":5.0}. Available to Faculty, HOD, and Admin.";
    }

    @Override
    public String getInputSchema() {
        return "{\"threshold\":5.0}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.FACULTY || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (!isAuthorized(context, input)) {
            return ToolResult.unauthorized("Students cannot access institutional academic risk lists");
        }

        Double threshold = input != null && input.has("threshold") ? input.get("threshold").asDouble() : 5.5;
        List<AcademicRiskStudentDTO> riskList = analyticsService.getAcademicRiskStudents(null, threshold);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("riskCount", riskList.size());
        data.put("thresholdApplied", threshold);

        List<Map<String, Object>> students = new ArrayList<>();
        for (AcademicRiskStudentDTO s : riskList) {
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("studentName", s.getStudentName());
            sm.put("enrollmentNo", s.getEnrollmentNo());
            sm.put("department", s.getDepartmentName());
            sm.put("semester", s.getSemester());
            sm.put("cgpa", s.getCumulativeGpa());
            sm.put("failedCourses", s.getFailedCoursesCount());
            sm.put("attendancePercentage", s.getAttendancePercentage());
            sm.put("standing", s.getStanding());
            sm.put("riskFactors", s.getRiskFactors());
            students.add(sm);
        }
        data.put("students", students);

        return ToolResult.success(data);
    }
}
