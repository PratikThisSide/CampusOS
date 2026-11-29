package com.campus.erp.ai.agent;

import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.UserRole;
import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class AiEventService {

    private final AiEventRepository eventRepository;
    private final AiDecisionRepository decisionRepository;
    private final AiActionRepository actionRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AcademicScopeService scopeService;
    private final AuthorizationService authService;

    public AiEventService(
            AiEventRepository eventRepository,
            AiDecisionRepository decisionRepository,
            AiActionRepository actionRepository,
            ApplicationEventPublisher eventPublisher,
            AcademicScopeService scopeService,
            AuthorizationService authService
    ) {
        this.eventRepository = eventRepository;
        this.decisionRepository = decisionRepository;
        this.actionRepository = actionRepository;
        this.eventPublisher = eventPublisher;
        this.scopeService = scopeService;
        this.authService = authService;
    }

    public AiEvent publishEvent(
            AiEventType eventType,
            String sourceModule,
            AiEventSeverity severity,
            String targetEntityType,
            UUID targetEntityId,
            String idempotencyKey,
            String metadata
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            idempotencyKey = sourceModule + ":" + eventType + ":" + (targetEntityId != null ? targetEntityId : UUID.randomUUID());
        }

        // Idempotency check: prevent duplicate event ingestion
        Optional<AiEvent> existing = eventRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        AiEvent event = new AiEvent(eventType, sourceModule, severity, idempotencyKey);
        event.setTargetEntityType(targetEntityType);
        event.setTargetEntityId(targetEntityId);
        event.setMetadata(metadata);
        event.setStatus(AiEventStatus.PENDING);

        AiExecutionContext context = buildCurrentContext();
        if (context.actorId() != null) {
            event.setActorId(context.actorId());
            event.setActorUsername(context.actorUsername());
            event.setActorRole(context.actorRole() != null ? context.actorRole().name() : null);
        }

        AiEvent saved = eventRepository.save(event);

        // Dispatch asynchronous AI processing event
        eventPublisher.publishEvent(new AiEventSpringWrapper(saved.getId(), context));

        return saved;
    }

    private AiExecutionContext buildCurrentContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof SecurityUser user) {
            return new AiExecutionContext(
                    user.getId(),
                    user.getUsername(),
                    user.getRole(),
                    user.getUser().getStudentId(),
                    user.getUser().getFacultyId(),
                    null,
                    "127.0.0.1",
                    LocalDateTime.now()
            );
        }
        return AiExecutionContext.system();
    }

    @Transactional(readOnly = true)
    public Page<AiEventDTO> getEvents(
            AiEventType eventType,
            AiEventStatus status,
            AiEventSeverity severity,
            Pageable pageable
    ) {
        Set<UUID> accessibleStudentIds = scopeService.getAccessibleStudentIds();
        UUID singleStudentId = null;

        if (scopeService.isStudentScoped()) {
            if (accessibleStudentIds == null || accessibleStudentIds.isEmpty()) {
                return Page.empty(pageable);
            }
            singleStudentId = accessibleStudentIds.iterator().next();
            accessibleStudentIds = null;
        }

        Page<AiEvent> page = eventRepository.findFiltered(
                eventType, status, severity, singleStudentId, accessibleStudentIds, pageable
        );

        return page.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public AiEventDTO getEventById(UUID id) {
        AiEvent event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI Event not found: " + id));

        // Enforce RBAC security check
        if (scopeService.isStudentScoped() && event.getTargetEntityId() != null) {
            scopeService.checkStudentAccess(event.getTargetEntityId());
        }

        return toDTO(event);
    }

    @Transactional(readOnly = true)
    public Page<AiActionDTO> getActions(
            AiActionStatus actionStatus,
            AiActionType actionType,
            Pageable pageable
    ) {
        Set<UUID> accessibleStudentIds = scopeService.getAccessibleStudentIds();
        UUID singleStudentId = null;

        if (scopeService.isStudentScoped()) {
            if (accessibleStudentIds == null || accessibleStudentIds.isEmpty()) {
                return Page.empty(pageable);
            }
            singleStudentId = accessibleStudentIds.iterator().next();
            accessibleStudentIds = null;
        }

        Page<AiAction> page = actionRepository.findFiltered(
                actionStatus, actionType, singleStudentId, accessibleStudentIds, pageable
        );

        return page.map(this::toActionDTO);
    }

    @Transactional(readOnly = true)
    public AiActionDTO getActionById(UUID id) {
        AiAction action = actionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI Action not found: " + id));

        if (scopeService.isStudentScoped() && action.getTargetEntityId() != null) {
            scopeService.checkStudentAccess(action.getTargetEntityId());
        }

        return toActionDTO(action);
    }

    private AiEventDTO toDTO(AiEvent e) {
        List<AiDecisionDTO> decisions = decisionRepository.findByEventIdOrderByCreatedAtDesc(e.getId())
                .stream().map(this::toDecisionDTO).toList();
        List<AiActionDTO> actions = actionRepository.findByEventIdOrderByCreatedAtDesc(e.getId())
                .stream().map(this::toActionDTO).toList();

        return new AiEventDTO(
                e.getId(),
                e.getEventType(),
                e.getSourceModule(),
                e.getSeverity(),
                e.getStatus(),
                e.getActorId(),
                e.getActorUsername(),
                e.getActorRole(),
                e.getTargetEntityType(),
                e.getTargetEntityId(),
                e.getIdempotencyKey(),
                e.getMetadata(),
                e.getErrorMessage(),
                e.getCreatedAt(),
                e.getProcessedAt(),
                decisions,
                actions
        );
    }

    private AiDecisionDTO toDecisionDTO(AiDecision d) {
        return new AiDecisionDTO(
                d.getId(),
                d.getEventId(),
                d.getDecisionType(),
                d.getSummary(),
                d.getReasoning(),
                d.getConfidence(),
                d.getAutonomyLevel(),
                d.getHandlerName(),
                d.getAiProviderUsed(),
                d.getAiModelUsed(),
                d.getCreatedAt()
        );
    }

    private AiActionDTO toActionDTO(AiAction a) {
        return new AiActionDTO(
                a.getId(),
                a.getEventId(),
                a.getDecisionId(),
                a.getActionType(),
                a.getActionStatus(),
                a.getTargetEntityType(),
                a.getTargetEntityId(),
                a.getActionPayload(),
                a.getExecutionResult(),
                a.getErrorMessage(),
                a.getActorId(),
                a.getCreatedAt(),
                a.getExecutedAt()
        );
    }
}
