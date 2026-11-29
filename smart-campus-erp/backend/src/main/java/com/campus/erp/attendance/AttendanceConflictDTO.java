package com.campus.erp.attendance;

import java.time.Instant;
import java.util.UUID;

public record AttendanceConflictDTO(
    UUID id,
    UUID importRecordId,
    UUID existingRecordId,
    UUID sessionId,
    UUID studentId,
    String studentName,
    String enrollmentNo,
    String existingStatus,
    String importedStatus,
    String resolution,
    String resolvedBy,
    Instant resolvedAt,
    String reason,
    Instant createdAt
) {
    public static AttendanceConflictDTO from(AttendanceConflict c) {
        return new AttendanceConflictDTO(
            c.getId(),
            c.getImportRecord().getId(),
            c.getExistingRecord() != null ? c.getExistingRecord().getId() : null,
            c.getSession().getId(),
            c.getStudent().getId(),
            c.getStudent().getFullName(),
            c.getStudent().getEnrollmentNo(),
            c.getExistingStatus().name(),
            c.getImportedStatus().name(),
            c.getResolution() != null ? c.getResolution().name() : "PENDING",
            c.getResolvedBy() != null ? c.getResolvedBy().getUsername() : null,
            c.getResolvedAt(),
            c.getReason(),
            c.getCreatedAt()
        );
    }
}
