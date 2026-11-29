package com.campus.erp.ai.agent;

import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.notification.NotificationService;
import com.campus.erp.notification.NotificationType;
import com.campus.erp.timetable.*;
import com.campus.erp.timetable.ai.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
public class TimetableConflictAutomationHandler implements AiAutomationHandler {

    private static final Logger log = LoggerFactory.getLogger(TimetableConflictAutomationHandler.class);

    private final AiPolicyEngine policyEngine;
    private final TimetableAiConfigService configService;
    private final FacultySubstitutionService substitutionService;
    private final TimetableAiRankingService rankingService;
    private final TimetableSubstitutionValidator validator;
    private final TimetableEntryRepository entryRepository;
    private final FacultyRepository facultyRepository;
    private final NotificationService notificationService;

    public TimetableConflictAutomationHandler(
            AiPolicyEngine policyEngine,
            TimetableAiConfigService configService,
            FacultySubstitutionService substitutionService,
            TimetableAiRankingService rankingService,
            TimetableSubstitutionValidator validator,
            TimetableEntryRepository entryRepository,
            FacultyRepository facultyRepository,
            NotificationService notificationService
    ) {
        this.policyEngine = policyEngine;
        this.configService = configService;
        this.substitutionService = substitutionService;
        this.rankingService = rankingService;
        this.validator = validator;
        this.entryRepository = entryRepository;
        this.facultyRepository = facultyRepository;
        this.notificationService = notificationService;
    }

    @Override
    public AiEventType getSupportedEventType() {
        return AiEventType.TIMETABLE_CONFLICT;
    }

    @Override
    public boolean canHandle(AiEvent event) {
        return event.getEventType() == AiEventType.TIMETABLE_CONFLICT
                || event.getEventType() == AiEventType.CLASS_VACANCY
                || event.getEventType() == AiEventType.FACULTY_UNAVAILABLE;
    }

    @Override
    @Transactional(readOnly = true)
    public AiDecision evaluate(AiEvent event, AiExecutionContext context) {
        AiAutonomyLevel level = policyEngine.getAutonomyLevel(event.getEventType());
        List<TimetableEntry> affectedEntries = findAffectedEntries(event);

        if (affectedEntries.isEmpty()) {
            if (event.getEventType() == AiEventType.TIMETABLE_CONFLICT) {
                return new AiDecision(
                        event.getId(),
                        AiDecisionType.RECOMMEND_ACTION,
                        "Timetable conflict detected for " + event.getTargetEntityType() + " " + event.getTargetEntityId(),
                        "Manual review or timetable re-alignment recommended.",
                        0.9,
                        level,
                        getClass().getSimpleName(),
                        "rule_engine",
                        "deterministic"
                );
            }
            return new AiDecision(
                    event.getId(),
                    AiDecisionType.NO_ACTION_REQUIRED,
                    "No active timetable entries affected for event " + event.getId(),
                    "Target entity has no scheduled class commitments in current academic term.",
                    1.0,
                    level,
                    getClass().getSimpleName(),
                    "rule_engine",
                    "deterministic"
            );
        }

        TimetableEntry primaryEntry = affectedEntries.get(0);
        UUID absentFacultyId = "FACULTY".equals(event.getTargetEntityType()) ? event.getTargetEntityId() :
                (primaryEntry.getFaculty() != null ? primaryEntry.getFaculty().getId() : null);

        List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(primaryEntry, absentFacultyId);
        AiSubstitutionRankingResponse ranking = rankingService.rankCandidates(primaryEntry, candidates, event.getMetadata());

        TimetableSubstitutionValidationResult validation = ranking.selectedFacultyId() != null ?
                validator.validateSubstitution(primaryEntry, ranking.selectedFacultyId()) :
                new TimetableSubstitutionValidationResult(false, Collections.emptyList(), List.of("No candidate available"));

        boolean canAutoExecute = configService.isAutomationPermitted(level, ranking.confidence() != null ? ranking.confidence() : 0.0)
                && validation.valid();

        AiDecisionType decisionType = canAutoExecute ? AiDecisionType.PROPOSE_AUTOMATION : AiDecisionType.RECOMMEND_ACTION;

        String summary = String.format("Class Vacancy / Conflict for %s (%s). %s",
                primaryEntry.getCourse().getCode(),
                primaryEntry.getTimeSlot().getSlotLabel(),
                ranking.reason());

        String reasoning = String.format("Found %d eligible clash-free candidates. Candidate %s selected with confidence %.2f. Validation checks passed: %d. Violations: %d. Mode: %s.",
                candidates.size(),
                ranking.selectedFacultyId() != null ? ranking.selectedFacultyId() : "none",
                ranking.confidence() != null ? ranking.confidence() : 0.0,
                validation.checksPassed().size(),
                validation.violations().size(),
                canAutoExecute ? "AUTONOMOUS_EXECUTION" : "RECOMMENDATION_ONLY");

        return new AiDecision(
                event.getId(),
                decisionType,
                summary,
                reasoning,
                ranking.confidence(),
                level,
                getClass().getSimpleName(),
                ranking.aiProvider(),
                ranking.aiModel()
        );
    }

