package com.campus.erp.ai.agent;

import com.campus.erp.ai.AiService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
@PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
public class AiAgentController {

    private final AiEventService eventService;
    private final AiOrchestrator orchestrator;
    private final AiPolicyEngine policyEngine;
    private final AiService aiService;
    private final AiEventRepository eventRepository;

    public AiAgentController(
            AiEventService eventService,
            AiOrchestrator orchestrator,
            AiPolicyEngine policyEngine,
            AiService aiService,
            AiEventRepository eventRepository
    ) {
        this.eventService = eventService;
        this.orchestrator = orchestrator;
        this.policyEngine = policyEngine;
        this.aiService = aiService;
        this.eventRepository = eventRepository;
    }

    @GetMapping("/events")
    public ResponseEntity<Page<AiEventDTO>> listEvents(
            @RequestParam(required = false) AiEventType eventType,
            @RequestParam(required = false) AiEventStatus status,
            @RequestParam(required = false) AiEventSeverity severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(eventService.getEvents(eventType, status, severity, pageable));
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<AiEventDTO> getEvent(@PathVariable UUID id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @GetMapping("/actions")
    public ResponseEntity<Page<AiActionDTO>> listActions(
            @RequestParam(required = false) AiActionStatus status,
            @RequestParam(required = false) AiActionType actionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(eventService.getActions(status, actionType, pageable));
    }

    @GetMapping("/actions/{id}")
    public ResponseEntity<AiActionDTO> getAction(@PathVariable UUID id) {
        return ResponseEntity.ok(eventService.getActionById(id));
    }

    @GetMapping("/system-status")
    public ResponseEntity<AiSystemStatusDTO> getSystemStatus() {
        long pending = eventRepository.countByStatus(AiEventStatus.PENDING) + eventRepository.countByStatus(AiEventStatus.PROCESSING);
        long failed = eventRepository.countByStatus(AiEventStatus.FAILED);
        long processed = eventRepository.countByStatus(AiEventStatus.PROCESSED);

        AiSystemStatusDTO dto = new AiSystemStatusDTO(
                aiService.getProperties().isEnabled(),
                aiService.getActiveProviderName(),
                aiService.isAvailable(),
                aiService.getStatusMessage(),
                processed,
                pending,
                failed,
                policyEngine.getPolicySummary(),
                orchestrator.getRegisteredHandlerNames()
        );

        return ResponseEntity.ok(dto);
    }

    @PostMapping("/events")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY', 'TPO', 'REGISTRAR')")
    public ResponseEntity<AiEventDTO> publishEvent(@RequestBody PublishAiEventRequest request) {
        AiEvent event = eventService.publishEvent(
                request.eventType(),
                request.sourceModule() != null ? request.sourceModule() : "MANUAL_TRIGGER",
                request.severity() != null ? request.severity() : AiEventSeverity.INFO,
                request.targetEntityType(),
                request.targetEntityId(),
                request.idempotencyKey(),
                request.metadata()
        );

        return ResponseEntity.ok(eventService.getEventById(event.getId()));
    }
}
