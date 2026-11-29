package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance")
public class FinanceDashboardController {

    private final FinanceAnalyticsService analyticsService;
    private final FinanceAuditLogRepository auditLogRepository;
    private final AuthorizationService authorizationService;

    public FinanceDashboardController(
        FinanceAnalyticsService analyticsService,
        FinanceAuditLogRepository auditLogRepository,
        AuthorizationService authorizationService
    ) {
        this.analyticsService = analyticsService;
        this.auditLogRepository = auditLogRepository;
        this.authorizationService = authorizationService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<FinanceDashboardDTO> getDashboard(@RequestParam(required = false) UUID deptId) {
        return ResponseEntity.ok(analyticsService.getFinanceDashboard(deptId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentFinanceSummaryDTO> getMyFinanceSummary() {
        User user = authorizationService.getCurrentUserEntity();
        if (user == null || user.getStudentId() == null) {
            throw new ResourceNotFoundException("Logged-in user is not associated with a student account");
        }
        return ResponseEntity.ok(analyticsService.getStudentFinanceSummary(user.getStudentId()));
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<StudentFinanceSummaryDTO> getStudentFinanceSummary(@PathVariable UUID studentId) {
        return ResponseEntity.ok(analyticsService.getStudentFinanceSummary(studentId));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<List<OverdueStudentDTO>> getOverdue(
        @RequestParam(required = false) UUID deptId,
        @RequestParam(required = false) BigDecimal minAmount
    ) {
        return ResponseEntity.ok(analyticsService.getOverdueStudents(deptId, minAmount));
    }

    @GetMapping("/audit-log")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<Page<FinanceAuditLogDTO>> getAuditLogs(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map(FinanceAuditLogDTO::fromEntity));
    }
}