    @Override
    @Transactional
    public List<AiAction> createProposedActions(AiEvent event, AiDecision decision, AiExecutionContext context) {
        List<TimetableEntry> affectedEntries = findAffectedEntries(event);
        List<AiAction> actions = new ArrayList<>();

        if (affectedEntries.isEmpty()) {
            if (event.getEventType() == AiEventType.TIMETABLE_CONFLICT) {
                actions.add(new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.PROPOSE_TIMETABLE_CHANGE,
                        AiActionStatus.PROPOSED,
                        event.getTargetEntityType(),
                        event.getTargetEntityId(),
                        "{\"recommendation\":\"Review timetable conflict for " + event.getTargetEntityType() + "\"}"
                ));
            }
            return actions;
        }

        AiAutonomyLevel level = decision.getAutonomyLevel() != null ? decision.getAutonomyLevel() : AiAutonomyLevel.RECOMMEND;
        boolean autoExecuteAllowed = configService.isAutomationPermitted(level, decision.getConfidence() != null ? decision.getConfidence() : 0.0);

        for (TimetableEntry entry : affectedEntries) {
            UUID absentFacultyId = "FACULTY".equals(event.getTargetEntityType()) ? event.getTargetEntityId() :
                    (entry.getFaculty() != null ? entry.getFaculty().getId() : null);

            List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(entry, absentFacultyId);
            AiSubstitutionRankingResponse ranking = rankingService.rankCandidates(entry, candidates, event.getMetadata());

            if (ranking.selectedFacultyId() == null) {
                // No candidate found -> notify HOD
                AiAction notifyHod = new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.NOTIFY_HOD,
                        AiActionStatus.BLOCKED,
                        "TIMETABLE_ENTRY",
                        entry.getId(),
                        "{\"error\":\"No clash-free substitute faculty found for " + entry.getCourse().getCode() + "\"}"
                );
                notifyHod.setErrorMessage("NO_ELIGIBLE_SUBSTITUTE_CANDIDATE");
                actions.add(notifyHod);
                continue;
            }

            TimetableSubstitutionValidationResult validation = validator.validateSubstitution(entry, ranking.selectedFacultyId());
            Faculty substitute = facultyRepository.findById(ranking.selectedFacultyId()).orElse(null);
            Faculty previousFaculty = entry.getFaculty();

            if (autoExecuteAllowed && validation.valid() && substitute != null) {
                // ATOMIC AUTONOMOUS EXECUTION
                entry.setFaculty(substitute);
                entry.setNotes("Autonomous substitute assigned by AI (" + ranking.aiProvider() + "): " + substitute.getFirstName() + " " + substitute.getLastName());
                entryRepository.save(entry);

                String payload = String.format("{\"previousFacultyId\":\"%s\",\"newFacultyId\":\"%s\",\"entryId\":\"%s\",\"courseCode\":\"%s\",\"slotLabel\":\"%s\"}",
                        previousFaculty != null ? previousFaculty.getId() : "",
                        substitute.getId(),
                        entry.getId(),
                        entry.getCourse().getCode(),
                        entry.getTimeSlot().getSlotLabel());

                AiAction autoAction = new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.ASSIGN_SUBSTITUTE_FACULTY,
                        AiActionStatus.EXECUTED,
                        "TIMETABLE_ENTRY",
                        entry.getId(),
                        payload
                );
                autoAction.setExecutionResult("Successfully substituted faculty with " + substitute.getFirstName() + " " + substitute.getLastName());
                actions.add(autoAction);

