package com.campus.erp.academic.intervention.dto;

import com.campus.erp.academic.intervention.AcademicInterventionDTO;
import com.campus.erp.academic.intervention.InterventionEventDTO;
import com.campus.erp.academic.risk.AcademicRiskAssessmentDTO;

import java.util.List;

public record AcademicCaseDetailDTO(
        AcademicInterventionDTO intervention,
        AcademicRiskAssessmentDTO sourceAssessment,
        AcademicRiskAssessmentDTO reassessment,
        List<FactorEffectivenessDTO> factorEffectiveness,
        List<InterventionEventDTO> timeline,
        AiCaseSummaryDTO aiSummary,
        boolean isStudentScoped
) {}
