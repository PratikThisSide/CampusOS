package com.campus.erp.attendance;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateSessionRequest(
    @NotNull UUID courseId,
    @NotNull UUID sectionId,
    @NotNull UUID facultyId,
    @NotNull UUID academicTermId,
    @NotNull LocalDate sessionDate,
    LocalTime startTime,
    LocalTime endTime,
    String topic
) {}
