package com.campus.erp.ai.agent;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface AiActionRepository extends JpaRepository<AiAction, UUID> {

    List<AiAction> findByEventIdOrderByCreatedAtDesc(UUID eventId);

    @Query("""
        SELECT a FROM AiAction a
        WHERE (:actionStatus IS NULL OR a.actionStatus = :actionStatus)
          AND (:actionType IS NULL OR a.actionType = :actionType)
          AND (:targetEntityId IS NULL OR a.targetEntityId = :targetEntityId)
          AND (:targetEntityIds IS NULL OR a.targetEntityId IN :targetEntityIds)
        ORDER BY a.createdAt DESC
    """)
    Page<AiAction> findFiltered(
        @Param("actionStatus") AiActionStatus actionStatus,
        @Param("actionType") AiActionType actionType,
        @Param("targetEntityId") UUID targetEntityId,
        @Param("targetEntityIds") Set<UUID> targetEntityIds,
        Pageable pageable
    );
}
