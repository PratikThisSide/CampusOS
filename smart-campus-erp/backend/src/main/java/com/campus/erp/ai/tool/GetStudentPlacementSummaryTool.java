package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.placement.PlacementAnalyticsService;
import com.campus.erp.placement.StudentPlacementSummaryDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class GetStudentPlacementSummaryTool implements Tool {

    private final PlacementAnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetStudentPlacementSummaryTool(PlacementAnalyticsService analyticsService,
                                         StudentRepository studentRepository,
                                         UserRepository userRepository) {
        this.analyticsService = analyticsService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getStudentPlacementSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves comprehensive placement and career summary for a student including placed status, highest offered CTC, active applications, offers, and AI recommendations. Input: {\"studentId\":\"<optional-uuid-or-enrollment>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"studentId\":\"string-optional\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        if (role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.FACULTY || role == UserRole.PRINCIPAL) {
            return true;
        }
        if (role == UserRole.STUDENT) {
            if (input == null || !input.has("studentId") || input.get("studentId").asText().isBlank()) {
                return true;
            }
            String target = input.get("studentId").asText().trim();
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                Optional<Student> student = studentRepository.findById(u.getStudentId());
                return student.isPresent() && (student.get().getId().toString().equalsIgnoreCase(target) ||
                        student.get().getEnrollmentNo().equalsIgnoreCase(target));
            }
        }
        return false;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        Student targetStudent = null;
        if (input != null && input.has("studentId") && !input.get("studentId").asText().isBlank()) {
            String q = input.get("studentId").asText().trim();
            try {
                targetStudent = studentRepository.findById(UUID.fromString(q)).orElse(null);
            } catch (Exception e) {
                targetStudent = studentRepository.findByEnrollmentNo(q).orElse(null);
            }
        }

        if (targetStudent == null && context != null && context.getUserId() != null) {
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                targetStudent = studentRepository.findById(u.getStudentId()).orElse(null);
            }
        }

        if (targetStudent == null) {
            return ToolResult.error("Student profile not found.");
        }

        StudentPlacementSummaryDTO summary = analyticsService.getStudentSummary(targetStudent.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("studentId", summary.getStudentId());
        data.put("studentName", summary.getStudentName());
        data.put("enrollmentNo", summary.getEnrollmentNo());
        data.put("department", summary.getDepartmentName());
        data.put("isPlaced", summary.isPlaced());
        data.put("highestOfferedCtc", summary.getHighestOfferedCtc() + " LPA");
        data.put("totalOffers", summary.getActiveOffers().size());
        data.put("totalApplications", summary.getActiveApplications().size());
        data.put("eligibleDrivesCount", summary.getEligibleDrives().size());
        data.put("readinessScore", summary.getSkillProfile() != null ? summary.getSkillProfile().getCompositeReadiness() + "%" : "N/A");
        data.put("aiRecommendations", summary.getAiCareerRecommendations());

        return ToolResult.success(data);
    }
}
