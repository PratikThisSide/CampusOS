package com.campus.erp.timetable.ai;

import com.campus.erp.ai.agent.*;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.notification.NotificationService;
import com.campus.erp.notification.NotificationType;
import com.campus.erp.timetable.TimetableEntry;
import com.campus.erp.timetable.TimetableEntryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TimetableAiRollbackService {

    private static final Logger log = LoggerFactory.getLogger(TimetableAiRollbackService.class);

    private final AiActionRepository actionRepository;
    private final TimetableEntryRepository entryRepository;
    private final FacultyRepository facultyRepository;
    private final AiEventService eventService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public TimetableAiRollbackService(
            AiActionRepository actionRepository,
            TimetableEntryRepository entryRepository,
            FacultyRepository facultyRepository,
            AiEventService eventService,
            NotificationService notificationService,
            ObjectMapper objectMapper
    ) {
        this.actionRepository = actionRepository;
        this.entryRepository = entryRepository;
        this.facultyRepository = facultyRepository;
        this.eventService = eventService;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AiActionDTO rollbackSubstitution(UUID actionId, String reason) {
        AiAction action = actionRepository.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("AI Action not found: " + actionId));

        if (action.getActionStatus() != AiActionStatus.EXECUTED) {
            throw new IllegalStateException("Only EXECUTED actions can be reverted. Current status: " + action.getActionStatus());
        }

        UUID entryId = action.getTargetEntityId();
        TimetableEntry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new IllegalArgumentException("Target timetable entry not found: " + entryId));

        // Parse previous faculty ID from action payload
        UUID originalFacultyId = null;
        try {
            JsonNode payload = objectMapper.readTree(action.getActionPayload());
            if (payload.has("previousFacultyId") && !payload.get("previousFacultyId").isNull()) {
                String idStr = payload.get("previousFacultyId").asText();
                if (!idStr.isBlank()) {
                    originalFacultyId = UUID.fromString(idStr);
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse rollback payload from action {}", actionId, e);
            throw new IllegalStateException("Cannot rollback action: Malformed state payload.");
        }

        if (originalFacultyId == null) {
            throw new IllegalStateException("Cannot rollback action: Original faculty state not captured.");
        }

        final UUID targetFacultyId = originalFacultyId;
        Faculty originalFaculty = facultyRepository.findById(targetFacultyId)
                .orElseThrow(() -> new IllegalArgumentException("Original faculty not found: " + targetFacultyId));

        Faculty substitutedFaculty = entry.getFaculty();

        // Transactionally restore original faculty
        entry.setFaculty(originalFaculty);
        entryRepository.save(entry);

        // Update action status to BLOCKED/REVERTED (never delete historical audit record)
        action.setActionStatus(AiActionStatus.BLOCKED);
        action.setErrorMessage("REVERTED_BY_ADMIN: " + (reason != null ? reason : "Manual administrative rollback"));
        actionRepository.save(action);

        // Record audit event for the rollback
        String reasonStr = (reason != null) ? reason : "Administrative rollback";
        eventService.publishEvent(
                AiEventType.SYSTEM_ANOMALY,
                "TIMETABLE_ROLLBACK_SERVICE",
                AiEventSeverity.MEDIUM,
                "TIMETABLE_ENTRY",
                entryId,
                "ROLLBACK_" + actionId + "_" + System.currentTimeMillis(),
                "{\"actionId\":\"" + actionId + "\",\"revertedToFacultyId\":\"" + originalFacultyId + "\",\"reason\":\"" + reasonStr + "\"}"
        );

        // Emit notifications to affected faculties
        String slotLabel = entry.getTimeSlot() != null ? entry.getTimeSlot().getSlotLabel() : "";
        String courseCode = entry.getCourse() != null ? entry.getCourse().getCode() : "";

        notificationService.sendNotification(
                null,
                originalFaculty.getEmail(),
                "FACULTY",
                "Timetable Assignment Restored: " + courseCode,
                "Your timetable assignment for " + courseCode + " (" + slotLabel + ") has been restored following administrative review.",
                NotificationType.TIMETABLE_ROLLBACK,
                "TIMETABLE_ENTRY",
                entryId
        );

        if (substitutedFaculty != null) {
            notificationService.sendNotification(
                    null,
                    substitutedFaculty.getEmail(),
                    "FACULTY",
                    "Substitution Relieved: " + courseCode,
                    "Your temporary substitution for " + courseCode + " (" + slotLabel + ") has been cancelled/reverted.",
                    NotificationType.TIMETABLE_ROLLBACK,
                    "TIMETABLE_ENTRY",
                    entryId
            );
        }

        log.info("Successfully reverted AI substitution action {} for timetable entry {}", actionId, entryId);
        return AiActionDTO.fromEntity(action);
    }
}
