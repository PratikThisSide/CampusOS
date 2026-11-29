package com.campus.erp.notification;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.SecurityUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final AuthorizationService authService;

    public NotificationService(NotificationRepository notificationRepository, AuthorizationService authService) {
        this.notificationRepository = notificationRepository;
        this.authService = authService;
    }

    @Transactional
    public Notification sendNotification(
            UUID recipientUserId,
            String recipientEmail,
            String recipientRole,
            String title,
            String message,
            NotificationType type,
            String targetEntityType,
            UUID targetEntityId
    ) {
        Notification notification = new Notification(
            recipientUserId,
            recipientEmail,
            recipientRole,
            title,
            message,
            type,
            targetEntityType,
            targetEntityId
        );
        Notification saved = notificationRepository.save(notification);
        log.info("Notification emitted [type={}, id={}, recipient={}]", type, saved.getId(), recipientEmail != null ? recipientEmail : recipientUserId);
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<NotificationDTO> getMyNotifications(NotificationStatus status, Pageable pageable) {
        UUID currentUserId = getCurrentUserId();
        String currentEmail = getCurrentUserEmail();

        if (currentUserId != null) {
            if (status != null) {
                return notificationRepository.findByRecipientUserIdAndStatusOrderByCreatedAtDesc(currentUserId, status, pageable)
                        .map(NotificationDTO::fromEntity);
            }
            return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(currentUserId, pageable)
                    .map(NotificationDTO::fromEntity);
        } else if (currentEmail != null) {
            return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(currentEmail, pageable)
                    .map(NotificationDTO::fromEntity);
        }
        return Page.empty();
    }

    @Transactional(readOnly = true)
    public NotificationDTO getNotification(UUID notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        UUID currentUserId = getCurrentUserId();
        if (currentUserId != null && n.getRecipientUserId() != null && !n.getRecipientUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied: You do not own this notification");
        }

        return NotificationDTO.fromEntity(n);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        UUID currentUserId = getCurrentUserId();
        if (currentUserId != null) {
            return notificationRepository.countByRecipientUserIdAndStatus(currentUserId, NotificationStatus.UNREAD);
        }
        return 0;
    }

    @Transactional
    public void markAsRead(UUID notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        UUID currentUserId = getCurrentUserId();
        if (currentUserId != null && n.getRecipientUserId() != null && !n.getRecipientUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied: You cannot mark another user's notification as read");
        }

        n.markRead();
        notificationRepository.save(n);
    }

    @Transactional
    public void markAsDismissed(UUID notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        UUID currentUserId = getCurrentUserId();
        if (currentUserId != null && n.getRecipientUserId() != null && !n.getRecipientUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied: You cannot dismiss another user's notification");
        }

        n.markDismissed();
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead() {
        UUID currentUserId = getCurrentUserId();
        if (currentUserId != null) {
            notificationRepository.markAllAsReadForUser(currentUserId, java.time.Instant.now());
        }
    }

    private UUID getCurrentUserId() {
        try {
            return authService.getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }

    private String getCurrentUserEmail() {
        try {
            return authService.getCurrentUser().getUser().getEmail();
        } catch (Exception e) {
            return null;
        }
    }
}
