package com.campus.erp.academic.intervention.dto;

import java.util.List;

public record AiCaseSummaryDTO(
        String summary,
        List<String> keyFactors,
        String currentState,
        String recommendedNextStep,
        Double confidence,
        String provider,
        String advisoryDisclaimer
) {
    public static final String DEFAULT_DISCLAIMER =
            "AI suggestions are strictly advisory and non-authoritative. Human academic staff retain sole decision-making authority over student interventions, grades, and progression.";

    public AiCaseSummaryDTO(
            String summary,
            List<String> keyFactors,
            String currentState,
            String recommendedNextStep,
            Double confidence,
            String provider
    ) {
        this(summary, keyFactors, currentState, recommendedNextStep, confidence, provider, DEFAULT_DISCLAIMER);
    }
}

