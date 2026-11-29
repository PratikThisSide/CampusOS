package com.campus.erp.exam;

import java.time.Instant;

public record PublicTranscriptVerificationDTO(
        String verificationCode,
        String sha256Hash,
        String studentName,
        String enrollmentNo,
        String programName,
        String departmentName,
        Integer admissionYear,
        Integer totalCreditsEarned,
        Double cgpa,
        String overallStanding,
        Integer versionNumber,
        Boolean isOfficial,
        Boolean isInvalidated,
        String invalidationReason,
        Instant issueDate,
        String verificationStatus // 'VERIFIED_VALID', 'REVOKED_INVALIDATED', 'NOT_FOUND'
) {}
