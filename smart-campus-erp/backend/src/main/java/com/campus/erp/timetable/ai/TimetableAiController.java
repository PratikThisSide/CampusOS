package com.campus.erp.timetable.ai;

import com.campus.erp.ai.agent.*;
import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.timetable.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/timetable/ai")
@PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'FACULTY')")
public class TimetableAiController {

    private final TimetableAiConfigService configService;
    private final FacultySubstitutionService substitutionService;
    private final TimetableAiRankingService rankingService;
    private final TimetableSubstitutionValidator validator;
    private final TimetableAiRollbackService rollbackService;
    private final TimetableEntryRepository entryRepository;
    private final FacultyRepository facultyRepository;
    private final AcademicTermRepository termRepository;
    private final TimetableConflictDetector conflictDetector;
    private final TimetableConflictRepository conflictRepository;
    private final AiEventService eventService;

    public TimetableAiController(
            TimetableAiConfigService configService,
            FacultySubstitutionService substitutionService,
            TimetableAiRankingService rankingService,
            TimetableSubstitutionValidator validator,
            TimetableAiRollbackService rollbackService,
            TimetableEntryRepository entryRepository,
            FacultyRepository facultyRepository,
            AcademicTermRepository termRepository,
            TimetableConflictDetector conflictDetector,
            TimetableConflictRepository conflictRepository,
            AiEventService eventService
    ) {
        this.configService = configService;
        this.substitutionService = substitutionService;
        this.rankingService = rankingService;
        this.validator = validator;
        this.rollbackService = rollbackService;
        this.entryRepository = entryRepository;
        this.facultyRepository = facultyRepository;
        this.termRepository = termRepository;
        this.conflictDetector = conflictDetector;
        this.conflictRepository = conflictRepository;
        this.eventService = eventService;
    }

    @GetMapping("/config")
    public ResponseEntity<TimetableAiConfigDTO> getConfig() {
        return ResponseEntity.ok(configService.getConfigDTO());
    }

    @PutMapping("/config")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TimetableAiConfigDTO> updateConfig(@RequestBody TimetableAiConfigDTO dto, Authentication auth) {
        String username = "ADMIN";
        if (auth != null) {
            if (auth.getPrincipal() instanceof com.campus.erp.auth.User u) {
                username = u.getUsername();
            } else {
                username = auth.getName();
            }
        }
        return ResponseEntity.ok(configService.updateConfig(dto, username));
    }

    @PostMapping("/audit")
    public ResponseEntity<TimetableAiAuditDTO> runTimetableAiAudit(@RequestParam(required = false) UUID termId) {
        AcademicTerm term = (termId != null) ?
                termRepository.findById(termId).orElse(null) :
                termRepository.findByActive(true).stream().findFirst().orElse(null);

        List<TimetableEntry> entries = (term != null) ?
                entryRepository.findByAcademicTermIdAndStatus(term.getId(), TimetableEntryStatus.ACTIVE) :
                entryRepository.findByStatus(TimetableEntryStatus.ACTIVE);

        // Run full audit
        if (term != null) {
            conflictDetector.runFullAudit(term.getId());
        }

        List<TimetableConflict> detectedClashes = (term != null) ?
                conflictRepository.findByAcademicTermIdAndStatus(term.getId(), ConflictStatus.DETECTED) :
                Collections.emptyList();

        List<TimetableConflictDTO> clashDTOs = detectedClashes.stream()
                .map(TimetableConflictDTO::fromEntity)
                .toList();

        List<TimetableAiSuggestionDTO> suggestions = new ArrayList<>();

        for (TimetableEntry entry : entries) {
            boolean hasClash = detectedClashes.stream()
                    .anyMatch(c -> (c.getEntry1() != null && c.getEntry1().getId().equals(entry.getId()))
                            || (c.getEntry2() != null && c.getEntry2().getId().equals(entry.getId())));

            if (hasClash) {
                List<CandidateFacultyDTO> candidates = substitutionService.findEligibleCandidates(
                        entry, entry.getFaculty() != null ? entry.getFaculty().getId() : null
                );
                AiSubstitutionRankingResponse ranking = rankingService.rankCandidates(entry, candidates, "Timetable conflict detected");

                TimetableSubstitutionValidationResult val = ranking.selectedFacultyId() != null ?
                        validator.validateSubstitution(entry, ranking.selectedFacultyId()) :
                        new TimetableSubstitutionValidationResult(false, Collections.emptyList(), List.of("No candidates available"));

                Faculty selFaculty = ranking.selectedFacultyId() != null ?
                        facultyRepository.findById(ranking.selectedFacultyId()).orElse(null) : null;

                suggestions.add(new TimetableAiSuggestionDTO(
                        entry.getId(),
                        entry.getCourse().getCode(),
                        entry.getSection().getSectionName(),
                        entry.getClassroom().getRoomNumber(),
                        entry.getTimeSlot().getDayOfWeek() + " " + entry.getTimeSlot().getSlotLabel(),
                        "FACULTY_CLASH",
                        ranking.selectedFacultyId(),
                        selFaculty != null ? selFaculty.getFirstName() + " " + selFaculty.getLastName() : "None",
                        ranking.reason(),
                        ranking.confidence(),
                        val.valid(),
                        val.checksPassed(),
                        val.violations(),
                        false,
                        null,
                        candidates
                ));
            }
        }

        return ResponseEntity.ok(new TimetableAiAuditDTO(
                entries.size(),
                detectedClashes.size(),
                suggestions.size(),
                clashDTOs,
                suggestions
        ));
    }

