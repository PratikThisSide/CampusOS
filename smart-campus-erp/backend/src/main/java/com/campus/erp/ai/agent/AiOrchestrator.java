package com.campus.erp.ai.agent;

import com.campus.erp.ai.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AiOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AiOrchestrator.class);

    private final AiEventRepository eventRepository;
    private final AiDecisionRepository decisionRepository;
    private final AiActionRepository actionRepository;
    private final List<AiAutomationHandler> handlers;
    private final AiPolicyEngine policyEngine;
    private final AiService aiService;

    public AiOrchestrator(
            AiEventRepository eventRepository,
            AiDecisionRepository decisionRepository,
            AiActionRepository actionRepository,
            List<AiAutomationHandler> handlers,
            AiPolicyEngine policyEngine,
            AiService aiService
    ) {
        this.eventRepository = eventRepository;
        this.decisionRepository = decisionRepository;
        this.actionRepository = actionRepository;
        this.handlers = handlers;
        this.policyEngine = policyEngine;
        this.aiService = aiService;
    }

    @Async("aiTaskExecutor")
    @org.springframework.transaction.event.TransactionalEventListener(phase = org.springframework.transaction.event.TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void onAiEventReceived(AiEventSpringWrapper wrapper) {
        processEvent(wrapper.eventId(), wrapper.executionContext());
    }

    public AiDecision processEvent(UUID eventId, AiExecutionContext context) {
        Optional<AiEvent> optEvent = eventRepository.findById(eventId);
        if (optEvent.isEmpty()) {
            log.warn("AI Orchestrator received non-existent event ID: {}", eventId);
            return null;
        }

        AiEvent event = optEvent.get();
        if (event.getStatus() == AiEventStatus.PROCESSED || event.getStatus() == AiEventStatus.DUPLICATE) {
            log.info("AI Event {} already handled with status: {}", eventId, event.getStatus());
            return null;
        }

        event.setStatus(AiEventStatus.PROCESSING);
        eventRepository.save(event);

        try {
            // 1. Resolve handler
            AiAutomationHandler handler = handlers.stream()
                    .filter(h -> h.canHandle(event))
                    .findFirst()
                    .orElse(null);

            AiDecision decision;
            if (handler == null) {
                // Unknown event classification
                decision = new AiDecision(
                        event.getId(),
                        AiDecisionType.NO_ACTION_REQUIRED,
                        "No automated handler registered for event type: " + event.getEventType(),
                        "The event has been safely recorded in the audit journal without automated intervention.",
                        null,
                        AiAutonomyLevel.OBSERVE,
                        "GenericAuditHandler"
                );
            } else {
                decision = handler.evaluate(event, context);
            }

            // Record AI provider information (gracefully transparent when offline)
            if (aiService.isAvailable()) {
                decision.setAiProviderUsed(aiService.getActiveProviderName());
                decision.setAiModelUsed(aiService.getProperties().getModel());
            } else {
                decision.setAiProviderUsed("rule_engine");
                decision.setAiModelUsed("deterministic");
            }

            AiDecision savedDecision = decisionRepository.save(decision);

            // 2. Generate proposed actions if handler produced any
            if (handler != null) {
                List<AiAction> proposedActions = handler.createProposedActions(event, savedDecision, context);
                for (AiAction action : proposedActions) {
                    action.setEventId(event.getId());
                    action.setDecisionId(savedDecision.getId());
                    if (context != null && context.actorId() != null) {
                        action.setActorId(context.actorId());
                    }

                    // In Phase 10.1, actions remain PROPOSED / NOT_EXECUTED (no domain mutations)
                    action.setActionStatus(AiActionStatus.PROPOSED);
                    actionRepository.save(action);
                }
            }

            event.setStatus(AiEventStatus.PROCESSED);
            event.setProcessedAt(LocalDateTime.now());
            eventRepository.save(event);

            log.info("AI Orchestrator successfully processed event {} with decision {}", event.getId(), savedDecision.getDecisionType());
            return savedDecision;

        } catch (Exception e) {
            log.error("AI Orchestrator error while processing event {}: {}", event.getId(), e.getMessage(), e);
            event.setStatus(AiEventStatus.FAILED);
            event.setErrorMessage(e.getMessage());
            event.setProcessedAt(LocalDateTime.now());
            eventRepository.save(event);
            return null;
        }
    }

    public List<String> getRegisteredHandlerNames() {
        return handlers.stream().map(h -> h.getClass().getSimpleName()).toList();
    }
}

