package com.campus.erp.department;

import java.time.Instant;
import java.util.UUID;

public record DepartmentDTO(
    UUID id,
    String code,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt
) {
    public static DepartmentDTO from(Department d) {
        return new DepartmentDTO(d.getId(), d.getCode(), d.getName(), d.getDescription(), d.getCreatedAt(), d.getUpdatedAt());
    }
}
