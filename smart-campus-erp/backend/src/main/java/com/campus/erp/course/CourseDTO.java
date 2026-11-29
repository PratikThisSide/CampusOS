package com.campus.erp.course;

import java.time.Instant;
import java.util.UUID;

public record CourseDTO(
    UUID id, String code, String name, String description, Integer credits,
    UUID departmentId, String departmentName, Integer semesterOffered,
    Instant createdAt, Instant updatedAt
) {
    public static CourseDTO from(Course c) {
        return new CourseDTO(
            c.getId(), c.getCode(), c.getName(), c.getDescription(), c.getCredits(),
            c.getDepartment().getId(), c.getDepartment().getName(), c.getSemesterOffered(),
            c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}
