package com.campus.erp.faculty;

import java.time.Instant;
import java.util.UUID;

public record FacultyListProjection(
    UUID id,
    String employeeId,
    String firstName,
    String lastName,
    String email,
    String phone,
    String departmentName,
    String designation,
    Integer teachingHours,
    Integer coursesCount,
    Integer workload,
    String status
) {
    public String getFullName() { return firstName + " " + lastName; }
}
