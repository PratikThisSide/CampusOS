package com.campus.erp.attendance;

import java.util.List;

public record AttendanceDashboardDTO(
    double averageAttendance,
    long totalSessions,
    long totalRecords,
    long presentCount,
    long absentCount,
    long excusedCount,
    long atRiskCount,
    double threshold,
    List<DepartmentAttendanceDTO> departmentBreakdown,
    List<AttendanceSessionDTO> recentSessions
) {
    public record DepartmentAttendanceDTO(
        String departmentCode,
        String departmentName,
        double averageAttendance,
        long totalRecords,
        long presentCount
    ) {}
}
