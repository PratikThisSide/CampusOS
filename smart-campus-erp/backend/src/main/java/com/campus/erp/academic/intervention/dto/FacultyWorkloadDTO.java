package com.campus.erp.academic.intervention.dto;

import java.util.UUID;

public record FacultyWorkloadDTO(
        UUID facultyId,
        String facultyName,
        String departmentName,
        long assignedCount,
        long activeCount,
        long overdueCount,
        long criticalCount,
        long resolvedCount,
        double averageResolutionDays
) {}
