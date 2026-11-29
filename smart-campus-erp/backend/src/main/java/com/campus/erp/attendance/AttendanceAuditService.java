package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AttendanceAuditService {

    private final AttendanceAuditLogRepository auditRepo;

    public AttendanceAuditService(AttendanceAuditLogRepository auditRepo) {
        this.auditRepo = auditRepo;
    }

    public Page<AttendanceAuditLog> getAuditLogs(AuditOperation operation, AuditResourceType resourceType,
                                                   UUID resourceId, Instant fromDate, Instant toDate,
                                                   Pageable pageable) {
        return auditRepo.findFiltered(operation, resourceType, resourceId, fromDate, toDate, pageable);
    }
}
