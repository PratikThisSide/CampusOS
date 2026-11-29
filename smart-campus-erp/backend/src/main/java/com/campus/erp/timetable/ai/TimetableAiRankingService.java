package com.campus.erp.timetable.ai;

import com.campus.erp.ai.AiService;
import com.campus.erp.ai.llm.LlmProvider;
import com.campus.erp.timetable.TimetableEntry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TimetableAiRankingService {

    private static final Logger log = LoggerFactory.getLogger(TimetableAiRankingService.class);

    private final AiService aiService;
    private final ObjectMapper objectMapper;

    public TimetableAiRankingService(AiService aiService, ObjectMapper objectMapper) {
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    public AiSubstitutionRankingResponse rankCandidates(TimetableEntry entry, List<CandidateFacultyDTO> candidates, String triggerReason) {
        if (candidates.isEmpty()) {
            return new AiSubstitutionRankingResponse(
                    null,
                    "No eligible clash-free substitute faculty found.",
                    0.0,
                    Collections.emptyList(),
                    "rule_engine",
                    "deterministic"
            );
        }

        // Default top deterministic candidate
        CandidateFacultyDTO topCandidate = candidates.get(0);
        List<UUID> alternatives = candidates.stream()
                .skip(1)
                .map(CandidateFacultyDTO::facultyId)
                .toList();

        if (!aiService.isAvailable()) {
            return new AiSubstitutionRankingResponse(
                    topCandidate.facultyId(),
                    String.format("Top deterministic candidate selected based on compatibility (%.0f%%) and workload (%d/%d slots). %s",
                            topCandidate.subjectCompatibility() * 100,
                            topCandidate.currentWeeklySlots(),
                            topCandidate.maxWeeklySlots(),
                            topCandidate.matchRationale()),
                    topCandidate.compositeScore(),
                    alternatives,
                    "rule_engine",
                    "deterministic"
            );
        }

        try {
            String prompt = buildPrompt(entry, candidates, triggerReason);
            var response = aiService.chat(new LlmProvider.ChatRequest(
                    "You are the CampusOS Autonomous Timetable Scheduler. Respond only with valid JSON.",
                    prompt
            ));

            if (response != null && response.success() && response.content() != null) {
                JsonNode root = parseJsonFromLlm(response.content());
                if (root != null && root.has("selectedFacultyId")) {
                    String selectedIdStr = root.get("selectedFacultyId").asText();
                    UUID selectedId = UUID.fromString(selectedIdStr);

                    boolean validCandidate = candidates.stream().anyMatch(c -> c.facultyId().equals(selectedId));
                    if (validCandidate) {
                        String reason = root.has("reason") ? root.get("reason").asText() : topCandidate.matchRationale();
                        Double conf = root.has("confidence") ? root.get("confidence").asDouble() : topCandidate.compositeScore();

                        List<UUID> parsedAlternatives = new ArrayList<>();
                        if (root.has("alternatives") && root.get("alternatives").isArray()) {
                            for (JsonNode altNode : root.get("alternatives")) {
                                try {
                                    UUID altId = UUID.fromString(altNode.asText());
                                    if (candidates.stream().anyMatch(c -> c.facultyId().equals(altId)) && !altId.equals(selectedId)) {
                                        parsedAlternatives.add(altId);
                                    }
                                } catch (Exception ignored) {}
                            }
                        }
                        if (parsedAlternatives.isEmpty()) parsedAlternatives = alternatives;

                        return new AiSubstitutionRankingResponse(
                                selectedId,
                                reason,
                                Math.min(1.0, Math.max(0.1, conf)),
                                parsedAlternatives,
                                aiService.getActiveProviderName(),
                                response.model() != null ? response.model() : "local"
                        );
                    }
                }
            }
        } catch (Exception e) {
            log.warn("AI LLM ranking parsing encountered error, falling back to deterministic candidate: {}", e.getMessage());
        }

        // Graceful fallback
        return new AiSubstitutionRankingResponse(
                topCandidate.facultyId(),
                String.format("Candidate %s chosen by ERP deterministic substitution algorithm: %s",
                        topCandidate.fullName(), topCandidate.matchRationale()),
                topCandidate.compositeScore(),
                alternatives,
                "rule_engine",
                "deterministic"
        );
    }

    private String buildPrompt(TimetableEntry entry, List<CandidateFacultyDTO> candidates, String triggerReason) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are the CampusOS Autonomous Timetable Scheduler.\n");
        sb.append("An affected class period needs an immediate substitute teacher.\n\n");
        sb.append("CLASS DETAILS:\n");
        sb.append("- Course: ").append(entry.getCourse().getCode()).append(" - ").append(entry.getCourse().getName()).append("\n");
        sb.append("- Section: ").append(entry.getSection().getSectionName()).append("\n");
        sb.append("- Room: ").append(entry.getClassroom().getRoomNumber()).append("\n");
        sb.append("- Day/Slot: ").append(entry.getTimeSlot().getDayOfWeek()).append(" ").append(entry.getTimeSlot().getSlotLabel()).append("\n");
        sb.append("- Reason: ").append(triggerReason != null ? triggerReason : "Faculty absence").append("\n\n");
        sb.append("PRE-VALIDATED CANDIDATES (All are available and free of clashes):\n");

        for (CandidateFacultyDTO c : candidates) {
            sb.append(String.format("- ID: %s | Name: %s | Dept: %s | Compatibility: %.2f | Current Workload: %d/%d slots | Score: %.2f | %s\n",
                    c.facultyId(), c.fullName(), c.departmentName(), c.subjectCompatibility(), c.currentWeeklySlots(), c.maxWeeklySlots(), c.compositeScore(), c.matchRationale()));
        }

        sb.append("\nTASK: Choose the best candidate to minimize academic disruption and balance faculty workload.\n");
        sb.append("Respond STRICTLY with valid JSON only in this schema:\n");
        sb.append("{\n");
        sb.append("  \"selectedFacultyId\": \"<UUID from list>\",\n");
        sb.append("  \"reason\": \"<Concise 1-sentence rationale>\",\n");
        sb.append("  \"confidence\": 0.90,\n");
        sb.append("  \"alternatives\": [\"<UUID>\"]\n");
        sb.append("}\n");

        return sb.toString();
    }

    private JsonNode parseJsonFromLlm(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start >= 0 && end > start) {
                String jsonSub = text.substring(start, end + 1);
                return objectMapper.readTree(jsonSub);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
