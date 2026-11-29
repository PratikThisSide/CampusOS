package com.campus.erp.timetable.ai;

import java.util.List;
import java.util.UUID;

public record AiSubstitutionRankingResponse(
    UUID selectedFacultyId,
    String reason,
    Double confidence,
    List<UUID> alternatives,
    String aiProvider,
    String aiModel
) {}
