package com.campus.erp.exam;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exams")
public class ExamController {

    private final ExamService examService;
    private final ExamAnalyticsService analyticsService;

    public ExamController(ExamService examService, ExamAnalyticsService analyticsService) {
        this.examService = examService;
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public ResponseEntity<Page<ExamDTO>> listExams(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID academicTermId,
            @RequestParam(required = false) ExamStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<ExamDTO> page = examService.listExams(search, academicTermId, status, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/filter")
    public ResponseEntity<List<ExamDTO>> listExamsFiltered(
            @RequestParam(required = false) UUID termId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) ExamStatus status,
            @RequestParam(required = false) ExamType examType
    ) {
        List<ExamDTO> list = examService.listExamsFiltered(termId, courseId, status, examType);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExamDTO> getExam(@PathVariable UUID id) {
        ExamDTO dto = examService.getExamById(id);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamDTO> createExam(@Valid @RequestBody CreateExamRequest request) {
        ExamDTO created = examService.createExam(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamDTO> updateExamStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateExamStatusRequest request
    ) {
        ExamDTO updated = examService.updateExamStatus(id, request);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/registrations")
    public ResponseEntity<List<ExamRegistrationDTO>> getExamRegistrations(@PathVariable UUID id) {
        List<ExamRegistrationDTO> list = examService.getExamRegistrations(id);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{id}/registrations")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<List<ExamRegistrationDTO>> registerStudents(
            @PathVariable UUID id,
            @RequestBody BatchRegisterRequest request
    ) {
        List<ExamRegistrationDTO> list = examService.registerStudents(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(list);
    }

    @GetMapping("/{id}/analytics")
    public ResponseEntity<ExamAnalyticsDTO> getExamAnalytics(@PathVariable UUID id) {
        ExamAnalyticsDTO analytics = analyticsService.getExamAnalytics(id);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/analytics/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        return ResponseEntity.ok(analyticsService.getOverallExamOverview());
    }
}
