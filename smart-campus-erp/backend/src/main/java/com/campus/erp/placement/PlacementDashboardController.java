package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement")
public class PlacementDashboardController {

    private final PlacementAnalyticsService analyticsService;
    private final StudentRepository studentRepository;
    private final PlacementAuditLogRepository auditLogRepository;
    private final AcademicScopeService academicScopeService;

    public PlacementDashboardController(PlacementAnalyticsService analyticsService,
                                        StudentRepository studentRepository,
                                        PlacementAuditLogRepository auditLogRepository,
                                        AcademicScopeService academicScopeService) {
        this.analyticsService = analyticsService;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.academicScopeService = academicScopeService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<PlacementDashboardDTO> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardAnalytics());
    }

    @GetMapping("/me")
    public ResponseEntity<StudentPlacementSummaryDTO> getMyPlacementSummary(@AuthenticationPrincipal User actor) {
        if (actor == null || actor.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to authenticated user");
        }
        Student student = studentRepository.findById(actor.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No student profile found for user"));
        return ResponseEntity.ok(analyticsService.getStudentSummary(student.getId()));
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<StudentPlacementSummaryDTO> getStudentSummary(@PathVariable UUID studentId) {
        academicScopeService.checkStudentAccess(studentId);
        return ResponseEntity.ok(analyticsService.getStudentSummary(studentId));
    }

    @GetMapping("/audit-log")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<Page<PlacementAuditLogDTO>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PlacementAuditLog> logs = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        return ResponseEntity.ok(logs.map(PlacementAuditLogDTO::new));
    }
}
