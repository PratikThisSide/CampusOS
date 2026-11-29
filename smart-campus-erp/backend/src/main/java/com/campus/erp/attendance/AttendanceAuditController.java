package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/audit")
@PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
public class AttendanceAuditController {

    private final AttendanceAuditService auditService;

    public AttendanceAuditController(AttendanceAuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<Page<AttendanceAuditLog>> getAuditLogs(
            @RequestParam(required = false) AuditOperation operation,
            @RequestParam(required = false) AuditResourceType resourceType,
            @RequestParam(required = false) UUID resourceId,
            @RequestParam(required = false) Instant fromDate,
            @RequestParam(required = false) Instant toDate,
            Pageable pageable) {
        return ResponseEntity.ok(auditService.getAuditLogs(operation, resourceType, resourceId, fromDate, toDate, pageable));
    }
}
