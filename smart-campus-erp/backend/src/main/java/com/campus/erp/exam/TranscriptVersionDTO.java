package com.campus.erp.exam;

import java.time.Instant;
import java.util.UUID;

public record TranscriptVersionDTO(
        UUID id,
        UUID studentId,
        String studentName,
        String enrollmentNo,
        Integer versionNumber,
        String verificationCode,
        String sha256Hash,
        Integer totalCreditsAttempted,
        Integer totalCreditsEarned,
        Double cgpa,
        String overallStanding,
        Boolean isOfficial,
        Boolean isInvalidated,
        String invalidationReason,
        Instant generatedAt,
        String createdByUsername
) {
    public static TranscriptVersionDTO fromEntity(TranscriptVersion tv) {
        return new TranscriptVersionDTO(
                tv.getId(),
                tv.getStudent() != null ? tv.getStudent().getId() : null,
                tv.getStudent() != null ? tv.getStudent().getFirstName() + " " + tv.getStudent().getLastName() : null,
                tv.getStudent() != null ? tv.getStudent().getEnrollmentNo() : null,
                tv.getVersionNumber(),
                tv.getVerificationCode(),
                tv.getSha256Hash(),
                tv.getTotalCreditsAttempted(),
                tv.getTotalCreditsEarned(),
                tv.getCgpa(),
                tv.getOverallStanding(),
                tv.getIsOfficial(),
                tv.getIsInvalidated(),
                tv.getInvalidationReason(),
                tv.getGeneratedAt(),
                tv.getCreatedBy() != null ? tv.getCreatedBy().getUsername() : null
        );
    }
}
