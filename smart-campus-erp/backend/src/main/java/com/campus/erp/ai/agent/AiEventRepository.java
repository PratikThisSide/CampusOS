package com.campus.erp.ai.agent;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface AiEventRepository extends JpaRepository<AiEvent, UUID> {

    Optional<AiEvent> findByIdempotencyKey(String idempotencyKey);

    @Query("""
        SELECT e FROM AiEvent e
        WHERE (:eventType IS NULL OR e.eventType = :eventType)
          AND (:status IS NULL OR e.status = :status)
          AND (:severity IS NULL OR e.severity = :severity)
          AND (:targetEntityId IS NULL OR e.targetEntityId = :targetEntityId)
          AND (:targetEntityIds IS NULL OR e.targetEntityId IN :targetEntityIds)
        ORDER BY e.createdAt DESC
    """)
    Page<AiEvent> findFiltered(
        @Param("eventType") AiEventType eventType,
        @Param("status") AiEventStatus status,
        @Param("severity") AiEventSeverity severity,
        @Param("targetEntityId") UUID targetEntityId,
        @Param("targetEntityIds") Set<UUID> targetEntityIds,
        Pageable pageable
    );

    long countByStatus(AiEventStatus status);
}
