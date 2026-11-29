package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface AttendanceAuditLogRepository extends JpaRepository<AttendanceAuditLog, UUID> {

    @Query("SELECT a FROM AttendanceAuditLog a " +
           "WHERE (cast(:operation as string) IS NULL OR a.operation = :operation) " +
           "AND (cast(:resourceType as string) IS NULL OR a.resourceType = :resourceType) " +
           "AND (cast(:resourceId as string) IS NULL OR a.resourceId = :resourceId) " +
           "AND (cast(:fromDate as timestamp) IS NULL OR a.createdAt >= :fromDate) " +
           "AND (cast(:toDate as timestamp) IS NULL OR a.createdAt <= :toDate) " +
           "ORDER BY a.createdAt DESC")
    Page<AttendanceAuditLog> findFiltered(
        @Param("operation") AuditOperation operation,
        @Param("resourceType") AuditResourceType resourceType,
        @Param("resourceId") UUID resourceId,
        @Param("fromDate") Instant fromDate,
        @Param("toDate") Instant toDate,
        Pageable pageable);
}
