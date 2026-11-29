package com.campus.erp.academic.intervention.notification;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.InterventionEvent;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.notification.Notification;
import com.campus.erp.notification.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InterventionNotificationDispatcher {

    private static final Logger log = LoggerFactory.getLogger(InterventionNotificationDispatcher.class);

    private final NotificationRepository notificationRepository;
    private final InterventionRecipientResolver recipientResolver;

    public InterventionNotificationDispatcher(
            NotificationRepository notificationRepository,
            InterventionRecipientResolver recipientResolver
    ) {
        this.notificationRepository = notificationRepository;
        this.recipientResolver = recipientResolver;
    }

    @Transactional
    public List<Notification> dispatchTransitionNotifications(
            AcademicIntervention intervention,
            InterventionEvent event,
            String action,
            InterventionStatus fromStatus,
            InterventionStatus toStatus
    ) {
        List<Notification> dispatched = new ArrayList<>();
        try {
            List<InterventionRecipientResolver.NotificationCandidate> candidates =
                    recipientResolver.resolveRecipientsForTransition(
                            intervention,
                            action,
                            fromStatus,
                            toStatus,
                            event != null ? event.getNotes() : null
                    );

            UUID eventId = event != null ? event.getId() : null;

            for (InterventionRecipientResolver.NotificationCandidate c : candidates) {
                Notification saved = dispatchSingleNotification(
                        intervention.getId(),
                        eventId,
                        c,
                        action != null ? action : toStatus.name()
                );
                if (saved != null) {
                    dispatched.add(saved);
                }
            }
        } catch (Exception e) {
            log.error("Failed to dispatch intervention notifications for intervention [{}]: {}",
                    intervention != null ? intervention.getId() : "null", e.getMessage(), e);
        }
        return dispatched;
    }

    @Transactional
    public List<Notification> dispatchCriticalRiskAlert(AcademicIntervention intervention) {
        List<Notification> dispatched = new ArrayList<>();
        try {
            List<InterventionRecipientResolver.NotificationCandidate> candidates =
                    recipientResolver.resolveCriticalRiskAlert(intervention);

            for (InterventionRecipientResolver.NotificationCandidate c : candidates) {
                Notification saved = dispatchSingleNotification(
                        intervention.getId(),
                        null,
                        c,
                        "CRITICAL_RISK_ALERT"
                );
                if (saved != null) {
                    dispatched.add(saved);
                }
            }
        } catch (Exception e) {
            log.error("Failed to dispatch critical risk alerts for intervention [{}]: {}",
                    intervention.getId(), e.getMessage(), e);
        }
        return dispatched;
    }

    @Transactional
    public List<Notification> dispatchOverdueNotifications(AcademicIntervention intervention, boolean escalateToHod, String timeBucket) {
        List<Notification> dispatched = new ArrayList<>();
        try {
            List<InterventionRecipientResolver.NotificationCandidate> candidates =
                    recipientResolver.resolveOverdueNotification(intervention, escalateToHod);

            for (InterventionRecipientResolver.NotificationCandidate c : candidates) {
                String eventKey = "OVERDUE_" + (timeBucket != null ? timeBucket : "DEFAULT");
                String idempotencyKey = buildIdempotencyKey(intervention.getId(), eventKey, c.recipientUserId(), c.type().name());

                Notification saved = persistNotificationSafe(
                        c.recipientUserId(),
                        c.recipientEmail(),
                        c.recipientRole(),
                        c.title(),
                        c.message(),
                        c.type(),
                        c.priority(),
                        intervention.getId(),
                        null,
                        idempotencyKey,
                        c.deepLink(),
                        "OVERDUE_SCHEDULER"
                );
                if (saved != null) {
                    dispatched.add(saved);
                }
            }
        } catch (Exception e) {
            log.error("Failed to dispatch overdue notifications for intervention [{}]: {}",
                    intervention.getId(), e.getMessage(), e);
        }
        return dispatched;
    }

    @Transactional
    public List<Notification> dispatchAcknowledgementReminders(AcademicIntervention intervention, String timeBucket) {
        List<Notification> dispatched = new ArrayList<>();
        try {
            List<InterventionRecipientResolver.NotificationCandidate> candidates =
                    recipientResolver.resolveAcknowledgementReminder(intervention);

            for (InterventionRecipientResolver.NotificationCandidate c : candidates) {
                String eventKey = "REMINDER_" + (timeBucket != null ? timeBucket : "DEFAULT");
                String idempotencyKey = buildIdempotencyKey(intervention.getId(), eventKey, c.recipientUserId(), c.type().name());

                Notification saved = persistNotificationSafe(
                        c.recipientUserId(),
                        c.recipientEmail(),
                        c.recipientRole(),
                        c.title(),
                        c.message(),
                        c.type(),
                        c.priority(),
                        intervention.getId(),
                        null,
                        idempotencyKey,
                        c.deepLink(),
                        "ACK_REMINDER_SCHEDULER"
                );
                if (saved != null) {
                    dispatched.add(saved);
                }
            }
        } catch (Exception e) {
            log.error("Failed to dispatch acknowledgement reminders for intervention [{}]: {}",
                    intervention.getId(), e.getMessage(), e);
        }
        return dispatched;
    }

    private Notification dispatchSingleNotification(
            UUID interventionId,
            UUID eventId,
            InterventionRecipientResolver.NotificationCandidate candidate,
            String sourceEventType
    ) {
        String eventKey = eventId != null ? eventId.toString() : sourceEventType;
        String idempotencyKey = buildIdempotencyKey(interventionId, eventKey, candidate.recipientUserId(), candidate.type().name());

        return persistNotificationSafe(
                candidate.recipientUserId(),
                candidate.recipientEmail(),
                candidate.recipientRole(),
                candidate.title(),
                candidate.message(),
                candidate.type(),
                candidate.priority(),
                interventionId,
                eventId,
                idempotencyKey,
                candidate.deepLink(),
                sourceEventType
        );
    }

    private Notification persistNotificationSafe(
            UUID recipientUserId,
            String recipientEmail,
            String recipientRole,
            String title,
            String message,
            com.campus.erp.notification.NotificationType type,
            com.campus.erp.notification.NotificationPriority priority,
            UUID interventionId,
            UUID eventId,
            String idempotencyKey,
            String deepLink,
            String sourceEventType
    ) {
        if (idempotencyKey != null && notificationRepository.existsByIdempotencyKey(idempotencyKey)) {
            log.info("Notification with idempotency key [{}] already exists. Skipping duplicate delivery.", idempotencyKey);
            return null;
        }

        Notification notification = new Notification(
                recipientUserId,
                recipientEmail,
                recipientRole,
                title,
                message,
                type,
                priority,
                interventionId,
                eventId,
                idempotencyKey,
                deepLink,
                sourceEventType
        );

        try {
            Notification saved = notificationRepository.saveAndFlush(notification);
            log.info("Intervention notification emitted [id={}, type={}, priority={}, recipient={}]",
                    saved.getId(), type, priority, recipientUserId);
            return saved;
        } catch (DataIntegrityViolationException dive) {
            log.warn("Database unique constraint caught duplicate notification [idempotencyKey={}]: {}",
                    idempotencyKey, dive.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error saving notification [idempotencyKey={}]: {}",
                    idempotencyKey, e.getMessage(), e);
            return null;
        }
    }

    public static String buildIdempotencyKey(UUID interventionId, String eventKey, UUID recipientUserId, String notificationType) {
        return (interventionId != null ? interventionId.toString() : "null") + ":"
                + (eventKey != null ? eventKey : "null") + ":"
                + (recipientUserId != null ? recipientUserId.toString() : "null") + ":"
                + (notificationType != null ? notificationType : "null");
    }
}
