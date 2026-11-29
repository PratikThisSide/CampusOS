package com.campus.erp.academic.intervention.notification;

import com.campus.erp.academic.intervention.event.AcademicInterventionTransitionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class InterventionNotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(InterventionNotificationEventListener.class);

    private final InterventionNotificationDispatcher dispatcher;
    private final TransactionTemplate transactionTemplate;

    public InterventionNotificationEventListener(
            InterventionNotificationDispatcher dispatcher,
            PlatformTransactionManager transactionManager
    ) {
        this.dispatcher = dispatcher;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onInterventionTransition(AcademicInterventionTransitionEvent event) {
        if (event == null || event.getIntervention() == null) {
            return;
        }

        try {
            log.debug("Processing AcademicInterventionTransitionEvent for intervention [{}] toStatus [{}]",
                    event.getIntervention().getId(), event.getToStatus());

            transactionTemplate.execute(status -> {
                dispatcher.dispatchTransitionNotifications(
                        event.getIntervention(),
                        event.getEvent(),
                        event.getSourceAction(),
                        event.getFromStatus(),
                        event.getToStatus()
                );
                return null;
            });
        } catch (Exception e) {
            log.error("Unhandled error in InterventionNotificationEventListener: {}", e.getMessage(), e);
        }
    }
}
