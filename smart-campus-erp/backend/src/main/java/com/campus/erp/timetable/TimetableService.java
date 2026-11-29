package com.campus.erp.timetable;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class TimetableService {

    private static final Logger log = LoggerFactory.getLogger(TimetableService.class);

    private final TimetableEntryRepository entryRepository;
    private final TimetableConflictRepository conflictRepository;
    private final ClassroomRepository classroomRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AcademicTermRepository termRepository;
    private final SectionRepository sectionRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final TimetableConflictDetector conflictDetector;

    public TimetableService(
            TimetableEntryRepository entryRepository,
            TimetableConflictRepository conflictRepository,
            ClassroomRepository classroomRepository,
            TimeSlotRepository timeSlotRepository,
            AcademicTermRepository termRepository,
            SectionRepository sectionRepository,
            CourseRepository courseRepository,
            FacultyRepository facultyRepository,
            TimetableConflictDetector conflictDetector
    ) {
        this.entryRepository = entryRepository;
        this.conflictRepository = conflictRepository;
        this.classroomRepository = classroomRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.termRepository = termRepository;
        this.sectionRepository = sectionRepository;
        this.courseRepository = courseRepository;
        this.facultyRepository = facultyRepository;
        this.conflictDetector = conflictDetector;
    }

    @Transactional(readOnly = true)
    public TimetableGridDTO getSectionGrid(UUID sectionId, UUID termId) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Section not found: " + sectionId));

        AcademicTerm term = resolveTerm(termId);
        List<TimetableEntry> entries = entryRepository.findBySectionAndTermWithDetails(
                sectionId, term != null ? term.getId() : null, TimetableEntryStatus.ACTIVE);

        return buildGrid(
                "SECTION",
                section.getId(),
                "Section " + section.getSectionName(),
                section.getCourse() != null ? section.getCourse().getName() : "Section Timetable",
                term,
                entries
        );
    }

    @Transactional(readOnly = true)
    public TimetableGridDTO getFacultyGrid(UUID facultyId, UUID termId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + facultyId));

        AcademicTerm term = resolveTerm(termId);
        List<TimetableEntry> entries = entryRepository.findByFacultyAndTermWithDetails(
                facultyId, term != null ? term.getId() : null, TimetableEntryStatus.ACTIVE);

        return buildGrid(
                "FACULTY",
                faculty.getId(),
                faculty.getFirstName() + " " + faculty.getLastName(),
                faculty.getDesignation() + " · " + (faculty.getDepartment() != null ? faculty.getDepartment().getName() : ""),
                term,
                entries
        );
    }

    @Transactional(readOnly = true)
    public TimetableGridDTO getClassroomGrid(UUID classroomId, UUID termId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + classroomId));

        AcademicTerm term = resolveTerm(termId);
        List<TimetableEntry> entries = entryRepository.findByClassroomAndTermWithDetails(
                classroomId, term != null ? term.getId() : null, TimetableEntryStatus.ACTIVE);

        return buildGrid(
                "CLASSROOM",
                classroom.getId(),
                "Room " + classroom.getRoomNumber(),
                classroom.getBuilding() + " · Capacity: " + classroom.getCapacity() + " (" + classroom.getRoomType() + ")",
                term,
                entries
        );
    }

    @Transactional
    public TimetableEntryDTO createEntry(CreateTimetableEntryRequest req) {
        AcademicTerm term = termRepository.findById(req.getAcademicTermId())
                .orElseThrow(() -> new IllegalArgumentException("Academic Term not found: " + req.getAcademicTermId()));
        Section section = sectionRepository.findById(req.getSectionId())
                .orElseThrow(() -> new IllegalArgumentException("Section not found: " + req.getSectionId()));
        Course course = courseRepository.findById(req.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + req.getCourseId()));
        Faculty faculty = facultyRepository.findById(req.getFacultyId())
                .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.getFacultyId()));
        Classroom classroom = classroomRepository.findById(req.getClassroomId())
                .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + req.getClassroomId()));
        TimeSlot timeSlot = timeSlotRepository.findById(req.getTimeSlotId())
                .orElseThrow(() -> new IllegalArgumentException("Time Slot not found: " + req.getTimeSlotId()));

        TimetableEntry entry = TimetableEntry.builder()
                .academicTerm(term)
                .section(section)
                .course(course)
                .faculty(faculty)
                .classroom(classroom)
                .timeSlot(timeSlot)
                .recurrenceType(req.getRecurrenceType() != null ? req.getRecurrenceType() : RecurrenceType.WEEKLY)
                .status(TimetableEntryStatus.ACTIVE)
                .notes(req.getNotes())
                .build();

        TimetableEntry saved = entryRepository.save(entry);

        // Pre-flight conflict check
        List<TimetableConflict> clashes = conflictDetector.validateEntry(saved, null);
        if (!clashes.isEmpty()) {
            conflictRepository.saveAll(clashes);
            log.warn("Created timetable entry {} generated {} conflicts", saved.getId(), clashes.size());
        }

        return TimetableEntryDTO.fromEntity(entryRepository.findByIdWithDetails(saved.getId()).orElse(saved));
    }

    @Transactional
    public TimetableEntryDTO updateEntry(UUID id, UpdateTimetableEntryRequest req) {
        TimetableEntry entry = entryRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Timetable Entry not found: " + id));

        if (req.getFacultyId() != null) {
            Faculty f = facultyRepository.findById(req.getFacultyId())
                    .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.getFacultyId()));
            entry.setFaculty(f);
        }
        if (req.getClassroomId() != null) {
            Classroom c = classroomRepository.findById(req.getClassroomId())
                    .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + req.getClassroomId()));
            entry.setClassroom(c);
        }
        if (req.getTimeSlotId() != null) {
            TimeSlot ts = timeSlotRepository.findById(req.getTimeSlotId())
                    .orElseThrow(() -> new IllegalArgumentException("Time Slot not found: " + req.getTimeSlotId()));
            entry.setTimeSlot(ts);
        }
        if (req.getRecurrenceType() != null) {
            entry.setRecurrenceType(req.getRecurrenceType());
        }
        if (req.getStatus() != null) {
            entry.setStatus(req.getStatus());
        }
        if (req.getNotes() != null) {
            entry.setNotes(req.getNotes());
        }

        TimetableEntry saved = entryRepository.save(entry);

        // Validate updated entry
        List<TimetableConflict> clashes = conflictDetector.validateEntry(saved, saved.getId());
        if (!clashes.isEmpty()) {
            conflictRepository.saveAll(clashes);
        }

        return TimetableEntryDTO.fromEntity(entryRepository.findByIdWithDetails(saved.getId()).orElse(saved));
    }

    @Transactional
    public void deleteEntry(UUID id) {
        TimetableEntry entry = entryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Timetable Entry not found: " + id));
        entry.setStatus(TimetableEntryStatus.CANCELLED);
        entryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<TimetableConflictDTO> getConflicts(UUID termId, ConflictStatus status) {
        return conflictRepository.findConflictsWithDetails(termId, status)
                .stream()
                .map(TimetableConflictDTO::fromEntity)
                .toList();
    }

    @Transactional
    public TimetableConflictDTO resolveConflict(UUID conflictId, ResolveConflictRequest req) {
        TimetableConflict conflict = conflictRepository.findById(conflictId)
                .orElseThrow(() -> new IllegalArgumentException("Conflict not found: " + conflictId));

        if (req.getAction() == ResolveConflictRequest.ResolveAction.IGNORE) {
            conflict.setStatus(ConflictStatus.IGNORED);
            conflict.setResolutionDetails(req.getResolutionNotes() != null ? req.getResolutionNotes() : "Conflict ignored by user.");
            conflict.setResolvedAt(Instant.now());
            return TimetableConflictDTO.fromEntity(conflictRepository.save(conflict));
        }

        UUID targetEntryId = req.getTargetEntryId() != null ? req.getTargetEntryId() : conflict.getEntry1().getId();
        TimetableEntry entry = entryRepository.findByIdWithDetails(targetEntryId)
                .orElseThrow(() -> new IllegalArgumentException("Target entry not found: " + targetEntryId));

        switch (req.getAction()) {
            case MOVE_SLOT -> {
                if (req.getTargetTimeSlotId() == null) {
                    throw new IllegalArgumentException("targetTimeSlotId required for MOVE_SLOT action");
                }
                TimeSlot newSlot = timeSlotRepository.findById(req.getTargetTimeSlotId())
                        .orElseThrow(() -> new IllegalArgumentException("Time slot not found: " + req.getTargetTimeSlotId()));
                entry.setTimeSlot(newSlot);
                entryRepository.save(entry);
                conflict.setResolutionDetails(String.format("Moved %s to %s (%s). %s",
                        entry.getCourse().getCode(), newSlot.getDayOfWeek(), newSlot.getSlotLabel(),
                        req.getResolutionNotes() != null ? req.getResolutionNotes() : ""));
            }
            case CHANGE_ROOM -> {
                if (req.getTargetClassroomId() == null) {
                    throw new IllegalArgumentException("targetClassroomId required for CHANGE_ROOM action");
                }
                Classroom newRoom = classroomRepository.findById(req.getTargetClassroomId())
                        .orElseThrow(() -> new IllegalArgumentException("Classroom not found: " + req.getTargetClassroomId()));
                entry.setClassroom(newRoom);
                entryRepository.save(entry);
                conflict.setResolutionDetails(String.format("Reallocated %s to Room %s (%s). %s",
                        entry.getCourse().getCode(), newRoom.getRoomNumber(), newRoom.getBuilding(),
                        req.getResolutionNotes() != null ? req.getResolutionNotes() : ""));
            }
            case CHANGE_FACULTY -> {
                if (req.getTargetFacultyId() == null) {
                    throw new IllegalArgumentException("targetFacultyId required for CHANGE_FACULTY action");
                }
                Faculty newFaculty = facultyRepository.findById(req.getTargetFacultyId())
                        .orElseThrow(() -> new IllegalArgumentException("Faculty not found: " + req.getTargetFacultyId()));
                entry.setFaculty(newFaculty);
                entryRepository.save(entry);
                conflict.setResolutionDetails(String.format("Reassigned %s to Faculty %s %s. %s",
                        entry.getCourse().getCode(), newFaculty.getFirstName(), newFaculty.getLastName(),
                        req.getResolutionNotes() != null ? req.getResolutionNotes() : ""));
            }
            case CANCEL_ENTRY -> {
                entry.setStatus(TimetableEntryStatus.CANCELLED);
                entryRepository.save(entry);
                conflict.setResolutionDetails(String.format("Cancelled schedule entry for %s. %s",
                        entry.getCourse().getCode(), req.getResolutionNotes() != null ? req.getResolutionNotes() : ""));
            }
            default -> throw new IllegalArgumentException("Unsupported action: " + req.getAction());
        }

        conflict.setStatus(ConflictStatus.RESOLVED);
        conflict.setResolvedAt(Instant.now());
        TimetableConflict savedConflict = conflictRepository.save(conflict);

        return TimetableConflictDTO.fromEntity(savedConflict);
    }

    @Transactional(readOnly = true)
    public List<ClassroomDTO> getAllClassrooms() {
        return classroomRepository.findByIsActiveTrueOrderByRoomNumberAsc()
                .stream().map(ClassroomDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<TimeSlotDTO> getAllTimeSlots() {
        return timeSlotRepository.findByIsActiveTrueOrderByDayOfWeekAscSlotOrderAsc()
                .stream().map(TimeSlotDTO::fromEntity).toList();
    }

    private TimetableGridDTO buildGrid(
            String gridType,
            UUID targetId,
            String targetTitle,
            String targetSubtitle,
            AcademicTerm term,
            List<TimetableEntry> entries
    ) {
        List<TimeSlot> slots = timeSlotRepository.findByIsActiveTrueOrderByDayOfWeekAscSlotOrderAsc();

        // Distinct slot headers by start_time / end_time / order
        Map<Integer, TimeSlotDTO> distinctSlotsByOrder = new TreeMap<>();
        for (TimeSlot s : slots) {
            distinctSlotsByOrder.putIfAbsent(s.getSlotOrder(), TimeSlotDTO.fromEntity(s));
        }

        List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY");
        Map<String, List<TimetableEntryDTO>> schedule = new LinkedHashMap<>();
        for (String d : days) {
            schedule.put(d, new ArrayList<>());
        }

        for (TimetableEntry e : entries) {
            if (e.getTimeSlot() != null) {
                String dayName = e.getTimeSlot().getDayOfWeek().name();
                schedule.computeIfAbsent(dayName, k -> new ArrayList<>()).add(TimetableEntryDTO.fromEntity(e));
            }
        }

        long conflicts = conflictRepository.countByStatus(ConflictStatus.DETECTED);

        return TimetableGridDTO.builder()
                .gridType(gridType)
                .targetId(targetId)
                .targetTitle(targetTitle)
                .targetSubtitle(targetSubtitle)
                .termId(term != null ? term.getId() : null)
                .termName(term != null ? term.getTermName() : "Current Term")
                .timeSlots(new ArrayList<>(distinctSlotsByOrder.values()))
                .days(days)
                .schedule(schedule)
                .totalWeeklyClasses(entries.size())
                .activeConflictsCount((int) conflicts)
                .build();
    }

    private AcademicTerm resolveTerm(UUID termId) {
        if (termId != null) {
            return termRepository.findById(termId).orElse(null);
        }
        return termRepository.findByActive(true).stream().findFirst().orElse(null);
    }
}
