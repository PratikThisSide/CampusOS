package com.campus.erp.placement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlacementAuditLogRepository extends JpaRepository<PlacementAuditLog, UUID> {
    List<PlacementAuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, UUID entityId);
    Page<PlacementAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
