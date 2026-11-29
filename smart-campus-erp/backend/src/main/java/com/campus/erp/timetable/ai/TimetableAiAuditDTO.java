package com.campus.erp.timetable.ai;

import com.campus.erp.timetable.TimetableConflictDTO;
import java.util.List;
import java.util.UUID;

public record TimetableAiAuditDTO(
    int totalEntriesChecked,
    int totalClashesDetected,
    int totalVacanciesDetected,
    List<TimetableConflictDTO> detectedClashes,
    List<TimetableAiSuggestionDTO> aiResolutions
) {}
