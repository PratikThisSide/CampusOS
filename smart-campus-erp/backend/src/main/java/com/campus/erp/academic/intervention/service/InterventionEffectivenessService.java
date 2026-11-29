package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.InterventionOutcome;
import com.campus.erp.academic.intervention.dto.FactorEffectivenessDTO;
import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.RiskFactorEvidence;
import com.campus.erp.academic.risk.RiskFactorSeverity;
import com.campus.erp.academic.risk.RiskFactorType;
import com.campus.erp.academic.risk.RiskLevel;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class InterventionEffectivenessService {

    private final ObjectMapper objectMapper;

    public record EffectivenessEvaluation(
            double initialRiskScore,
            RiskLevel initialRiskLevel,
            double reassessmentRiskScore,
            RiskLevel reassessmentRiskLevel,
            double scoreDelta,
            double percentageChange,
            InterventionOutcome outcome,
            List<FactorEffectivenessDTO> factorEffectiveness,
            String factorEffectivenessJson
    ) {}

    public InterventionEffectivenessService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public EffectivenessEvaluation evaluateEffectiveness(
            AcademicIntervention intervention,
            AcademicRiskAssessment reassessment
    ) {
        if (intervention == null) {
            throw new IllegalArgumentException("Intervention cannot be null");
        }

        AcademicRiskAssessment source = intervention.getSourceAssessment();
        double initialScore = intervention.getInitialRiskScore() != null ? intervention.getInitialRiskScore()
                : (source != null ? source.getRiskScore() : 0.0);
        RiskLevel initialLevel = intervention.getInitialRiskLevel() != null ? intervention.getInitialRiskLevel()
                : (source != null ? source.getRiskLevel() : RiskLevel.MODERATE);

        if (reassessment == null) {
            return new EffectivenessEvaluation(
                    initialScore,
                    initialLevel,
                    0.0,
                    null,
                    0.0,
                    0.0,
                    InterventionOutcome.INSUFFICIENT_DATA,
                    Collections.emptyList(),
                    "[]"
            );
        }

        double newScore = reassessment.getRiskScore();
        RiskLevel newLevel = reassessment.getRiskLevel();

        double delta = Math.round((newScore - initialScore) * 100.0) / 100.0;
        double pctChange = initialScore > 0.0
                ? Math.round(((newScore - initialScore) / initialScore) * 10000.0) / 100.0
                : 0.0;

        // Deterministic outcome calculation
        InterventionOutcome outcome;
        if (delta <= -5.0 || isLevelBetter(newLevel, initialLevel)) {
            outcome = InterventionOutcome.IMPROVED;
        } else if (delta >= 5.0 || isLevelWorse(newLevel, initialLevel)) {
            if (newLevel == RiskLevel.CRITICAL) {
                outcome = InterventionOutcome.FAILED;
            } else {
                outcome = InterventionOutcome.DETERIORATED;
            }
        } else {
            outcome = InterventionOutcome.STABLE;
        }

        // Compare all 6 risk factors
        List<FactorEffectivenessDTO> factorBreakdown = evaluateFactorEffectiveness(source, reassessment);

        String factorJson = "[]";
        try {
            factorJson = objectMapper.writeValueAsString(factorBreakdown);
        } catch (Exception ignored) {}

        return new EffectivenessEvaluation(
                initialScore,
                initialLevel,
                newScore,
                newLevel,
                delta,
                pctChange,
                outcome,
                factorBreakdown,
                factorJson
        );
    }

    public List<FactorEffectivenessDTO> evaluateFactorEffectiveness(
            AcademicRiskAssessment before,
            AcademicRiskAssessment after
    ) {
        Map<RiskFactorType, RiskFactorEvidence> beforeMap = new EnumMap<>(RiskFactorType.class);
        if (before != null && before.getFactorEvidences() != null) {
            for (RiskFactorEvidence ev : before.getFactorEvidences()) {
                if (ev.getFactorType() != null) {
                    beforeMap.put(ev.getFactorType(), ev);
                }
            }
        }

        Map<RiskFactorType, RiskFactorEvidence> afterMap = new EnumMap<>(RiskFactorType.class);
        if (after != null && after.getFactorEvidences() != null) {
            for (RiskFactorEvidence ev : after.getFactorEvidences()) {
                if (ev.getFactorType() != null) {
                    afterMap.put(ev.getFactorType(), ev);
                }
            }
        }

        List<FactorEffectivenessDTO> factors = new ArrayList<>();
        for (RiskFactorType type : RiskFactorType.values()) {
            RiskFactorEvidence bEv = beforeMap.get(type);
            RiskFactorEvidence aEv = afterMap.get(type);

            Double bPoints = bEv != null && bEv.getPointsContributed() != null ? bEv.getPointsContributed() : 0.0;
            Double aPoints = aEv != null && aEv.getPointsContributed() != null ? aEv.getPointsContributed() : 0.0;
            double fDelta = Math.round((aPoints - bPoints) * 100.0) / 100.0;

            RiskFactorSeverity bSev = bEv != null ? bEv.getSeverity() : RiskFactorSeverity.LOW;
            RiskFactorSeverity aSev = aEv != null ? aEv.getSeverity() : RiskFactorSeverity.LOW;

            String status;
            if (fDelta <= -1.0 || isSeverityBetter(aSev, bSev)) {
                status = "IMPROVED";
            } else if (fDelta >= 1.0 || isSeverityWorse(aSev, bSev)) {
                status = "DETERIORATED";
            } else {
                status = "STABLE";
            }

            String factorName = bEv != null ? bEv.getFactorName() : (aEv != null ? aEv.getFactorName() : type.name());
            String explanation = String.format("%s: Points changed from %.1f to %.1f (delta: %+.1f). Risk severity shifted from %s to %s.",
                    factorName, bPoints, aPoints, fDelta, bSev, aSev);

            factors.add(new FactorEffectivenessDTO(
                    type,
                    factorName,
                    bPoints,
                    aPoints,
                    fDelta,
                    bSev,
                    aSev,
                    status,
                    explanation
            ));
        }

        return factors;
    }

    public List<FactorEffectivenessDTO> parseFactorEffectivenessJson(String json) {
        if (json == null || json.isBlank() || json.equals("[]")) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<FactorEffectivenessDTO>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private boolean isLevelBetter(RiskLevel newLevel, RiskLevel oldLevel) {
        return levelOrdinal(newLevel) < levelOrdinal(oldLevel);
    }

    private boolean isLevelWorse(RiskLevel newLevel, RiskLevel oldLevel) {
        return levelOrdinal(newLevel) > levelOrdinal(oldLevel);
    }

    private int levelOrdinal(RiskLevel level) {
        if (level == null) return 0;
        return switch (level) {
            case LOW -> 1;
            case MODERATE -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }

    private boolean isSeverityBetter(RiskFactorSeverity newSev, RiskFactorSeverity oldSev) {
        return severityOrdinal(newSev) < severityOrdinal(oldSev);
    }

    private boolean isSeverityWorse(RiskFactorSeverity newSev, RiskFactorSeverity oldSev) {
        return severityOrdinal(newSev) > severityOrdinal(oldSev);
    }

    private int severityOrdinal(RiskFactorSeverity sev) {
        if (sev == null) return 0;
        return switch (sev) {
            case NONE -> 0;
            case LOW -> 1;
            case MODERATE -> 2;
            case HIGH -> 3;
            case CRITICAL -> 4;
        };
    }
}
