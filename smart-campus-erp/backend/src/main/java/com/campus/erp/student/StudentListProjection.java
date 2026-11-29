package com.campus.erp.student;

import java.time.Instant;
import java.util.UUID;

public record StudentListProjection(
    UUID id,
    String enrollmentNo,
    String firstName,
    String lastName,
    String email,
    String departmentCode,
    String departmentName,
    Integer semester,
    String section,
    Double cumulativeGpa,
    Double attendancePercentage,
    String status
) {
    public String getFullName() { return firstName + " " + lastName; }
}
