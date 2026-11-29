package com.campus.erp.academic.intervention.dto;

import java.util.UUID;

public record FacultyCandidateDTO(
        UUID facultyId,
        String facultyName,
        String departmentName,
        boolean departmentMatch,
        boolean courseMatch,
        int activeInterventionsCount,
        double workloadRatio,
        double compositeScore,
        String rationale
) {}
