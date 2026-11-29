package com.campus.erp.student;

import java.time.Instant;
import java.util.UUID;

public record StudentDTO(
    UUID id,
    String enrollmentNo,
    String firstName,
    String lastName,
    String fullName,
    String email,
    String phone,
    UUID departmentId,
    String departmentName,
    String departmentCode,
    Integer semester,
    String section,
    Double currentSemesterGpa,
    Double cumulativeGpa,
    Double attendancePercentage,
    String status,
    Instant createdAt,
    Instant updatedAt
) {
    public static StudentDTO from(Student s) {
        return new StudentDTO(
            s.getId(), s.getEnrollmentNo(), s.getFirstName(), s.getLastName(), s.getFullName(),
            s.getEmail(), s.getPhone(),
            s.getDepartment().getId(), s.getDepartment().getName(), s.getDepartment().getCode(),
            s.getSemester(), s.getSection(),
            s.getCurrentSemesterGpa(), s.getCumulativeGpa(), s.getAttendancePercentage(),
            s.getStatus().name(), s.getCreatedAt(), s.getUpdatedAt()
        );
    }
}
