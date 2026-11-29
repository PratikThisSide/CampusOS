package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.risk.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class AcademicInterventionRecommendationService {

    private final AcademicRiskAssessmentRepository riskAssessmentRepository;
    private final AcademicInterventionRepository interventionRepository;
    private final StudentRepository studentRepository;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public AcademicInterventionRecommendationService(
            AcademicRiskAssessmentRepository riskAssessmentRepository,
            AcademicInterventionRepository interventionRepository,
            StudentRepository studentRepository
    ) {
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.interventionRepository = interventionRepository;
        this.studentRepository = studentRepository;
    }

    public List<InterventionRecommendationDTO> recommendForStudent(UUID studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));

        AcademicRiskAssessment assessment = riskAssessmentRepository.findFirstByStudentIdOrderByAssessedAtDesc(studentId)
                .orElse(null);

        if (assessment == null) {
            return Collections.emptyList();
        }

        return recommendForAssessment(assessment);
    }

    public List<InterventionRecommendationDTO> recommendForAssessment(AcademicRiskAssessment assessment) {
        UUID studentId = assessment.getStudent().getId();
        List<AcademicIntervention> activeInterventions = interventionRepository.findActiveByStudentId(studentId, TERMINAL_STATUSES);
        Map<InterventionType, AcademicIntervention> activeMap = new EnumMap<>(InterventionType.class);
        for (AcademicIntervention ai : activeInterventions) {
            activeMap.put(ai.getInterventionType(), ai);
        }

        List<InterventionRecommendationDTO> recommendations = new ArrayList<>();
        RiskLevel level = assessment.getRiskLevel();
        InterventionPriority priority = InterventionPriority.fromRiskLevel(level);

        boolean hasBacklogs = false;
        boolean hasDeterioration = false;
        boolean hasLowCgpa = false;
        boolean hasCreditLag = false;

        if (assessment.getFactorEvidences() != null) {
            for (RiskFactorEvidence ev : assessment.getFactorEvidences()) {
                if (ev.getFactorType() != null) {
                    switch (ev.getFactorType()) {
                        case ACTIVE_BACKLOGS -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 0) hasBacklogs = true;
                        }
                        case PERFORMANCE_DETERIORATION, SGPA_TRAJECTORY -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 3.0) hasDeterioration = true;
                        }
                        case CGPA_PERFORMANCE -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 8.0) hasLowCgpa = true;
                        }
                        case CREDIT_PROGRESS -> {
                            if (ev.getPointsContributed() != null && ev.getPointsContributed() > 5.0) hasCreditLag = true;
                        }
                        default -> {}
                    }
                }
            }
        }

        switch (level) {
            case CRITICAL -> {
                addRec(recommendations, InterventionType.HOD_ESCALATION, priority,
                        "Departmental HOD Escalation",
                        "Critical cumulative risk (" + assessment.getRiskScore() + "/100) mandates immediate departmental review and intervention.",
                        true, activeMap);
                addRec(recommendations, InterventionType.ACADEMIC_COUNSELLING, priority,
                        "Intensive Academic Counselling",
                        "Severe academic distress signals urgent need for psychological and structured academic counselling.",
                        true, activeMap);
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Emergency Faculty Mentorship",
                        "Dedicated faculty 1-on-1 oversight to establish a crisis academic recovery roadmap.",
                        true, activeMap);
                if (hasBacklogs) {
                    addRec(recommendations, InterventionType.BACKLOG_RECOVERY, priority,
                            "Mandatory Backlog Recovery",
                            "High arrears volume requires prioritized backlog clearance and tailored exam schedule.",
                            true, activeMap);
                }
            }
            case HIGH -> {
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Assigned Faculty Mentoring",
                        "Student exhibits elevated risk trajectory requiring structured mentor oversight.",
                        true, activeMap);
                if (hasBacklogs) {
                    addRec(recommendations, InterventionType.BACKLOG_RECOVERY, priority,
                            "Structured Backlog Recovery",
                            "Accumulated course arrears require targeted remediation and exam scheduling.",
                            true, activeMap);
                }
                if (hasDeterioration || hasLowCgpa) {
                    addRec(recommendations, InterventionType.ACADEMIC_COUNSELLING, priority,
                            "Academic Recovery Session",
                            "Accelerating grade deterioration signals need for structured study planning support.",
                            false, activeMap);
                }
                if (hasCreditLag) {
                    addRec(recommendations, InterventionType.ASSIGNMENT_SUPPORT, priority,
                            "Credit Accumulation & Coursework Support",
                            "Slow credit velocity requires active coursework and submission tracking.",
                            false, activeMap);
                }
            }
            case MODERATE -> {
                addRec(recommendations, InterventionType.FACULTY_MENTORING, priority,
                        "Proactive Faculty Advising",
                        "Early warning signals suggest periodic mentor check-ins.",
                        false, activeMap);
                if (hasBacklogs) {
                    addRec(recommendations, InterventionType.REMEDIAL_CLASS, priority,
                            "Remedial Subject Coaching",
                            "Targeted supplemental tutorial sessions for struggling subjects.",
                            false, activeMap);
                }
                if (hasDeterioration) {
                    addRec(recommendations, InterventionType.ACADEMIC_COUNSELLING, priority,
                            "Study Habit Counseling",
                            "Downward SGPA trajectory warrants early behavioral and study planning.",
                            false, activeMap);
                }
            }
            case LOW -> {
                // Low risk students do not require mandatory interventions
            }
        }

        return recommendations;
    }

    private void addRec(
            List<InterventionRecommendationDTO> list,
            InterventionType type,
            InterventionPriority priority,
            String title,
            String reason,
            boolean mandatory,
            Map<InterventionType, AcademicIntervention> activeMap
    ) {
        boolean active = activeMap.containsKey(type);
        UUID existingId = active ? activeMap.get(type).getId() : null;
        list.add(new InterventionRecommendationDTO(type, priority, title, reason, mandatory, active, existingId));
    }
}
