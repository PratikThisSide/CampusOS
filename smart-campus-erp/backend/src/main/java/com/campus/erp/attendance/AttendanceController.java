package com.campus.erp.attendance;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY', 'STUDENT')")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // ==================== SESSIONS ====================

    @PostMapping("/sessions")
    public ResponseEntity<AttendanceSessionDTO> createSession(@Valid @RequestBody CreateSessionRequest request) {
        return ResponseEntity.ok(attendanceService.createSession(request));
    }

    @GetMapping("/sessions")
    public ResponseEntity<Page<AttendanceSessionDTO>> listSessions(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID sectionId,
            @RequestParam(required = false) UUID facultyId,
            @RequestParam(required = false) UUID termId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(attendanceService.listSessions(courseId, sectionId, facultyId, termId, dateFrom, dateTo, status, pageable));
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<AttendanceSessionDTO> getSession(@PathVariable UUID id) {
        return ResponseEntity.ok(attendanceService.getSession(id));
    }

    @PatchMapping("/sessions/{id}/status")
    public ResponseEntity<AttendanceSessionDTO> updateSessionStatus(
            @PathVariable UUID id,
            @RequestBody java.util.Map<String, String> body) {
        return ResponseEntity.ok(attendanceService.updateSessionStatus(id, body.get("status")));
    }

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID id) {
        attendanceService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== RECORDS ====================

    @GetMapping("/sessions/{sessionId}/records")
    public ResponseEntity<Page<AttendanceRecordDTO>> getSessionRecords(
            @PathVariable UUID sessionId, Pageable pageable) {
        return ResponseEntity.ok(attendanceService.getSessionRecords(sessionId, pageable));
    }

    @GetMapping("/sessions/{sessionId}/roster")
    public ResponseEntity<List<AttendanceRosterItemDTO>> getSessionRoster(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(attendanceService.getSessionRoster(sessionId));
    }

    @PostMapping("/sessions/{sessionId}/records")
    public ResponseEntity<java.util.Map<String, Object>> submitBatchAttendance(
            @PathVariable UUID sessionId,
            @Valid @RequestBody BatchAttendanceRequest request) {
        attendanceService.submitBatchAttendance(sessionId, request);
        return ResponseEntity.ok(java.util.Map.of("success", true, "count", request.records() != null ? request.records().size() : 0));
    }

    @PatchMapping("/records/{recordId}")
    public ResponseEntity<java.util.Map<String, Object>> updateRecord(
            @PathVariable UUID recordId,
            @RequestBody java.util.Map<String, Object> body) {
        AttendanceStatus status = AttendanceStatus.valueOf((String) body.get("status"));
        String notes = (String) body.getOrDefault("notes", null);
        attendanceService.updateRecord(recordId, status, notes);
        return ResponseEntity.ok(java.util.Map.of("success", true));
    }

    @DeleteMapping("/records/{recordId}")
    public ResponseEntity<Void> deleteRecord(@PathVariable UUID recordId) {
        attendanceService.deleteRecord(recordId);
        return ResponseEntity.noContent().build();
    }

    // ==================== STUDENT ATTENDANCE ====================

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<AttendanceRecordDTO>> getStudentAttendance(
            @PathVariable UUID studentId, Pageable pageable) {
        return ResponseEntity.ok(attendanceService.getStudentAttendance(studentId, pageable));
    }

    @GetMapping("/student/{studentId}/summary")
    public ResponseEntity<AttendanceSummaryDTO> getStudentSummary(
            @PathVariable UUID studentId,
            @RequestParam UUID termId) {
        return ResponseEntity.ok(attendanceService.getStudentSummary(studentId, termId));
    }

    // ==================== SUMMARIES ====================

    @GetMapping("/section/{sectionId}/summary")
    public ResponseEntity<List<AttendanceSummaryDTO>> getSectionSummary(
            @PathVariable UUID sectionId,
            @RequestParam UUID termId) {
        return ResponseEntity.ok(attendanceService.getSectionSummary(sectionId, termId));
    }

    @GetMapping("/course/{courseId}/summary")
    public ResponseEntity<List<AttendanceSummaryDTO>> getCourseSummary(
            @PathVariable UUID courseId,
            @RequestParam UUID termId) {
        return ResponseEntity.ok(attendanceService.getCourseSummary(courseId, termId));
    }

    // ==================== POLICY ====================

    @GetMapping("/policy/threshold")
    public ResponseEntity<java.util.Map<String, Object>> getThreshold() {
        double threshold = attendanceService.getMinimumAttendanceThreshold();
        return ResponseEntity.ok(java.util.Map.of("minimumAttendancePercentage", threshold));
    }

    @PutMapping("/policy/threshold")
    public ResponseEntity<Void> updateThreshold(@RequestBody UpdatePolicyRequest request) {
        attendanceService.updateAttendanceThreshold(request.policyValue(), null);
        return ResponseEntity.ok().build();
    }
}
