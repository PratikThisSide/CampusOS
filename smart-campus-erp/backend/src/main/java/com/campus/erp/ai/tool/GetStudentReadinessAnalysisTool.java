package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.placement.PlacementReadinessService;
import com.campus.erp.placement.StudentSkillProfile;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class GetStudentReadinessAnalysisTool implements Tool {

    private final PlacementReadinessService readinessService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetStudentReadinessAnalysisTool(PlacementReadinessService readinessService,
                                           StudentRepository studentRepository,
                                           UserRepository userRepository) {
        this.readinessService = readinessService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getStudentReadinessAnalysis";
    }

    @Override
    public String getDescription() {
        return "Performs AI skill gap and placement readiness analysis for a student with granular scores in DSA, Core CS, Aptitude, Soft Skills, and Mock Interviews. Input: {\"studentId\":\"<optional>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"studentId\":\"string-optional\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        Student student = null;
        if (input != null && input.has("studentId") && !input.get("studentId").asText().isBlank()) {
            String q = input.get("studentId").asText().trim();
            try {
                student = studentRepository.findById(UUID.fromString(q)).orElse(null);
            } catch (Exception e) {
                student = studentRepository.findByEnrollmentNo(q).orElse(null);
            }
        }

        if (student == null && context != null && context.getUserId() != null) {
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                student = studentRepository.findById(u.getStudentId()).orElse(null);
            }
        }

        if (student == null) {
            return ToolResult.error("Student profile not found.");
        }

        StudentSkillProfile profile = readinessService.getOrCreateProfile(student.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("studentName", student.getFullName());
        data.put("enrollmentNo", student.getEnrollmentNo());
        data.put("compositeReadiness", profile.getCompositeReadiness() + "%");
        data.put("targetRole", profile.getTargetRole());
        data.put("dsaScore", profile.getDsaScore() + "%");
        data.put("coreCsScore", profile.getCoreCsScore() + "%");
        data.put("aptitudeScore", profile.getAptitudeScore() + "%");
        data.put("softSkillsScore", profile.getSoftSkillsScore() + "%");
        data.put("mockInterviewScore", profile.getMockInterviewScore() + "%");
        data.put("primarySkills", profile.getPrimarySkills());
        data.put("recommendations", readinessService.generateCareerRecommendations(profile));

        return ToolResult.success(data);
    }
}
