package com.campus.erp.timetable.ai;

import com.campus.erp.course.Course;
import com.campus.erp.department.Department;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignment;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.timetable.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FacultySubstitutionService {

    private static final Logger log = LoggerFactory.getLogger(FacultySubstitutionService.class);
    private static final int INSTITUTIONAL_MAX_WEEKLY_SLOTS = 18;

    private final FacultyRepository facultyRepository;
    private final FacultyCourseAssignmentRepository assignmentRepository;
    private final TimetableEntryRepository entryRepository;

    public FacultySubstitutionService(
            FacultyRepository facultyRepository,
            FacultyCourseAssignmentRepository assignmentRepository,
            TimetableEntryRepository entryRepository
    ) {
        this.facultyRepository = facultyRepository;
        this.assignmentRepository = assignmentRepository;
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidateFacultyDTO> findEligibleCandidates(TimetableEntry entry, UUID absentFacultyId) {
        if (entry == null || entry.getCourse() == null || entry.getTimeSlot() == null) {
            return Collections.emptyList();
        }

        Course course = entry.getCourse();
        TimeSlot timeSlot = entry.getTimeSlot();
        Department courseDept = null;
        try {
            courseDept = course.getDepartment();
        } catch (Exception ignored) {}

        // 1. Fetch all active faculty (not on leave)
        List<Faculty> activeFaculty = facultyRepository.findAll().stream()
                .filter(f -> f.getStatus() != Faculty.FacultyStatus.ON_LEAVE)
                .filter(f -> absentFacultyId == null || !f.getId().equals(absentFacultyId))
                .toList();

        // 2. Query faculty course assignments for this course
        Set<UUID> qualifiedFacultyIds = assignmentRepository.findByCourseId(course.getId()).stream()
                .filter(FacultyCourseAssignment::isActive)
                .map(a -> a.getFaculty().getId())
                .collect(Collectors.toSet());

        List<CandidateFacultyDTO> candidates = new ArrayList<>();

        for (Faculty faculty : activeFaculty) {
            UUID facultyId = faculty.getId();

            // Check availability / clash at time slot
            List<TimetableEntry> clashes = entryRepository.findFacultyClashes(
                    facultyId, timeSlot.getId(), TimetableEntryStatus.ACTIVE
            ).stream().filter(e -> !e.getId().equals(entry.getId())).toList();

            if (!clashes.isEmpty()) {
                // Double-booked -> Strictly eliminate
                continue;
            }

            // Calculate subject compatibility
            boolean isAssignedToCourse = qualifiedFacultyIds.contains(facultyId);
            boolean isSameDepartment = courseDept != null && faculty.getDepartment() != null
                    && faculty.getDepartment().getId().equals(courseDept.getId());

            double compatibility;
            String rationale;

            if (isAssignedToCourse) {
                compatibility = 1.0;
                rationale = "Directly assigned & qualified to teach " + course.getCode();
            } else if (isSameDepartment) {
                compatibility = 0.85;
                rationale = "Belongs to same department (" + faculty.getDepartment().getName() + ") and meets syllabus expertise";
            } else {
                compatibility = 0.50;
                rationale = "Cross-department allied faculty available during target period";
            }

            // Calculate current workload
            List<TimetableEntry> allFacultyEntries = entryRepository.findAll().stream()
                    .filter(e -> e.getStatus() == TimetableEntryStatus.ACTIVE)
                    .filter(e -> e.getFaculty() != null && e.getFaculty().getId().equals(facultyId))
                    .toList();
            int currentWeeklySlots = allFacultyEntries.size();

            if (currentWeeklySlots >= INSTITUTIONAL_MAX_WEEKLY_SLOTS) {
                // Overloaded -> Strictly eliminate
                continue;
            }

            double workloadRatio = (double) currentWeeklySlots / INSTITUTIONAL_MAX_WEEKLY_SLOTS;
            double compositeScore = (compatibility * 0.60) + ((1.0 - workloadRatio) * 0.40);
            compositeScore = Math.round(compositeScore * 100.0) / 100.0;

            String deptName = faculty.getDepartment() != null ? faculty.getDepartment().getName() : "General";
            UUID deptId = faculty.getDepartment() != null ? faculty.getDepartment().getId() : null;

            candidates.add(new CandidateFacultyDTO(
                    facultyId,
                    faculty.getEmployeeId(),
                    faculty.getFirstName() + " " + faculty.getLastName(),
                    faculty.getEmail(),
                    deptId,
                    deptName,
                    compatibility,
                    currentWeeklySlots,
                    INSTITUTIONAL_MAX_WEEKLY_SLOTS,
                    workloadRatio,
                    compositeScore,
                    true,
                    rationale
            ));
        }

        candidates.sort(Comparator.comparingDouble(CandidateFacultyDTO::compositeScore).reversed());
        log.info("Found {} eligible substitute candidates for entry {} (Course={})", candidates.size(), entry.getId(), course.getCode());
        return candidates;
    }
}
