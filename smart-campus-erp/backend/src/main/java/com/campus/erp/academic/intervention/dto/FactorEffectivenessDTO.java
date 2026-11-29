package com.campus.erp.academic.intervention.dto;

import com.campus.erp.academic.risk.RiskFactorType;
import com.campus.erp.academic.risk.RiskFactorSeverity;

public record FactorEffectivenessDTO(
        RiskFactorType factorType,
        String factorName,
        Double beforePoints,
        Double afterPoints,
        Double pointDelta,
        RiskFactorSeverity beforeSeverity,
        RiskFactorSeverity afterSeverity,
        String status,
        String explanation
) {}
