package com.campus.erp.attendance;

import java.util.UUID;

public record AttendanceRosterItemDTO(
    UUID studentId,
    String enrollmentNo,
    String studentName,
    AttendanceStatus status,
    String notes,
    UUID recordId
) {}