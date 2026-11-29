package com.campus.erp.exam;

import java.time.Instant;
import java.util.UUID;

public record AcademicAnomalyDTO(
        UUID id,
        UUID examId,
        String examTitle,
        UUID courseId,
        String courseCode,
        String courseName,
        UUID academicTermId,
        String anomalyType,
        AcademicAnomaly.AnomalySeverity severity,
        String description,
        String signals,
        String aiRecommendation,
        Double aiConfidence,
        String aiReason,
        AcademicAnomaly.AnomalyStatus status,
        String resolvedByUsername,
        String resolutionNotes,
        Instant createdAt
) {
    public static AcademicAnomalyDTO fromEntity(AcademicAnomaly a) {
        String examTitle = null;
        UUID examId = null;
        try {
            if (a.getExam() != null) {
                examId = a.getExam().getId();
                examTitle = a.getExam().getTitle();
            }
        } catch (Exception ignored) {}

        UUID courseId = null;
        String courseCode = null;
        String courseName = null;
        try {
            if (a.getCourse() != null) {
                courseId = a.getCourse().getId();
                courseCode = a.getCourse().getCode();
                courseName = a.getCourse().getName();
            }
        } catch (Exception ignored) {}

        UUID termId = null;
        try {
            if (a.getAcademicTerm() != null) {
                termId = a.getAcademicTerm().getId();
            }
        } catch (Exception ignored) {}

        String resolvedByName = null;
        try {
            if (a.getResolvedBy() != null) {
                resolvedByName = a.getResolvedBy().getUsername();
            }
        } catch (Exception ignored) {}

        return new AcademicAnomalyDTO(
                a.getId(),
                examId,
                examTitle,
                courseId,
                courseCode,
                courseName,
                termId,
                a.getAnomalyType(),
                a.getSeverity(),
                a.getDescription(),
                a.getSignals(),
                a.getAiRecommendation(),
                a.getAiConfidence(),
                a.getAiReason(),
                a.getStatus(),
                resolvedByName,
                a.getResolutionNotes(),
                a.getCreatedAt()
        );
    }
}
