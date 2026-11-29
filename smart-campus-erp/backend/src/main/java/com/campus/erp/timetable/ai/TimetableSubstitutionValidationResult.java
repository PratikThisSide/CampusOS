package com.campus.erp.timetable.ai;

import java.util.List;

public record TimetableSubstitutionValidationResult(
    boolean valid,
    List<String> checksPassed,
    List<String> violations
) {}
