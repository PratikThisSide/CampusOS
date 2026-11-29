package com.campus.erp.student;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record CreateStudentRequest(
    @NotBlank @Size(max = 20) String enrollmentNo,
    @NotBlank @Size(max = 50) String firstName,
    @NotBlank @Size(max = 50) String lastName,
    @NotBlank @Email String email,
    @Size(max = 15) String phone,
    LocalDate dateOfBirth,
    String gender,
    @NotNull UUID departmentId,
    @NotNull @Min(1) @Max(8) Integer semester,
    @NotBlank @Size(max = 10) String section
) {}
