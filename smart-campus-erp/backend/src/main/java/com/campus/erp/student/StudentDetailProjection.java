package com.campus.erp.student;

import java.time.Instant;
import java.util.UUID;

public record StudentDetailProjection(
    UUID id,
    String enrollmentNo,
    String firstName,
    String lastName,
    String email,
    String phone,
    String departmentCode,
    String departmentName,
    UUID departmentId,
    Integer semester,
    String section,
    Double currentSemesterGpa,
    Double cumulativeGpa,
    Double attendancePercentage,
    String status,
    Instant createdAt,
    Instant updatedAt
) {
    public String getFullName() { return firstName + " " + lastName; }
}
