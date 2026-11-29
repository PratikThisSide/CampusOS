package com.campus.erp.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDepartmentRequest(
    @NotBlank(message = "Department code is required") @Size(max = 10) String code,
    @NotBlank(message = "Department name is required") @Size(max = 100) String name,
    @Size(max = 500) String description
) {}
