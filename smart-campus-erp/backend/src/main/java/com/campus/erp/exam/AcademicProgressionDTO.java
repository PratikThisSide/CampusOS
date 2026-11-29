package com.campus.erp.exam;

import java.time.Instant;
import java.util.UUID;

public record AcademicProgressionDTO(
        UUID id,
        UUID studentId,
        String studentName,
        String enrollmentNo,
        UUID academicTermId,
        String academicTermName,
        Integer currentSemester,
        Integer totalEarnedCredits,
        Integer requiredCredits,
        Double cumulativeCgpa,
        Integer activeBacklogsCount,
        AcademicProgression.ProgressionStatus progressionStatus,
        String remarks,
        Instant calculatedAt
) {
    public static AcademicProgressionDTO fromEntity(AcademicProgression p) {
        return new AcademicProgressionDTO(
                p.getId(),
                p.getStudent() != null ? p.getStudent().getId() : null,
                p.getStudent() != null ? p.getStudent().getFirstName() + " " + p.getStudent().getLastName() : null,
                p.getStudent() != null ? p.getStudent().getEnrollmentNo() : null,
                p.getAcademicTerm() != null ? p.getAcademicTerm().getId() : null,
                p.getAcademicTerm() != null ? p.getAcademicTerm().getTermName() : null,
                p.getCurrentSemester(),
                p.getTotalEarnedCredits(),
                p.getRequiredCredits(),
                p.getCumulativeCgpa(),
                p.getActiveBacklogsCount(),
                p.getProgressionStatus(),
                p.getRemarks(),
                p.getCalculatedAt()
        );
    }
}
