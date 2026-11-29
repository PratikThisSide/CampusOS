package com.campus.erp.notification;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notif_recipient", columnList = "recipient_user_id, is_read, created_at"),
    @Index(name = "idx_notifications_recipient_status_created", columnList = "recipient_user_id, status, created_at"),
    @Index(name = "idx_notifications_intervention_type", columnList = "intervention_id, notification_type")
})
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "recipient_user_id")
    private UUID recipientUserId;

    @Column(name = "recipient_email", length = 100)
    private String recipientEmail;

    @Column(name = "recipient_role", length = 30)
    private String recipientRole;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 50)
    private NotificationType notificationType = NotificationType.SYSTEM_ALERT;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private NotificationPriority priority = NotificationPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.UNREAD;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    @Column(name = "intervention_id")
    private UUID interventionId;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "idempotency_key", length = 150)
    private String idempotencyKey;

    @Column(name = "deep_link", length = 255)
    private String deepLink;

    @Column(name = "source_event_type", length = 50)
    private String sourceEventType;

    @Column(name = "target_entity_type", length = 50)
    private String targetEntityType;

    @Column(name = "target_entity_id")
    private UUID targetEntityId;

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Notification() {}

    // Legacy constructor for timetable & existing alerts
    public Notification(UUID recipientUserId, String recipientEmail, String recipientRole, String title, String message, NotificationType notificationType, String targetEntityType, UUID targetEntityId) {
        this.recipientUserId = recipientUserId;
        this.recipientEmail = recipientEmail;
        this.recipientRole = recipientRole;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType != null ? notificationType : NotificationType.SYSTEM_ALERT;
        this.targetEntityType = targetEntityType;
        this.targetEntityId = targetEntityId;
        this.priority = NotificationPriority.MEDIUM;
        this.status = NotificationStatus.UNREAD;
        this.isRead = false;
        this.createdAt = Instant.now();
    }

    // Enriched Phase 10.5.3 constructor
    public Notification(
            UUID recipientUserId,
            String recipientEmail,
            String recipientRole,
            String title,
            String message,
            NotificationType notificationType,
            NotificationPriority priority,
            UUID interventionId,
            UUID eventId,
            String idempotencyKey,
            String deepLink,
            String sourceEventType
    ) {
        this.recipientUserId = recipientUserId;
        this.recipientEmail = recipientEmail;
        this.recipientRole = recipientRole;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType != null ? notificationType : NotificationType.SYSTEM_ALERT;
        this.priority = priority != null ? priority : NotificationPriority.MEDIUM;
        this.interventionId = interventionId;
        this.eventId = eventId;
        this.idempotencyKey = idempotencyKey;
        this.deepLink = deepLink;
        this.sourceEventType = sourceEventType;
        this.targetEntityType = "INTERVENTION";
        this.targetEntityId = interventionId;
        this.status = NotificationStatus.UNREAD;
        this.isRead = false;
        this.createdAt = Instant.now();
    }

    public void markRead() {
        this.isRead = true;
        this.status = NotificationStatus.READ;
        this.readAt = Instant.now();
    }

    public void markDismissed() {
        this.status = NotificationStatus.DISMISSED;
        this.dismissedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getRecipientUserId() { return recipientUserId; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getRecipientRole() { return recipientRole; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public NotificationType getNotificationType() { return notificationType; }
    public NotificationPriority getPriority() { return priority; }
    public NotificationStatus getStatus() { return status; }
    public Instant getReadAt() { return readAt; }
    public Instant getDismissedAt() { return dismissedAt; }
    public UUID getInterventionId() { return interventionId; }
    public UUID getEventId() { return eventId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getDeepLink() { return deepLink; }
    public String getSourceEventType() { return sourceEventType; }
    public String getTargetEntityType() { return targetEntityType; }
    public UUID getTargetEntityId() { return targetEntityId; }
    public boolean isRead() { return isRead; }
    public Instant getCreatedAt() { return createdAt; }

    public void setRead(boolean read) {
        this.isRead = read;
        if (read) {
            this.status = NotificationStatus.READ;
            if (this.readAt == null) this.readAt = Instant.now();
        } else {
            this.status = NotificationStatus.UNREAD;
            this.readAt = null;
        }
    }

    public void setPriority(NotificationPriority priority) { this.priority = priority; }
    public void setStatus(NotificationStatus status) { this.status = status; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
    public void setDismissedAt(Instant dismissedAt) { this.dismissedAt = dismissedAt; }
    public void setInterventionId(UUID interventionId) { this.interventionId = interventionId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public void setDeepLink(String deepLink) { this.deepLink = deepLink; }
    public void setSourceEventType(String sourceEventType) { this.sourceEventType = sourceEventType; }
}
