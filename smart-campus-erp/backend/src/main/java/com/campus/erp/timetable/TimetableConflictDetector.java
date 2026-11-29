package com.campus.erp.timetable;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class TimetableConflictDetector {

    private static final Logger log = LoggerFactory.getLogger(TimetableConflictDetector.class);

    private final TimetableEntryRepository entryRepository;
    private final TimetableConflictRepository conflictRepository;
    private final AcademicTermRepository termRepository;

    public TimetableConflictDetector(
            TimetableEntryRepository entryRepository,
            TimetableConflictRepository conflictRepository,
            AcademicTermRepository termRepository
    ) {
        this.entryRepository = entryRepository;
        this.conflictRepository = conflictRepository;
        this.termRepository = termRepository;
    }

    public List<TimetableConflict> validateEntry(TimetableEntry entry, UUID excludeId) {
        List<TimetableConflict> detected = new ArrayList<>();
        if (entry.getStatus() != TimetableEntryStatus.ACTIVE) {
            return detected;
        }

        UUID effectiveExcludeId = (excludeId != null) ? excludeId : entry.getId();
        UUID slotId = entry.getTimeSlot().getId();

        // 1. Check Faculty Double-Booking
        if (entry.getFaculty() != null) {
            List<TimetableEntry> facultyClashes = entryRepository.findFacultyClashes(
                    entry.getFaculty().getId(), slotId, TimetableEntryStatus.ACTIVE)
                    .stream()
                    .filter(e -> effectiveExcludeId == null || !e.getId().equals(effectiveExcludeId))
                    .toList();

            for (TimetableEntry other : facultyClashes) {
                detected.add(TimetableConflict.builder()
                        .academicTerm(entry.getAcademicTerm())
                        .entry1(entry)
                        .entry2(other)
                        .conflictType(ConflictType.FACULTY_CLASH)
                        .severity(ConflictSeverity.HIGH)
                        .description(String.format("Faculty %s %s is double-booked at %s (%s) for %s and %s.",
                                entry.getFaculty().getFirstName(), entry.getFaculty().getLastName(),
                                entry.getTimeSlot().getDayOfWeek(), entry.getTimeSlot().getSlotLabel(),
                                entry.getCourse().getCode(), other.getCourse().getCode()))
                        .status(ConflictStatus.DETECTED)
                        .detectedAt(Instant.now())
                        .build());
            }
        }

        // 2. Check Classroom Double-Booking
        if (entry.getClassroom() != null) {
            List<TimetableEntry> roomClashes = entryRepository.findClassroomClashes(
                    entry.getClassroom().getId(), slotId, TimetableEntryStatus.ACTIVE)
                    .stream()
                    .filter(e -> effectiveExcludeId == null || !e.getId().equals(effectiveExcludeId))
                    .toList();

            for (TimetableEntry other : roomClashes) {
                detected.add(TimetableConflict.builder()
                        .academicTerm(entry.getAcademicTerm())
                        .entry1(entry)
                        .entry2(other)
                        .conflictType(ConflictType.ROOM_CLASH)
                        .severity(ConflictSeverity.HIGH)
                        .description(String.format("Room %s is double-booked at %s (%s) for Section %s and Section %s.",
                                entry.getClassroom().getRoomNumber(),
                                entry.getTimeSlot().getDayOfWeek(), entry.getTimeSlot().getSlotLabel(),
                                entry.getSection().getSectionName(), other.getSection().getSectionName()))
                        .status(ConflictStatus.DETECTED)
                        .detectedAt(Instant.now())
                        .build());
            }
        }

        // 3. Check Section Double-Booking
        if (entry.getSection() != null) {
            List<TimetableEntry> sectionClashes = entryRepository.findSectionClashes(
                    entry.getSection().getId(), slotId, TimetableEntryStatus.ACTIVE)
                    .stream()
                    .filter(e -> effectiveExcludeId == null || !e.getId().equals(effectiveExcludeId))
                    .toList();

            for (TimetableEntry other : sectionClashes) {
                detected.add(TimetableConflict.builder()
                        .academicTerm(entry.getAcademicTerm())
                        .entry1(entry)
                        .entry2(other)
                        .conflictType(ConflictType.SECTION_CLASH)
                        .severity(ConflictSeverity.HIGH)
                        .description(String.format("Section %s has overlapping classes at %s (%s): %s vs %s.",
                                entry.getSection().getSectionName(),
                                entry.getTimeSlot().getDayOfWeek(), entry.getTimeSlot().getSlotLabel(),
                                entry.getCourse().getCode(), other.getCourse().getCode()))
                        .status(ConflictStatus.DETECTED)
                        .detectedAt(Instant.now())
                        .build());
            }
        }

        // 4. Check Room Capacity
        if (entry.getClassroom() != null && entry.getSection() != null) {
            int enrollment = entry.getSection().getCurrentEnrollment() > 0 ?
                    entry.getSection().getCurrentEnrollment() : entry.getSection().getMaxCapacity();
            int roomCap = entry.getClassroom().getCapacity();
            if (enrollment > roomCap) {
                detected.add(TimetableConflict.builder()
                        .academicTerm(entry.getAcademicTerm())
                        .entry1(entry)
                        .entry2(null)
                        .conflictType(ConflictType.CAPACITY_OVERFLOW)
                        .severity(ConflictSeverity.MEDIUM)
                        .description(String.format("Section %s enrollment (%d students) exceeds room %s capacity (%d seats).",
                                entry.getSection().getSectionName(), enrollment,
                                entry.getClassroom().getRoomNumber(), roomCap))
                        .status(ConflictStatus.DETECTED)
                        .detectedAt(Instant.now())
                        .build());
            }
        }

        return detected;
    }

    @Transactional
    public ClashDetectionSummaryDTO runFullAudit(UUID termId) {
        AcademicTerm term;
        if (termId != null) {
            term = termRepository.findById(termId).orElse(null);
        } else {
            term = termRepository.findByActive(true).stream().findFirst().orElse(null);
            if (term != null) {
                termId = term.getId();
            }
        }

        List<TimetableEntry> entries = (termId != null) ?
                entryRepository.findByAcademicTermIdAndStatusWithDetails(termId, TimetableEntryStatus.ACTIVE) :
                entryRepository.findAll();

        log.info("Running full timetable conflict audit for term {} with {} active entries", termId, entries.size());

        // Clear existing detected conflicts for clean audit
        if (termId != null) {
            List<TimetableConflict> existing = conflictRepository.findByAcademicTermIdAndStatus(termId, ConflictStatus.DETECTED);
            conflictRepository.deleteAll(existing);
        }

        List<TimetableConflict> newConflicts = new ArrayList<>();
        Set<String> processedPairs = new HashSet<>();

        int facultyClashes = 0;
        int roomClashes = 0;
        int sectionClashes = 0;
        int capacityViolations = 0;

        for (int i = 0; i < entries.size(); i++) {
            TimetableEntry e1 = entries.get(i);

            // Capacity check
            if (e1.getClassroom() != null && e1.getSection() != null) {
                int enrollment = e1.getSection().getCurrentEnrollment() > 0 ?
                        e1.getSection().getCurrentEnrollment() : e1.getSection().getMaxCapacity();
                if (enrollment > e1.getClassroom().getCapacity()) {
                    capacityViolations++;
                    newConflicts.add(TimetableConflict.builder()
                            .academicTerm(e1.getAcademicTerm())
                            .entry1(e1)
                            .conflictType(ConflictType.CAPACITY_OVERFLOW)
                            .severity(ConflictSeverity.MEDIUM)
                            .description(String.format("Section %s enrollment (%d students) exceeds room %s capacity (%d seats).",
                                    e1.getSection().getSectionName(), enrollment,
                                    e1.getClassroom().getRoomNumber(), e1.getClassroom().getCapacity()))
                            .status(ConflictStatus.DETECTED)
                            .detectedAt(Instant.now())
                            .build());
                }
            }

            for (int j = i + 1; j < entries.size(); j++) {
                TimetableEntry e2 = entries.get(j);

                // If not same time slot, no overlap conflict
                if (!e1.getTimeSlot().getId().equals(e2.getTimeSlot().getId())) {
                    continue;
                }

                String pairKey = e1.getId().compareTo(e2.getId()) < 0 ?
                        e1.getId() + "_" + e2.getId() : e2.getId() + "_" + e1.getId();

                if (processedPairs.contains(pairKey)) {
                    continue;
                }

                // Check Faculty Clash
                if (e1.getFaculty().getId().equals(e2.getFaculty().getId())) {
                    facultyClashes++;
                    processedPairs.add(pairKey);
                    newConflicts.add(TimetableConflict.builder()
                            .academicTerm(e1.getAcademicTerm())
                            .entry1(e1)
                            .entry2(e2)
                            .conflictType(ConflictType.FACULTY_CLASH)
                            .severity(ConflictSeverity.HIGH)
                            .description(String.format("Faculty %s %s is scheduled for multiple classes at %s (%s): %s and %s.",
                                    e1.getFaculty().getFirstName(), e1.getFaculty().getLastName(),
                                    e1.getTimeSlot().getDayOfWeek(), e1.getTimeSlot().getSlotLabel(),
                                    e1.getCourse().getCode(), e2.getCourse().getCode()))
                            .status(ConflictStatus.DETECTED)
                            .detectedAt(Instant.now())
                            .build());
                }

                // Check Room Clash
                if (e1.getClassroom().getId().equals(e2.getClassroom().getId())) {
                    roomClashes++;
                    processedPairs.add(pairKey);
                    newConflicts.add(TimetableConflict.builder()
                            .academicTerm(e1.getAcademicTerm())
                            .entry1(e1)
                            .entry2(e2)
                            .conflictType(ConflictType.ROOM_CLASH)
                            .severity(ConflictSeverity.HIGH)
                            .description(String.format("Room %s is double-booked at %s (%s) for Section %s and Section %s.",
                                    e1.getClassroom().getRoomNumber(),
                                    e1.getTimeSlot().getDayOfWeek(), e1.getTimeSlot().getSlotLabel(),
                                    e1.getSection().getSectionName(), e2.getSection().getSectionName()))
                            .status(ConflictStatus.DETECTED)
                            .detectedAt(Instant.now())
                            .build());
                }

                // Check Section Clash
                if (e1.getSection().getId().equals(e2.getSection().getId())) {
                    sectionClashes++;
                    processedPairs.add(pairKey);
                    newConflicts.add(TimetableConflict.builder()
                            .academicTerm(e1.getAcademicTerm())
                            .entry1(e1)
                            .entry2(e2)
                            .conflictType(ConflictType.SECTION_CLASH)
                            .severity(ConflictSeverity.HIGH)
                            .description(String.format("Section %s has multiple classes assigned at %s (%s): %s vs %s.",
                                    e1.getSection().getSectionName(),
                                    e1.getTimeSlot().getDayOfWeek(), e1.getTimeSlot().getSlotLabel(),
                                    e1.getCourse().getCode(), e2.getCourse().getCode()))
                            .status(ConflictStatus.DETECTED)
                            .detectedAt(Instant.now())
                            .build());
                }
            }
        }

        List<TimetableConflict> saved = conflictRepository.saveAll(newConflicts);

        return ClashDetectionSummaryDTO.builder()
                .totalEntriesAudited(entries.size())
                .conflictsDetected(saved.size())
                .facultyClashes(facultyClashes)
                .roomClashes(roomClashes)
                .sectionClashes(sectionClashes)
                .capacityViolations(capacityViolations)
                .conflicts(saved.stream().map(TimetableConflictDTO::fromEntity).toList())
                .build();
    }
}
