package com.campus.erp.attendance;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AttendanceSessionDTO(
    UUID id,
    UUID courseId,
    String courseCode,
    String courseName,
    UUID sectionId,
    String sectionName,
    UUID facultyId,
    String facultyName,
    UUID academicTermId,
    String termName,
    LocalDate sessionDate,
    LocalTime startTime,
    LocalTime endTime,
    String topic,
    String status,
    int totalStudents,
    int presentCount,
    int absentCount,
    int excusedCount,
    Instant createdAt
) {
    public static AttendanceSessionDTO from(AttendanceSession s) {
        return new AttendanceSessionDTO(
            s.getId(),
            s.getCourse().getId(),
            s.getCourse().getCode(),
            s.getCourse().getName(),
            s.getSection().getId(),
            s.getSection().getSectionName(),
            s.getFaculty().getId(),
            s.getFaculty().getFullName(),
            s.getAcademicTerm().getId(),
            s.getAcademicTerm().getTermName(),
            s.getSessionDate(),
            s.getStartTime(),
            s.getEndTime(),
            s.getTopic(),
            s.getStatus().name(),
            0, 0, 0, 0,
            s.getCreatedAt()
        );
    }
}
