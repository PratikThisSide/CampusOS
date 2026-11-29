package com.campus.erp.ai.tool;

import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.exam.Exam;
import com.campus.erp.exam.ExamAnalyticsDTO;
import com.campus.erp.exam.ExamAnalyticsService;
import com.campus.erp.exam.ExamRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetCoursePerformanceTool implements Tool {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final ExamAnalyticsService analyticsService;

    public GetCoursePerformanceTool(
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
        return "getCoursePerformance";
    }

    @Override
    public String getDescription() {
        return "Retrieves class average, pass percentage, highest/lowest scores, and grade distribution for a specific course code (e.g. CS101, CS201). Input: {\"courseCode\":\"CS101\"}.";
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

        List<Exam> exams = examRepository.findExamsFiltered(null, course.getId(), null, null);
        if (exams.isEmpty()) {
            return ToolResult.notFound("No examinations found for course " + courseCode);
        }

        Exam targetExam = exams.get(0);
        ExamAnalyticsDTO analytics = analyticsService.getExamAnalytics(targetExam.getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("courseCode", course.getCode());
        data.put("courseName", course.getName());
        data.put("credits", course.getCredits());
        data.put("examTitle", targetExam.getTitle());
        data.put("examType", targetExam.getExamType());
        data.put("classAveragePercentage", analytics.getClassAveragePercentage());
        data.put("highestMarks", analytics.getHighestMarks());
        data.put("lowestMarks", analytics.getLowestMarks());
        data.put("totalAppeared", analytics.getTotalAppeared());
        data.put("passedCount", analytics.getPassedCount());
        data.put("failedCount", analytics.getFailedCount());
        data.put("passPercentage", analytics.getPassPercentage());
        data.put("gradeDistribution", analytics.getGradeDistribution());

        return ToolResult.success(data);
    }
}
