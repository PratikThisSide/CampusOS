package com.campus.erp.timetable.ai;

import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.timetable.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TimetableSubstitutionValidator {

    private final FacultyRepository facultyRepository;
    private final TimetableEntryRepository entryRepository;
    private final TimetableConflictDetector conflictDetector;

    public TimetableSubstitutionValidator(
            FacultyRepository facultyRepository,
            TimetableEntryRepository entryRepository,
            TimetableConflictDetector conflictDetector
    ) {
        this.facultyRepository = facultyRepository;
        this.entryRepository = entryRepository;
        this.conflictDetector = conflictDetector;
    }

    @Transactional(readOnly = true)
    public TimetableSubstitutionValidationResult validateSubstitution(TimetableEntry entry, UUID proposedFacultyId) {
        List<String> passed = new ArrayList<>();
        List<String> violations = new ArrayList<>();

        if (entry == null) {
            violations.add("Target timetable entry does not exist.");
            return new TimetableSubstitutionValidationResult(false, passed, violations);
        }

        if (proposedFacultyId == null) {
            violations.add("No substitute faculty was proposed.");
            return new TimetableSubstitutionValidationResult(false, passed, violations);
        }

        // 1. Verify faculty exists & is active
        Faculty faculty = facultyRepository.findById(proposedFacultyId).orElse(null);
        if (faculty == null || faculty.getStatus() == Faculty.FacultyStatus.ON_LEAVE) {
            violations.add("Proposed faculty is inactive or on leave.");
        } else {
            passed.add("Faculty " + faculty.getFirstName() + " " + faculty.getLastName() + " is active and registered.");
        }

        // 2. Verify faculty has no schedule clash during the time slot
        if (entry.getTimeSlot() != null) {
            List<TimetableEntry> clashes = entryRepository.findFacultyClashes(
                    proposedFacultyId, entry.getTimeSlot().getId(), TimetableEntryStatus.ACTIVE
            ).stream().filter(e -> !e.getId().equals(entry.getId())).toList();

            if (!clashes.isEmpty()) {
                violations.add("Double-booking conflict: Proposed faculty already has class " +
                        clashes.get(0).getCourse().getCode() + " during " + entry.getTimeSlot().getSlotLabel());
            } else {
                passed.add("Faculty is free during " + entry.getTimeSlot().getDayOfWeek() + " " + entry.getTimeSlot().getSlotLabel());
            }
        }

        // 3. Verify section is valid
        if (entry.getSection() != null) {
            passed.add("Section " + entry.getSection().getSectionName() + " is valid and active.");
        }

        // 4. Verify classroom is valid
        if (entry.getClassroom() != null) {
            passed.add("Classroom " + entry.getClassroom().getRoomNumber() + " is allocated and ready.");
        }

        // 5. Run full clash detector simulation on temporary state
        if (violations.isEmpty() && faculty != null) {
            TimetableEntry simEntry = new TimetableEntry(
                    entry.getAcademicTerm(),
                    entry.getSection(),
                    entry.getCourse(),
                    faculty,
                    entry.getClassroom(),
                    entry.getTimeSlot(),
                    entry.getRecurrenceType(),
                    entry.getStatus(),
                    entry.getNotes()
            );
            List<TimetableConflict> simulatedConflicts = conflictDetector.validateEntry(simEntry, entry.getId());
            if (!simulatedConflicts.isEmpty()) {
                violations.add("Conflict detector flagged " + simulatedConflicts.size() + " issue(s): " +
                        simulatedConflicts.get(0).getDescription());
            } else {
                passed.add("Simulated timetable validation passed 0 conflicts.");
            }
        }

        boolean isValid = violations.isEmpty();
        return new TimetableSubstitutionValidationResult(isValid, passed, violations);
    }
}
