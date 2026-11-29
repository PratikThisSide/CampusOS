package com.campus.erp.student;

public record StudentSummaryDTO(
    long totalStudents,
    double averageAttendance,
    long atRiskCount
) {}
