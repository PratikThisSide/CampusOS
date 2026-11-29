package com.campus.erp.faculty;

import java.time.Instant;
import java.util.UUID;

public record FacultyDTO(
    UUID id,
    String employeeId,
    String firstName,
    String lastName,
    String fullName,
    String email,
    String phone,
    UUID departmentId,
    String departmentName,
    String designation,
    Integer teachingHours,
    Integer coursesCount,
    Integer workload,
    String status,
    Instant createdAt,
    Instant updatedAt
) {
    public static FacultyDTO from(Faculty f) {
        return new FacultyDTO(
            f.getId(), f.getEmployeeId(), f.getFirstName(), f.getLastName(), f.getFullName(),
            f.getEmail(), f.getPhone(),
            f.getDepartment().getId(), f.getDepartment().getName(),
            f.getDesignation(), f.getTeachingHours(), f.getCoursesCount(), f.getWorkload(),
            f.getStatus().name(), f.getCreatedAt(), f.getUpdatedAt()
        );
    }
}