                // Emitting Notifications
                emitSubstitutionNotifications(entry, previousFaculty, substitute);

            } else {
                String payload = String.format("{\"proposedFacultyId\":\"%s\",\"previousFacultyId\":\"%s\",\"reason\":\"%s\",\"confidence\":%.2f}",
                        ranking.selectedFacultyId(),
                        previousFaculty != null ? previousFaculty.getId() : "",
                        ranking.reason() != null ? ranking.reason().replace('"', '\'') : "",
                        ranking.confidence() != null ? ranking.confidence() : 0.0);

                AiAction proposedAction = new AiAction(
                        event.getId(),
                        decision.getId(),
                        AiActionType.PROPOSE_TIMETABLE_CHANGE,
                        validation.valid() ? AiActionStatus.PROPOSED : AiActionStatus.BLOCKED,
                        "TIMETABLE_ENTRY",
                        entry.getId(),
                        payload
                );
                if (!validation.valid()) {
                    proposedAction.setErrorMessage(String.join("; ", validation.violations()));
                }
                actions.add(proposedAction);
            }
        }

        return actions;
    }

    private List<TimetableEntry> findAffectedEntries(AiEvent event) {
        if ("FACULTY".equals(event.getTargetEntityType()) && event.getTargetEntityId() != null) {
            return entryRepository.findAll().stream()
                    .filter(e -> e.getStatus() == TimetableEntryStatus.ACTIVE)
                    .filter(e -> e.getFaculty() != null && e.getFaculty().getId().equals(event.getTargetEntityId()))
                    .toList();
        } else if ("TIMETABLE_ENTRY".equals(event.getTargetEntityType()) && event.getTargetEntityId() != null) {
            return entryRepository.findById(event.getTargetEntityId())
                    .map(List::of)
                    .orElse(Collections.emptyList());
        } else if ("SECTION".equals(event.getTargetEntityType()) && event.getTargetEntityId() != null) {
            return entryRepository.findBySectionIdAndStatus(event.getTargetEntityId(), TimetableEntryStatus.ACTIVE);
        }
        return Collections.emptyList();
    }

    private void emitSubstitutionNotifications(TimetableEntry entry, Faculty previousFaculty, Faculty substitute) {
        String courseCode = entry.getCourse().getCode();
        String slotLabel = entry.getTimeSlot().getDayOfWeek() + " " + entry.getTimeSlot().getSlotLabel();
        String roomNumber = entry.getClassroom().getRoomNumber();

        // 1. Notify substitute faculty
        notificationService.sendNotification(
                null,
                substitute.getEmail(),
                "FACULTY",
                "Substitute Teaching Assignment: " + courseCode,
                String.format("You have been assigned as substitute faculty for %s (Section %s) on %s in Room %s.",
                        courseCode, entry.getSection().getSectionName(), slotLabel, roomNumber),
                NotificationType.TIMETABLE_SUBSTITUTION,
                "TIMETABLE_ENTRY",
                entry.getId()
        );

        // 2. Notify absent/previous faculty
        if (previousFaculty != null) {
            notificationService.sendNotification(
                    null,
                    previousFaculty.getEmail(),
                    "FACULTY",
                    "Class Covered: " + courseCode,
                    String.format("Your class %s on %s has been assigned to substitute %s %s.",
                            courseCode, slotLabel, substitute.getFirstName(), substitute.getLastName()),
                    NotificationType.TIMETABLE_SUBSTITUTION,
                    "TIMETABLE_ENTRY",
                    entry.getId()
            );
        }
    }
}
