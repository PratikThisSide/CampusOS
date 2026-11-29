package com.campus.erp.notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationDTO(
    UUID id,
    UUID recipientUserId,
    String recipientEmail,
    String recipientRole,
    String title,
    String message,
    NotificationType notificationType,
    NotificationPriority priority,
    NotificationStatus status,
    Instant readAt,
    Instant dismissedAt,
    UUID interventionId,
    UUID eventId,
    String deepLink,
    String sourceEventType,
    String targetEntityType,
    UUID targetEntityId,
    boolean isRead,
    Instant createdAt
) {
    public static NotificationDTO fromEntity(Notification n) {
        return new NotificationDTO(
            n.getId(),
            n.getRecipientUserId(),
            n.getRecipientEmail(),
            n.getRecipientRole(),
            n.getTitle(),
            n.getMessage(),
            n.getNotificationType(),
            n.getPriority(),
            n.getStatus(),
            n.getReadAt(),
            n.getDismissedAt(),
            n.getInterventionId(),
            n.getEventId(),
            n.getDeepLink(),
            n.getSourceEventType(),
            n.getTargetEntityType(),
            n.getTargetEntityId(),
            n.isRead(),
            n.getCreatedAt()
        );
    }
}
