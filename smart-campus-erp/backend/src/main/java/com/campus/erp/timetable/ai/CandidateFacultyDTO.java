package com.campus.erp.timetable.ai;

import java.util.UUID;

public record CandidateFacultyDTO(
    UUID facultyId,
    String employeeId,
    String fullName,
    String email,
    UUID departmentId,
    String departmentName,
    double subjectCompatibility,
    int currentWeeklySlots,
    int maxWeeklySlots,
    double workloadRatio,
    double compositeScore,
    boolean clashFree,
    String matchRationale
) {}
