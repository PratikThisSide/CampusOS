package com.campus.erp.attendance;

import com.campus.erp.student.Student;
import java.time.Instant;
import java.util.UUID;

public record AttendanceRecordDTO(
    UUID id,
    UUID sessionId,
    UUID studentId,
    String enrollmentNo,
    String studentName,
    String status,
    String notes,
    String markedBy,
    Instant createdAt
) {
    public static AttendanceRecordDTO from(AttendanceRecord r) {
        return new AttendanceRecordDTO(
            r.getId(),
            r.getSession().getId(),
            r.getStudent().getId(),
            r.getStudent().getEnrollmentNo(),
            r.getStudent().getFullName(),
            r.getStatus().name(),
            r.getNotes(),
            r.getMarkedBy() != null ? r.getMarkedBy().getUsername() : null,
            r.getCreatedAt()
        );
    }
}
