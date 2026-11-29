package com.campus.erp.attendance;

import java.util.UUID;

public record AttendanceImportRecordDTO(
    UUID id,
    int rowNumber,
    String enrollmentNo,
    String studentName,
    String courseCode,
    String sectionName,
    String sessionDate,
    String status,
    String normalizedStatus,
    String validationStatus,
    String validationErrors,
    UUID matchedStudentId,
    UUID matchedSessionId
) {}
