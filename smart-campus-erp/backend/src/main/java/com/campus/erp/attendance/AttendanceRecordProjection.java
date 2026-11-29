package com.campus.erp.attendance;

import java.time.Instant;
import java.util.UUID;

public record AttendanceRecordProjection(
    UUID id,
    UUID sessionId,
    UUID studentId,
    String enrollmentNo,
    String studentName,
    String status,
    String notes,
    String markedBy,
    Instant createdAt
) {}
