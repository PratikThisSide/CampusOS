package com.campus.erp.timetable;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/timetable")
public class TimetableController {

    private final TimetableService timetableService;
    private final TimetableConflictDetector conflictDetector;
    private final TimetableAiResolutionService aiResolutionService;

    public TimetableController(
            TimetableService timetableService,
            TimetableConflictDetector conflictDetector,
            TimetableAiResolutionService aiResolutionService
    ) {
        this.timetableService = timetableService;
        this.conflictDetector = conflictDetector;
        this.aiResolutionService = aiResolutionService;
    }

    @GetMapping("/grid")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<TimetableGridDTO> getSectionGrid(
            @RequestParam UUID sectionId,
            @RequestParam(required = false) UUID termId
    ) {
        return ResponseEntity.ok(timetableService.getSectionGrid(sectionId, termId));
    }

    @GetMapping("/faculty/{facultyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<TimetableGridDTO> getFacultyGrid(
            @PathVariable UUID facultyId,
            @RequestParam(required = false) UUID termId
    ) {
        return ResponseEntity.ok(timetableService.getFacultyGrid(facultyId, termId));
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<TimetableGridDTO> getClassroomGrid(
            @PathVariable UUID roomId,
            @RequestParam(required = false) UUID termId
    ) {
        return ResponseEntity.ok(timetableService.getClassroomGrid(roomId, termId));
    }

    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<TimetableEntryDTO> createEntry(
            @Valid @RequestBody CreateTimetableEntryRequest req
    ) {
        TimetableEntryDTO created = timetableService.createEntry(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/entries/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<TimetableEntryDTO> updateEntry(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTimetableEntryRequest req
    ) {
        return ResponseEntity.ok(timetableService.updateEntry(id, req));
    }

    @DeleteMapping("/entries/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Void> deleteEntry(@PathVariable UUID id) {
        timetableService.deleteEntry(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/conflicts")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<TimetableConflictDTO>> getConflicts(
            @RequestParam(required = false) UUID termId,
            @RequestParam(required = false) ConflictStatus status
    ) {
        return ResponseEntity.ok(timetableService.getConflicts(termId, status));
    }

    @PostMapping("/conflicts/detect")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<ClashDetectionSummaryDTO> detectConflicts(
            @RequestParam(required = false) UUID termId
    ) {
        return ResponseEntity.ok(conflictDetector.runFullAudit(termId));
    }

    @GetMapping("/conflicts/{id}/suggestions")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Map<String, Object>> getResolutionSuggestions(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(aiResolutionService.generateResolutionOptions(id));
    }

    @PostMapping("/conflicts/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<TimetableConflictDTO> resolveConflict(
            @PathVariable UUID id,
            @RequestBody ResolveConflictRequest req
    ) {
        return ResponseEntity.ok(timetableService.resolveConflict(id, req));
    }

    @GetMapping("/classrooms")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<ClassroomDTO>> getClassrooms() {
        return ResponseEntity.ok(timetableService.getAllClassrooms());
    }

    @GetMapping("/time-slots")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<TimeSlotDTO>> getTimeSlots() {
        return ResponseEntity.ok(timetableService.getAllTimeSlots());
    }
}
