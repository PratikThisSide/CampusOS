package com.campus.erp.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FinanceAuditLogRepository extends JpaRepository<FinanceAuditLog, UUID> {
    List<FinanceAuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, UUID entityId);
    Page<FinanceAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
