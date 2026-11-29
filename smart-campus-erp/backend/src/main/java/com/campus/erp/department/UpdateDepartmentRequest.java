package com.campus.erp.department;

import jakarta.validation.constraints.Size;

public record UpdateDepartmentRequest(
    @Size(max = 100) String name,
    @Size(max = 500) String description
) {}
