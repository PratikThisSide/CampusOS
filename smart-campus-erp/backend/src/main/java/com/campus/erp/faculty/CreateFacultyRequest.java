package com.campus.erp.faculty;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateFacultyRequest(
    @NotBlank @Size(max = 20) String employeeId,
    @NotBlank @Size(max = 50) String firstName,
    @NotBlank @Size(max = 50) String lastName,
    @NotBlank @Email String email,
    @Size(max = 15) String phone,
    @NotNull UUID departmentId,
    @Size(max = 50) String designation,
    @Min(0) Integer teachingHours,
    @Min(0) Integer workload
) {}
