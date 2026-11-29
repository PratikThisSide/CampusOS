package com.campus.erp.faculty;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record UpdateFacultyRequest(
    @Size(max = 50) String firstName,
    @Size(max = 50) String lastName,
    @Email String email,
    @Size(max = 15) String phone,
    UUID departmentId,
    @Size(max = 50) String designation,
    @Min(0) Integer teachingHours,
    @Min(0) Integer workload,
    String status
) {}