    @GetMapping("/vacancies/candidates")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public ResponseEntity<List<CandidateFacultyDTO>> getEligibleCandidates(@RequestParam UUID entryId) {
        TimetableEntry entry = entryRepository.findByIdWithDetails(entryId)
                .orElseGet(() -> entryRepository.findById(entryId)
                        .orElseThrow(() -> new IllegalArgumentException("Timetable entry not found: " + entryId)));
        UUID currentFacultyId = entry.getFaculty() != null ? entry.getFaculty().getId() : null;
        return ResponseEntity.ok(substitutionService.findEligibleCandidates(entry, currentFacultyId));
    }

    @PostMapping("/vacancies/trigger")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD')")
    public ResponseEntity<AiEventDTO> triggerFacultyAbsence(
            @RequestParam UUID facultyId,
            @RequestParam(required = false) String reason
    ) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + facultyId));

        List<TimetableEntry> affectedEntries = entryRepository.findAll().stream()
                .filter(e -> e.getStatus() == TimetableEntryStatus.ACTIVE)
                .filter(e -> e.getFaculty() != null && e.getFaculty().getId().equals(facultyId))
                .toList();

        String idempotencyKey = "FACULTY_ABSENCE_" + facultyId + "_" + System.currentTimeMillis();
        String reasonStr = (reason != null) ? reason : "Faculty marked unavailable";
        String metadata = "{\"facultyName\":\"" + faculty.getFirstName() + " " + faculty.getLastName() +
                "\",\"affectedEntriesCount\":" + affectedEntries.size() +
                ",\"reason\":\"" + reasonStr + "\"}";

        AiEvent event = eventService.publishEvent(
                AiEventType.FACULTY_UNAVAILABLE,
                "TIMETABLE_AUTOMATION_SERVICE",
                AiEventSeverity.HIGH,
                "FACULTY",
                facultyId,
                idempotencyKey,
                metadata
        );

        return ResponseEntity.ok(AiEventDTO.fromEntity(event));
    }

    @PostMapping("/resolve-clash")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD')")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<Map<String, Object>> applyResolution(
            @RequestParam UUID entryId,
            @RequestParam UUID substituteFacultyId,
            @RequestParam(required = false) String notes
    ) {
        TimetableEntry entry = entryRepository.findByIdWithDetails(entryId)
                .orElseGet(() -> entryRepository.findById(entryId)
                        .orElseThrow(() -> new IllegalArgumentException("Timetable entry not found: " + entryId)));

        TimetableSubstitutionValidationResult val = validator.validateSubstitution(entry, substituteFacultyId);
        if (!val.valid()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Validation failed",
                    "violations", val.violations()
            ));
        }

        Faculty substitute = facultyRepository.findById(substituteFacultyId)
                .orElseThrow(() -> new IllegalArgumentException("Substitute faculty not found: " + substituteFacultyId));

        Faculty previousFaculty = entry.getFaculty();
        entry.setFaculty(substitute);
        if (notes != null) entry.setNotes(notes);
        entryRepository.save(entry);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Successfully substituted faculty for " + entry.getCourse().getCode(),
                "previousFaculty", previousFaculty != null ? previousFaculty.getFirstName() + " " + previousFaculty.getLastName() : "None",
                "newFaculty", substitute.getFirstName() + " " + substitute.getLastName()
        ));
    }

    @PostMapping("/revert/{actionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD')")
    public ResponseEntity<AiActionDTO> rollbackAction(
            @PathVariable UUID actionId,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(rollbackService.rollbackSubstitution(actionId, reason));
    }
}
