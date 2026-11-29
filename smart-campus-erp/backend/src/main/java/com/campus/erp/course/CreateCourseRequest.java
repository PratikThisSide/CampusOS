package com.campus.erp.course;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateCourseRequest(
    @NotBlank @Size(max = 15) String code,
    @NotBlank @Size(max = 150) String name,
    @Size(max = 500) String description,
    @NotNull @Min(1) @Max(6) Integer credits,
    @NotNull UUID departmentId,
    Integer semesterOffered
) {}
