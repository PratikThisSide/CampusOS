package com.campus.erp.ai.tool;

import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.exam.ExamAnalyticsDTO;
import com.campus.erp.exam.ExamAnalyticsService;
import com.campus.erp.exam.ExamRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetGradeDistributionTool implements Tool {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final ExamAnalyticsService analyticsService;

    public GetGradeDistributionTool(
            CourseRepository courseRepository,
            ExamRepository examRepository,
            ExamAnalyticsService analyticsService
    ) {
        this.courseRepository = courseRepository;
        this.examRepository = examRepository;
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getGradeDistribution";
    }

    @Override
    public String getDescription() {
        return "Retrieves institutional grade distribution counts (O, A+, A, B+, B, C, P, F, AB) for a course code. Input: {\"courseCode\":\"CS101\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"courseCode\":\"CS101\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String courseCode = input != null && input.has("courseCode") ? input.get("courseCode").asText().trim() : null;
        if (courseCode == null || courseCode.isBlank()) {
            return ToolResult.invalidInput("Course code is required (e.g. CS101)");
        }

        Course course = courseRepository.findByCode(courseCode).orElse(null);
        if (course == null) {
            return ToolResult.notFound("Course not found: " + courseCode);
        }

        var exams = examRepository.findExamsFiltered(null, course.getId(), null, null);
        if (exams.isEmpty()) {
            return ToolResult.notFound("No exam results found for course: " + courseCode);
        }

        ExamAnalyticsDTO analytics = analyticsService.getExamAnalytics(exams.get(0).getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("courseCode", course.getCode());
        data.put("courseName", course.getName());
        data.put("examTitle", exams.get(0).getTitle());
        data.put("totalAppeared", analytics.getTotalAppeared());
        data.put("gradeDistribution", analytics.getGradeDistribution());

        return ToolResult.success(data);
    }
}
