package com.campus.erp.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BatchAttendanceRequest(
    @NotEmpty List<@Valid AttendanceMark> records
) {
    public record AttendanceMark(
        @NotNull java.util.UUID studentId,
        @NotNull AttendanceStatus status,
        String notes
    ) {}
}
