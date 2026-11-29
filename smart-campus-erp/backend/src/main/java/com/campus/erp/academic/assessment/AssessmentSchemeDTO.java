package com.campus.erp.academic.assessment;

import java.util.List;
import java.util.UUID;

public record AssessmentSchemeDTO(
        UUID id,
        String name,
        UUID courseId,
        String courseCode,
        String courseName,
        UUID academicTermId,
        String academicTermName,
        UUID programId,
        String programName,
        Double totalWeight,
        AssessmentScheme.SchemeStatus status,
        List<AssessmentComponentDTO> components
) {
    public static AssessmentSchemeDTO fromEntity(AssessmentScheme s) {
        return new AssessmentSchemeDTO(
                s.getId(),
                s.getName(),
                s.getCourse() != null ? s.getCourse().getId() : null,
                s.getCourse() != null ? s.getCourse().getCode() : null,
                s.getCourse() != null ? s.getCourse().getName() : null,
                s.getAcademicTerm() != null ? s.getAcademicTerm().getId() : null,
                s.getAcademicTerm() != null ? s.getAcademicTerm().getTermName() : null,
                s.getProgramId(),
                null,
                s.getTotalWeight(),
                s.getStatus(),
                s.getComponents() != null ? s.getComponents().stream().map(AssessmentComponentDTO::fromEntity).toList() : List.of()
        );
    }
}
