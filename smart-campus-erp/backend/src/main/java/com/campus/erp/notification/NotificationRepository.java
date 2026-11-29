package com.campus.erp.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    Page<Notification> findByRecipientUserIdOrderByCreatedAtDesc(UUID recipientUserId, Pageable pageable);

    Page<Notification> findByRecipientUserIdAndStatusOrderByCreatedAtDesc(UUID recipientUserId, NotificationStatus status, Pageable pageable);

    Page<Notification> findByRecipientUserIdAndStatusNotOrderByCreatedAtDesc(UUID recipientUserId, NotificationStatus status, Pageable pageable);

    Page<Notification> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail, Pageable pageable);

    long countByRecipientUserIdAndIsReadFalse(UUID recipientUserId);

    long countByRecipientUserIdAndStatus(UUID recipientUserId, NotificationStatus status);

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<Notification> findByIdempotencyKey(String idempotencyKey);

    List<Notification> findByInterventionIdOrderByCreatedAtDesc(UUID interventionId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.status = com.campus.erp.notification.NotificationStatus.READ, n.readAt = :now WHERE n.recipientUserId = :userId AND (n.status = com.campus.erp.notification.NotificationStatus.UNREAD OR n.isRead = false)")
    int markAllAsReadForUser(@Param("userId") UUID userId, @Param("now") java.time.Instant now);
}
