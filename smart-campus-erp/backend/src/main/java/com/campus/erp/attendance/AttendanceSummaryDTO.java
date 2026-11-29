package com.campus.erp.attendance;

import java.util.UUID;

public record AttendanceSummaryDTO(
    UUID studentId,
    String enrollmentNo,
    String studentName,
    String departmentName,
    int totalSessions,
    int presentCount,
    int absentCount,
    int excusedCount,
    double attendancePercentage,
    boolean belowThreshold
) {}
