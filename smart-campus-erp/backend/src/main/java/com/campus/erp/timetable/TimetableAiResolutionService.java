package com.campus.erp.timetable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TimetableAiResolutionService {

    private static final Logger log = LoggerFactory.getLogger(TimetableAiResolutionService.class);

    private final TimetableConflictRepository conflictRepository;
    private final ClassroomRepository classroomRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final TimetableEntryRepository entryRepository;

    public TimetableAiResolutionService(
            TimetableConflictRepository conflictRepository,
            ClassroomRepository classroomRepository,
            TimeSlotRepository timeSlotRepository,
            TimetableEntryRepository entryRepository
    ) {
        this.conflictRepository = conflictRepository;
        this.classroomRepository = classroomRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> generateResolutionOptions(UUID conflictId) {
        TimetableConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new IllegalArgumentException("Conflict not found: " + conflictId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("conflictId", conflict.getId());
        result.put("conflictType", conflict.getConflictType());
        result.put("severity", conflict.getSeverity());
        result.put("description", conflict.getDescription());

        TimetableEntry e1 = conflict.getEntry1();
        TimetableEntry e2 = conflict.getEntry2();

        List<Map<String, Object>> suggestions = new ArrayList<>();

        if (conflict.getConflictType() == ConflictType.ROOM_CLASH || conflict.getConflictType() == ConflictType.CAPACITY_OVERFLOW) {
            // Find alternate free rooms during e1's time slot
            int requiredCap = e1.getSection().getCurrentEnrollment() > 0 ?
                    e1.getSection().getCurrentEnrollment() : e1.getSection().getMaxCapacity();

            List<Classroom> allRooms = classroomRepository.findByCapacityGreaterThanEqualAndIsActiveTrueOrderByCapacityAsc(requiredCap);
            UUID slotId = e1.getTimeSlot().getId();

            for (Classroom room : allRooms) {
                if (room.getId().equals(e1.getClassroom().getId())) continue;
                if (e2 != null && room.getId().equals(e2.getClassroom().getId())) continue;

                // Check if room is free at this slot
                List<TimetableEntry> clashes = entryRepository.findClassroomClashes(
                        room.getId(), slotId, TimetableEntryStatus.ACTIVE)
                        .stream()
                        .filter(e -> !e.getId().equals(e1.getId()))
                        .toList();

                if (clashes.isEmpty()) {
                    Map<String, Object> opt = new LinkedHashMap<>();
                    opt.put("action", "CHANGE_ROOM");
                    opt.put("targetEntryId", e1.getId());
                    opt.put("targetClassroomId", room.getId());
                    opt.put("roomNumber", room.getRoomNumber());
                    opt.put("building", room.getBuilding());
                    opt.put("capacity", room.getCapacity());
                    opt.put("roomType", room.getRoomType());
                    opt.put("title", "Move " + e1.getCourse().getCode() + " to " + room.getRoomNumber() + " (" + room.getBuilding() + ")");
                    opt.put("rationale", String.format("Room %s has capacity of %d and is currently vacant on %s at %s.",
                            room.getRoomNumber(), room.getCapacity(), e1.getTimeSlot().getDayOfWeek(), e1.getTimeSlot().getSlotLabel()));
                    suggestions.add(opt);
                    if (suggestions.size() >= 3) break;
                }
            }
        }

        if (conflict.getConflictType() == ConflictType.FACULTY_CLASH ||
            conflict.getConflictType() == ConflictType.SECTION_CLASH ||
            suggestions.isEmpty()) {

            // Find alternate free time slots for e1 (and if needed e2)
            TimetableEntry target = (e2 != null) ? e2 : e1;
            List<TimeSlot> allSlots = timeSlotRepository.findByIsActiveTrueOrderByDayOfWeekAscSlotOrderAsc();

            for (TimeSlot slot : allSlots) {
                if (slot.getId().equals(target.getTimeSlot().getId())) continue;

                // Check faculty free
                List<TimetableEntry> fClashes = entryRepository.findFacultyClashes(
                        target.getFaculty().getId(), slot.getId(), TimetableEntryStatus.ACTIVE)
                        .stream().filter(e -> !e.getId().equals(target.getId())).toList();
                if (!fClashes.isEmpty()) continue;

                // Check section free
                List<TimetableEntry> sClashes = entryRepository.findSectionClashes(
                        target.getSection().getId(), slot.getId(), TimetableEntryStatus.ACTIVE)
                        .stream().filter(e -> !e.getId().equals(target.getId())).toList();
                if (!sClashes.isEmpty()) continue;

                // Check room free
                List<TimetableEntry> rClashes = entryRepository.findClassroomClashes(
                        target.getClassroom().getId(), slot.getId(), TimetableEntryStatus.ACTIVE)
                        .stream().filter(e -> !e.getId().equals(target.getId())).toList();
                if (!rClashes.isEmpty()) continue;

                Map<String, Object> opt = new LinkedHashMap<>();
                opt.put("action", "MOVE_SLOT");
                opt.put("targetEntryId", target.getId());
                opt.put("targetTimeSlotId", slot.getId());
                opt.put("dayOfWeek", slot.getDayOfWeek());
                opt.put("slotLabel", slot.getSlotLabel());
                opt.put("title", "Reschedule " + target.getCourse().getCode() + " to " + slot.getDayOfWeek() + " (" + slot.getSlotLabel() + ")");
                opt.put("rationale", String.format("Faculty %s, Section %s, and Room %s are all free on %s at %s.",
                        target.getFaculty().getLastName(), target.getSection().getSectionName(),
                        target.getClassroom().getRoomNumber(), slot.getDayOfWeek(), slot.getSlotLabel()));
                suggestions.add(opt);

                if (suggestions.size() >= 4) break;
            }
        }

        result.put("suggestionsCount", suggestions.size());
        result.put("suggestions", suggestions);
        return result;
    }
}
