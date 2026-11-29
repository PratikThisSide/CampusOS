package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.dto.FacultyCandidateDTO;
import com.campus.erp.ai.AiService;
import com.campus.erp.ai.llm.LlmProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AcademicInterventionAiRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(AcademicInterventionAiRecommendationService.class);

    private final AiService aiService;
    private final SmartFacultyAssignmentService facultyAssignmentService;
    private final ObjectMapper objectMapper;

    public record AssignmentRecommendationResult(
            UUID selectedFacultyId,
            String selectedFacultyName,
            String reason,
            Double confidence,
            boolean aiAssisted,
            String provider
    ) {}

    public AcademicInterventionAiRecommendationService(
            AiService aiService,
            SmartFacultyAssignmentService facultyAssignmentService,
            ObjectMapper objectMapper
    ) {
        this.aiService = aiService;
        this.facultyAssignmentService = facultyAssignmentService;
        this.objectMapper = objectMapper;
    }

    public AssignmentRecommendationResult recommendFaculty(AcademicIntervention intervention) {
        if (intervention == null || intervention.getStudent() == null) {
            throw new IllegalArgumentException("Valid intervention and student required");
        }

        UUID studentId = intervention.getStudent().getId();
        List<FacultyCandidateDTO> candidates = facultyAssignmentService.getRankedCandidates(studentId);

        if (candidates.isEmpty()) {
            return new AssignmentRecommendationResult(
                    null,
                    null,
                    "No eligible faculty candidates available in the system.",
                    0.0,
                    false,
                    "RULE_ENGINE"
            );
        }

        FacultyCandidateDTO topDeterministic = candidates.get(0);

        // Fallback if AI service is not available
        if (!aiService.isAvailable()) {
            return new AssignmentRecommendationResult(
                    topDeterministic.facultyId(),
                    topDeterministic.facultyName(),
                    "Selected based on top deterministic ranking (" + topDeterministic.rationale() + ").",
                    topDeterministic.compositeScore(),
                    false,
                    "DETERMINISTIC_RANKING"
            );
        }

        try {
            // Build strictly authorized prompt
            Map<String, Object> promptData = new LinkedHashMap<>();
            promptData.put("studentRisk", Map.of(
                    "initialScore", intervention.getInitialRiskScore() != null ? intervention.getInitialRiskScore() : 0.0,
                    "riskLevel", intervention.getInitialRiskLevel() != null ? intervention.getInitialRiskLevel().name() : "MODERATE"
            ));
            promptData.put("intervention", Map.of(
                    "type", intervention.getInterventionType().name(),
                    "priority", intervention.getPriority().name(),
                    "title", intervention.getTitle()
            ));

            List<Map<String, Object>> candidateMaps = new ArrayList<>();
            for (FacultyCandidateDTO c : candidates.stream().limit(5).toList()) {
                candidateMaps.add(Map.of(
                        "facultyId", c.facultyId().toString(),
                        "facultyName", c.facultyName(),
                        "departmentMatch", c.departmentMatch(),
                        "courseMatch", c.courseMatch(),
                        "activeInterventionsCount", c.activeInterventionsCount(),
                        "compositeScore", c.compositeScore()
                ));
            }
            promptData.put("eligibleCandidates", candidateMaps);

            String userMessage = objectMapper.writeValueAsString(promptData);
            String systemPrompt = "You are the CampusOS Academic Case Intelligence Advisor. " +
                    "Analyze the student risk and eligible faculty candidates. " +
                    "Select the single best faculty owner from the provided eligibleCandidates list. " +
                    "Respond ONLY with a valid JSON object in this exact schema: " +
                    "{\"selectedFacultyId\": \"<UUID>\", \"reason\": \"<detailed rationale>\", \"confidence\": <0.0-1.0>}";

            LlmProvider.ChatRequest chatReq = new LlmProvider.ChatRequest(systemPrompt, userMessage);
            LlmProvider.LlmResponse response = aiService.chat(chatReq);

            if (response != null && response.success() && response.content() != null) {
                JsonNode root = parseJson(response.content());
                if (root != null && root.has("selectedFacultyId")) {
                    String selectedIdStr = root.get("selectedFacultyId").asText();
                    try {
                        UUID selectedId = UUID.fromString(selectedIdStr);
                        // CRITICAL: Validate that the selected faculty exists in the eligible candidates list!
                        Optional<FacultyCandidateDTO> matching = candidates.stream()
                                .filter(c -> c.facultyId().equals(selectedId))
                                .findFirst();

                        if (matching.isPresent()) {
                            double conf = root.has("confidence") ? root.get("confidence").asDouble() : 0.85;
                            // Require at least 0.50 confidence
                            if (conf >= 0.50) {
                                String reason = root.has("reason") ? root.get("reason").asText() : matching.get().rationale();
                                return new AssignmentRecommendationResult(
                                        matching.get().facultyId(),
                                        matching.get().facultyName(),
                                        reason,
                                        Math.min(1.0, Math.max(0.1, conf)),
                                        true,
                                        aiService.getActiveProviderName()
                                );
                            } else {
                                log.warn("AI confidence too low ({}), falling back to deterministic candidate", conf);
                            }
                        } else {
                            log.warn("AI selected faculty ID {} not in eligible candidates set, falling back", selectedIdStr);
                        }
                    } catch (Exception e) {
                        log.warn("Error parsing selected faculty UUID from AI response: {}", e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("AI assignment advisor encountered error: {}. Falling back to deterministic ranking.", e.getMessage());
        }

        // Fallback to top deterministic
        return new AssignmentRecommendationResult(
                topDeterministic.facultyId(),
                topDeterministic.facultyName(),
                "Deterministic fallback: Selected highest-ranked eligible faculty based on capacity and departmental alignment.",
                topDeterministic.compositeScore(),
                false,
                "DETERMINISTIC_FALLBACK"
        );
    }

    private JsonNode parseJson(String text) {
        try {
            String trimmed = text.trim();
            if (trimmed.startsWith("```json")) {
                trimmed = trimmed.substring(7);
            } else if (trimmed.startsWith("```")) {
                trimmed = trimmed.substring(3);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
            return objectMapper.readTree(trimmed.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
