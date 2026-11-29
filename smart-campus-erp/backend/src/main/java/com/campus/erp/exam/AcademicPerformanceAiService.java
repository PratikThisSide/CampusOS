package com.campus.erp.exam;

import com.campus.erp.ai.AiService;
import com.campus.erp.ai.llm.LlmProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AcademicPerformanceAiService {

    private static final Logger log = LoggerFactory.getLogger(AcademicPerformanceAiService.class);

    private final AiService aiService;
    private final ObjectMapper objectMapper;

    public record StudentAcademicInsightDTO(
            String performanceLevel,
            List<String> factors,
            List<String> recommendations,
            Double confidence,
            String summary
    ) {}

    public AcademicPerformanceAiService(AiService aiService) {
        this.aiService = aiService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Generates structured academic performance insight from authoritative ERP facts.
     */
    public StudentAcademicInsightDTO analyzeStudentPerformance(
            int semester,
            double sgpa,
            double cgpa,
            int activeBacklogs,
            int totalCreditsEarned,
            String attendanceRisk
    ) {
        // Fallback default insight generated deterministically
        StudentAcademicInsightDTO fallback = generateDeterministicInsight(semester, sgpa, cgpa, activeBacklogs, attendanceRisk);

        if (!aiService.isAvailable()) {
            return fallback;
        }

        try {
            String prompt = buildPrompt(semester, sgpa, cgpa, activeBacklogs, totalCreditsEarned, attendanceRisk);
            LlmProvider.ChatRequest request = new LlmProvider.ChatRequest(
                    "You are the CampusOS Academic Performance Intelligence Agent. Output ONLY valid raw JSON with keys: performanceLevel, factors (array of strings), recommendations (array of strings), confidence (number between 0 and 1), summary (string). Use strictly neutral academic terminology.",
                    prompt,
                    List.of(),
                    0.2
            );

            LlmProvider.LlmResponse response = aiService.chat(request);
            if (response == null || response.content() == null || response.content().isBlank()) {
                return fallback;
            }

            return parseAndValidateAiResponse(response.content(), fallback);
        } catch (Exception ex) {
            log.warn("AcademicPerformanceAiService failed to query LLM, returning deterministic fallback: {}", ex.getMessage());
            return fallback;
        }
    }

    private String buildPrompt(int semester, double sgpa, double cgpa, int backlogs, int credits, String attendanceRisk) {
        return "Evaluate the following authoritative student academic facts:\n" +
                "- Semester: " + semester + "\n" +
                "- Current SGPA: " + sgpa + "\n" +
                "- Cumulative CGPA: " + cgpa + "\n" +
                "- Active Backlogs: " + backlogs + "\n" +
                "- Earned Credits: " + credits + "\n" +
                "- Attendance Risk Level: " + (attendanceRisk != null ? attendanceRisk : "NORMAL") + "\n\n" +
                "Respond in JSON format only:";
    }

    private StudentAcademicInsightDTO parseAndValidateAiResponse(String jsonContent, StudentAcademicInsightDTO fallback) {
        try {
            String cleaned = jsonContent.trim();
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.substring(7);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
            cleaned = cleaned.trim();

            JsonNode root = objectMapper.readTree(cleaned);

            String level = root.hasNonNull("performanceLevel") ? root.get("performanceLevel").asText() : fallback.performanceLevel();
            double confidence = root.hasNonNull("confidence") ? root.get("confidence").asDouble() : 0.85;
            String summary = root.hasNonNull("summary") ? root.get("summary").asText() : fallback.summary();

            List<String> factors = new ArrayList<>();
            if (root.has("factors") && root.get("factors").isArray()) {
                for (JsonNode f : root.get("factors")) {
                    factors.add(f.asText());
                }
            } else {
                factors = fallback.factors();
            }

            List<String> recs = new ArrayList<>();
            if (root.has("recommendations") && root.get("recommendations").isArray()) {
                for (JsonNode r : root.get("recommendations")) {
                    recs.add(r.asText());
                }
            } else {
                recs = fallback.recommendations();
            }

            return new StudentAcademicInsightDTO(level, factors, recs, confidence, summary);
        } catch (Exception ex) {
            log.warn("Failed to parse LLM JSON for academic performance insight: {}", ex.getMessage());
            return fallback;
        }
    }

    private StudentAcademicInsightDTO generateDeterministicInsight(
            int semester, double sgpa, double cgpa, int backlogs, String attendanceRisk
    ) {
        String level;
        List<String> factors = new ArrayList<>();
        List<String> recs = new ArrayList<>();

        if (backlogs == 0 && cgpa >= 7.5) {
            level = "EXCELLING";
            factors.add("Consistent high academic achievement across semesters");
            factors.add("Zero backlogs and strong grade-point average (" + cgpa + ")");
            recs.add("Eligible for honours program and competitive research internships");
        } else if (backlogs <= 1 && cgpa >= 6.0) {
            level = "STEADY_PROGRESS";
            factors.add("Satisfactory progression with manageable course load");
            if (backlogs > 0) {
                factors.add("Single backlog course requiring recovery");
                recs.add("Register for remedial examination in upcoming term");
            }
            recs.add("Maintain regular laboratory and tutorial attendance");
        } else if (backlogs <= 3 || cgpa < 5.5) {
            level = "MODERATE_RISK";
            factors.add("Multiple backlogs (" + backlogs + ") impacting academic progression");
            if (cgpa < 5.5) factors.add("Cumulative CGPA (" + cgpa + ") approaching institutional watch threshold");
            if ("HIGH".equalsIgnoreCase(attendanceRisk) || "CRITICAL".equalsIgnoreCase(attendanceRisk)) {
                factors.add("Compounding attendance risk flag detected");
            }
            recs.add("Prioritize backlog course re-evaluation and remedial sessions");
            recs.add("Mandatory weekly mentoring meetings with faculty advisor");
        } else {
            level = "CRITICAL_ACADEMIC_RISK";
            factors.add("Severe credit deficit and " + backlogs + " active backlog courses");
            factors.add("Risk of academic progression denial or semester retention");
            recs.add("Immediate formal academic counseling with Head of Department");
            recs.add("Course load reduction and individualized remediation plan required");
        }

        String summary = "Authoritative performance standing indicates " + level.toLowerCase().replace('_', ' ') +
                " with CGPA " + cgpa + " and " + backlogs + " active backlogs.";

        return new StudentAcademicInsightDTO(level, factors, recs, 0.95, summary);
    }
}
