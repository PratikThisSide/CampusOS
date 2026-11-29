package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.AcademicInterventionRepository;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.academic.intervention.dto.FacultyCandidateDTO;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class SmartFacultyAssignmentService {

    private final FacultyRepository facultyRepository;
    private final FacultyCourseAssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final AcademicInterventionRepository interventionRepository;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public SmartFacultyAssignmentService(
            FacultyRepository facultyRepository,
            FacultyCourseAssignmentRepository assignmentRepository,
            StudentRepository studentRepository,
            AcademicInterventionRepository interventionRepository
    ) {
        this.facultyRepository = facultyRepository;
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.interventionRepository = interventionRepository;
    }

    /**
     * Resolves and deterministically ranks eligible faculty candidates for a given student.
     */
    public List<FacultyCandidateDTO> getRankedCandidates(UUID studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));

        UUID deptId = student.getDepartment() != null ? student.getDepartment().getId() : null;

        List<Faculty> allFaculty = facultyRepository.findAll();
        List<FacultyCandidateDTO> candidates = new ArrayList<>();

        for (Faculty f : allFaculty) {
            // Must not be on leave
            if (f.getStatus() == Faculty.FacultyStatus.ON_LEAVE) {
                continue;
            }

            boolean deptMatch = deptId != null && f.getDepartment() != null && deptId.equals(f.getDepartment().getId());

            // Course match: check if faculty teaches any course the student is enrolled in
            Set<UUID> accessibleStudentIds = assignmentRepository.findAccessibleStudentIdsByFacultyId(f.getId());
            boolean courseMatch = accessibleStudentIds != null && accessibleStudentIds.contains(studentId);

            // Active intervention workload
            long activeCount = interventionRepository.countActiveByFacultyId(f.getId(), TERMINAL_STATUSES);
            double workloadRatio = Math.min(1.0, activeCount / 10.0);

            // Deterministic composite scoring formula:
            // Dept Match: 40% weight
            // Course Match: 35% weight
            // Available Capacity (1 - workload): 25% weight
            double score = (deptMatch ? 0.40 : 0.05)
                         + (courseMatch ? 0.35 : 0.0)
                         + ((1.0 - workloadRatio) * 0.25);

            StringBuilder rationale = new StringBuilder();
            if (courseMatch && deptMatch) {
                rationale.append("Course instructor in same department; ");
            } else if (deptMatch) {
                rationale.append("Departmental faculty; ");
            } else if (courseMatch) {
                rationale.append("Cross-department course instructor; ");
            } else {
                rationale.append("General faculty pool; ");
            }
            rationale.append("Active cases: ").append(activeCount)
                     .append(" (Capacity: ").append(String.format("%.0f%%", (1.0 - workloadRatio) * 100)).append(")");

            String deptName = f.getDepartment() != null ? f.getDepartment().getName() : "Unassigned";

            candidates.add(new FacultyCandidateDTO(
                    f.getId(),
                    f.getFirstName() + " " + f.getLastName(),
                    deptName,
                    deptMatch,
                    courseMatch,
                    (int) activeCount,
                    workloadRatio,
                    Math.round(score * 1000.0) / 1000.0,
                    rationale.toString()
            ));
        }

        // Sort candidates:
        // 1. Higher composite score first
        // 2. Department match preference
        // 3. Lower active workload
        // 4. Stable alphabetical name tie-breaker for reproducibility
        candidates.sort(Comparator
                .comparingDouble(FacultyCandidateDTO::compositeScore).reversed()
                .thenComparing(FacultyCandidateDTO::departmentMatch, Comparator.reverseOrder())
                .thenComparingInt(FacultyCandidateDTO::activeInterventionsCount)
                .thenComparing(FacultyCandidateDTO::facultyName)
        );

        return candidates;
    }
}
