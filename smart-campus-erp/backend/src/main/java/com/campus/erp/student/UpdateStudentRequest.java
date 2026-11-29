package com.campus.erp.student;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateStudentRequest(
    @Size(max = 50) String firstName,
    @Size(max = 50) String lastName,
    @Email String email,
    @Size(max = 15) String phone,
    LocalDate dateOfBirth,
    String gender,
    UUID departmentId,
    @Min(1) @Max(8) Integer semester,
    @Size(max = 10) String section,
    Double attendancePercentage,
    String status
) {}
