package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.ExamAnalyticsService;
import com.campus.erp.exam.ExamDTO;
import com.campus.erp.exam.ExamService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetExamStatisticsTool implements Tool {

    private final ExamService examService;
    private final ExamAnalyticsService analyticsService;

    public GetExamStatisticsTool(ExamService examService, ExamAnalyticsService analyticsService) {
        this.examService = examService;
        this.analyticsService = analyticsService;
    }

    @Override
    public String getName() {
        return "getExamStatistics";
    }

    @Override
    public String getDescription() {
        return "Retrieves institutional examination schedule statistics, upcoming exams, and result processing/publication counts. Input: {}.";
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
        Map<String, Object> overview = analyticsService.getOverallExamOverview();
        List<ExamDTO> exams = examService.listExamsFiltered(null, null, null, null);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("statusCounts", overview);
        data.put("totalExamsConfigured", exams.size());

        List<Map<String, Object>> recentExams = new ArrayList<>();
        for (int i = 0; i < Math.min(exams.size(), 8); i++) {
            ExamDTO e = exams.get(i);
            Map<String, Object> em = new LinkedHashMap<>();
            em.put("title", e.getTitle());
            em.put("courseCode", e.getCourseCode());
            em.put("examDate", e.getExamDate());
            em.put("time", e.getStartTime() + " - " + e.getEndTime());
            em.put("room", e.getRoomNumber());
            em.put("status", e.getStatus());
            em.put("registeredStudents", e.getRegisteredCount());
            recentExams.add(em);
        }
        data.put("examsList", recentExams);

        return ToolResult.success(data);
    }
}
