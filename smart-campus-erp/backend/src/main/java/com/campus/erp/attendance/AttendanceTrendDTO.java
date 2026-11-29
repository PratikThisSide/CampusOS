package com.campus.erp.attendance;

import java.util.List;

public record AttendanceTrendDTO(
    List<MonthlyPoint> points
) {
    public record MonthlyPoint(
        String month,      // YYYY-MM
        double averageAttendance,
        long totalRecords,
        long presentCount
    ) {}
}
