package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceService {
    AttendanceSessionDTO createSession(CreateSessionRequest request);
    AttendanceSessionDTO getSession(UUID id);
    Page<AttendanceSessionDTO> listSessions(UUID courseId, UUID sectionId, UUID facultyId, UUID termId, LocalDate dateFrom, LocalDate dateTo, String status, Pageable pageable);
    AttendanceSessionDTO updateSessionStatus(UUID id, String status);
    void deleteSession(UUID id);

    Page<AttendanceRecordDTO> getSessionRecords(UUID sessionId, Pageable pageable);
    List<AttendanceRosterItemDTO> getSessionRoster(UUID sessionId);
    void submitBatchAttendance(UUID sessionId, BatchAttendanceRequest request);
    void updateRecord(UUID recordId, AttendanceStatus status, String notes);
    void deleteRecord(UUID recordId);

    Page<AttendanceRecordDTO> getStudentAttendance(UUID studentId, Pageable pageable);
    AttendanceSummaryDTO getStudentSummary(UUID studentId, UUID termId);
    List<AttendanceSummaryDTO> getSectionSummary(UUID sectionId, UUID termId);
    List<AttendanceSummaryDTO> getCourseSummary(UUID courseId, UUID termId);

    double getMinimumAttendanceThreshold();
    void updateAttendanceThreshold(String value, UUID userId);
}
