package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.InterventionEvent;
import com.campus.erp.academic.intervention.InterventionEventRepository;
import com.campus.erp.academic.intervention.NoteVisibility;
import com.campus.erp.academic.intervention.dto.AiCaseSummaryDTO;
import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.RiskFactorEvidence;
import com.campus.erp.ai.AiService;
import com.campus.erp.ai.llm.LlmProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AcademicCaseSummaryAiService {

    private static final Logger log = LoggerFactory.getLogger(AcademicCaseSummaryAiService.class);

    private final AiService aiService;
    private final InterventionEventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public AcademicCaseSummaryAiService(
            AiService aiService,
            InterventionEventRepository eventRepository,
            ObjectMapper objectMapper
    ) {
        this.aiService = aiService;
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    public AiCaseSummaryDTO generateCaseSummary(AcademicIntervention intervention, boolean isStudentScoped) {
        if (intervention == null) {
            throw new IllegalArgumentException("Intervention cannot be null");
        }

        AcademicRiskAssessment source = intervention.getSourceAssessment();
        AcademicRiskAssessment reassess = intervention.getReassessment();

        // Query timeline respecting student scope
        List<InterventionEvent> events;
        if (isStudentScoped) {
            events = eventRepository.findByInterventionIdAndVisibilityOrderByCreatedAtAsc(
                    intervention.getId(), NoteVisibility.STUDENT_VISIBLE
            );
        } else {
            events = eventRepository.findByInterventionIdOrderByCreatedAtAsc(intervention.getId());
        }

        List<String> keyFactors = new ArrayList<>();
        if (source != null && source.getFactorEvidences() != null) {
            for (RiskFactorEvidence ev : source.getFactorEvidences()) {
                if (ev.getPointsContributed() != null && ev.getPointsContributed() > 0) {
                    keyFactors.add(ev.getFactorName() + ": " + ev.getObservedValue() + " (" + ev.getSeverity() + ")");
                }
            }
        }

        // Build deterministic fallback summary first
        StringBuilder fallbackSummary = new StringBuilder();
        fallbackSummary.append("Student ").append(intervention.getStudent().getFirstName())
                .append(" ").append(intervention.getStudent().getLastName())
                .append(" (").append(intervention.getStudent().getEnrollmentNo()).append(")")
                .append(" entered academic intervention for ").append(intervention.getTitle())
                .append(" with initial risk score ").append(intervention.getInitialRiskScore())
                .append(" (").append(intervention.getInitialRiskLevel()).append("). ")
                .append("Current status is ").append(intervention.getStatus())
                .append(" with health state ").append(intervention.getHealth()).append(". ");

        if (intervention.getAssignedFaculty() != null) {
            fallbackSummary.append("Assigned faculty owner: ")
                    .append(intervention.getAssignedFaculty().getFirstName())
                    .append(" ").append(intervention.getAssignedFaculty().getLastName()).append(". ");
        }

        if (intervention.getOutcome() != null) {
            fallbackSummary.append("Reassessment outcome evaluated as ")
                    .append(intervention.getOutcome())
                    .append(" (Delta: ").append(intervention.getScoreDelta()).append("). ");
        }

        String nextStep = determineNextActionRecommendation(intervention);

        if (!aiService.isAvailable()) {
            return new AiCaseSummaryDTO(
                    fallbackSummary.toString(),
                    keyFactors,
                    intervention.getStatus().name(),
                    nextStep,
                    0.85,
                    "DETERMINISTIC_ENGINE"
            );
        }

        try {
            Map<String, Object> facts = new LinkedHashMap<>();
            facts.put("student", Map.of(
                    "enrollmentNo", intervention.getStudent().getEnrollmentNo(),
                    "name", intervention.getStudent().getFirstName() + " " + intervention.getStudent().getLastName(),
                    "department", intervention.getStudent().getDepartment() != null ? intervention.getStudent().getDepartment().getName() : "General"
            ));
            facts.put("intervention", Map.of(
                    "type", intervention.getInterventionType().name(),
                    "priority", intervention.getPriority().name(),
                    "status", intervention.getStatus().name(),
                    "health", intervention.getHealth().name(),
                    "isOverdue", intervention.isOverdue(),
                    "initialRiskScore", intervention.getInitialRiskScore(),
                    "initialRiskLevel", intervention.getInitialRiskLevel().name()
            ));
            if (intervention.getOutcome() != null) {
                facts.put("reassessment", Map.of(
                        "newScore", intervention.getReassessmentRiskScore() != null ? intervention.getReassessmentRiskScore() : 0.0,
                        "newLevel", intervention.getReassessmentRiskLevel() != null ? intervention.getReassessmentRiskLevel().name() : "UNKNOWN",
                        "scoreDelta", intervention.getScoreDelta() != null ? intervention.getScoreDelta() : 0.0,
                        "outcome", intervention.getOutcome().name()
                ));
            }
            facts.put("riskFactors", keyFactors);

            List<String> eventSummaries = events.stream()
                    .map(e -> e.getAction() + " at " + e.getCreatedAt() + (e.getNotes() != null ? ": " + e.getNotes() : ""))
                    .toList();
            facts.put("timelineEvents", eventSummaries);

            String prompt = "You are the CampusOS Academic Case Intelligence Analyst. " +
                    "Using strictly the provided ERP facts and NOTHING else, generate a concise academic case summary. " +
                    "NEVER invent marks, attendance numbers, or events. " +
                    "Respond ONLY with a JSON object in this exact schema: " +
                    "{\"summary\": \"<2-3 sentence grounded summary>\", \"keyFactors\": [\"<str>\"], \"currentState\": \"<str>\", \"recommendedNextStep\": \"<str>\", \"confidence\": <0.0-1.0>}\n" +
                    "ERP Facts:\n" + objectMapper.writeValueAsString(facts);

            LlmProvider.ChatRequest req = new LlmProvider.ChatRequest(
                    "You are a strictly fact-grounded academic assistant. Output valid JSON only.",
                    prompt
            );
            LlmProvider.LlmResponse res = aiService.chat(req);

            if (res != null && res.success() && res.content() != null) {
                JsonNode root = parseJson(res.content());
                if (root != null && root.has("summary")) {
                    List<String> factors = new ArrayList<>();
                    if (root.has("keyFactors") && root.get("keyFactors").isArray()) {
                        for (JsonNode f : root.get("keyFactors")) {
                            factors.add(f.asText());
                        }
                    }
                    if (factors.isEmpty()) factors = keyFactors;

                    String aiNextStep = root.has("recommendedNextStep") ? root.get("recommendedNextStep").asText() : nextStep;
                    Double conf = root.has("confidence") ? root.get("confidence").asDouble() : 0.88;

                    return new AiCaseSummaryDTO(
                            root.get("summary").asText(),
                            factors,
                            root.has("currentState") ? root.get("currentState").asText() : intervention.getStatus().name(),
                            aiNextStep,
                            Math.min(1.0, Math.max(0.1, conf)),
                            aiService.getActiveProviderName()
                    );
                }
            }
        } catch (Exception e) {
            log.warn("AI case summary generation encountered error: {}. Using deterministic summary.", e.getMessage());
        }

        return new AiCaseSummaryDTO(
                fallbackSummary.toString(),
                keyFactors,
                intervention.getStatus().name(),
                nextStep,
                0.85,
                "DETERMINISTIC_FALLBACK"
        );
    }

    private String determineNextActionRecommendation(AcademicIntervention iv) {
        return switch (iv.getStatus()) {
            case RECOMMENDED -> "Assign an eligible faculty mentor to establish case ownership and review initial action plan.";
            case ASSIGNED -> "Await faculty acknowledgment or issue a reminder if approaching the 48-hour SLA deadline.";
            case ACKNOWLEDGED -> "Conduct initial counseling session and advance case status to IN_PROGRESS.";
            case IN_PROGRESS -> iv.isOverdue()
                    ? "Case is past due date; accelerate remaining milestones or escalate to Department HOD."
                    : "Complete planned academic remediation sessions and record progress notes.";
            case COMPLETED -> "Conduct post-intervention reassessment against authoritative academic risk engine to evaluate student trajectory.";
            case REASSESSED -> iv.getOutcome() != null && iv.getOutcome().isPositive()
                    ? "Reassessment shows improvement; proceed to mark case as RESOLVED."
                    : "Reassessment indicates persistent or deteriorating risk; initiate departmental escalation or follow-up counseling.";
            case ESCALATED -> "Department HOD or Academic Committee review required to reassign or define corrective roadmap.";
            case RESOLVED -> "Case concluded successfully; monitor for recurring risk patterns over the next academic semester.";
            case CANCELLED -> "Case terminated. No further actions required.";
        };
    }

    private JsonNode parseJson(String text) {
        try {
            String trimmed = text.trim();
            if (trimmed.startsWith("```json")) trimmed = trimmed.substring(7);
            else if (trimmed.startsWith("```")) trimmed = trimmed.substring(3);
            if (trimmed.endsWith("```")) trimmed = trimmed.substring(0, trimmed.length() - 3);
            return objectMapper.readTree(trimmed.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
