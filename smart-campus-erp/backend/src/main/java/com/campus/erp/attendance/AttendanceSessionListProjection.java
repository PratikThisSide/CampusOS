package com.campus.erp.attendance;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AttendanceSessionListProjection(
    UUID id,
    UUID courseId,
    String courseCode,
    String courseName,
    UUID sectionId,
    String sectionName,
    UUID facultyId,
    String facultyName,
    UUID termId,
    String termName,
    LocalDate sessionDate,
    LocalTime startTime,
    LocalTime endTime,
    String topic,
    String status,
    Instant createdAt
) {}
