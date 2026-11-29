package com.campus.erp.timetable.ai;

import java.util.List;
import java.util.UUID;

public record TimetableAiSuggestionDTO(
    UUID targetEntryId,
    String courseCode,
    String sectionName,
    String roomNumber,
    String timeSlotLabel,
    String issueType,
    UUID recommendedFacultyId,
    String recommendedFacultyName,
    String reason,
    Double confidence,
    boolean validationPassed,
    List<String> validationChecks,
    List<String> validationViolations,
    boolean autoResolved,
    UUID actionId,
    List<CandidateFacultyDTO> allCandidates
) {}
