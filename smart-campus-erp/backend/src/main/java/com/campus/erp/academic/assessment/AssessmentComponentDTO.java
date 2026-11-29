package com.campus.erp.academic.assessment;

import java.util.UUID;

public record AssessmentComponentDTO(
        UUID id,
        UUID schemeId,
        String name,
        AssessmentComponent.ComponentType componentType,
        Double weightage,
        Double maxMarks,
        Double passingMarks,
        Integer displayOrder,
        Boolean isMandatory
) {
    public static AssessmentComponentDTO fromEntity(AssessmentComponent c) {
        return new AssessmentComponentDTO(
                c.getId(),
                c.getScheme() != null ? c.getScheme().getId() : null,
                c.getName(),
                c.getComponentType(),
                c.getWeightage(),
                c.getMaxMarks(),
                c.getPassingMarks(),
                c.getDisplayOrder(),
                c.getIsMandatory()
        );
    }
}
