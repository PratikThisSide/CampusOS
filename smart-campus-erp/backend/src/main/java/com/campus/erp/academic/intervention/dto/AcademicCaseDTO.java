package com.campus.erp.academic.intervention.dto;

import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.risk.RiskLevel;

import java.time.Instant;
import java.util.UUID;

public record AcademicCaseDTO(
        UUID id,
        UUID studentId,
        String studentName,
        String enrollmentNo,
        String departmentName,
        InterventionType interventionType,
        InterventionPriority priority,
        InterventionStatus status,
        InterventionHealth health,
        String title,
        UUID assignedFacultyId,
        String assignedFacultyName,
        Instant dueDate,
        Instant ackSlaDueAt,
        Instant startSlaDueAt,
        Instant completionSlaDueAt,
        boolean overdue,
        boolean recurring,
        UUID previousInterventionId,
        Double initialRiskScore,
        RiskLevel initialRiskLevel,
        Double reassessmentRiskScore,
        RiskLevel reassessmentRiskLevel,
        InterventionOutcome outcome,
        Instant createdAt,
        Instant updatedAt
) {
    public static AcademicCaseDTO fromEntity(AcademicIntervention e) {
        if (e == null) return null;
        UUID sId = null;
        String sName = null;
        String eNo = null;
        String dName = null;
        if (e.getStudent() != null) {
            sId = e.getStudent().getId();
            sName = e.getStudent().getFirstName() + " " + e.getStudent().getLastName();
            eNo = e.getStudent().getEnrollmentNo();
            if (e.getStudent().getDepartment() != null) {
                dName = e.getStudent().getDepartment().getName();
            }
        }

        UUID fId = null;
        String fName = null;
        if (e.getAssignedFaculty() != null) {
            fId = e.getAssignedFaculty().getId();
            fName = e.getAssignedFaculty().getFirstName() + " " + e.getAssignedFaculty().getLastName();
        }

        UUID prevId = null;
        if (e.getPreviousIntervention() != null) {
            prevId = e.getPreviousIntervention().getId();
        }

        return new AcademicCaseDTO(
                e.getId(),
                sId,
                sName,
                eNo,
                dName,
                e.getInterventionType(),
                e.getPriority(),
                e.getStatus(),
                e.getHealth(),
                e.getTitle(),
                fId,
                fName,
                e.getDueDate(),
                e.getAckSlaDueAt(),
                e.getStartSlaDueAt(),
                e.getCompletionSlaDueAt(),
                e.isOverdue(),
                Boolean.TRUE.equals(e.getIsRecurring()),
                prevId,
                e.getInitialRiskScore(),
                e.getInitialRiskLevel(),
                e.getReassessmentRiskScore(),
                e.getReassessmentRiskLevel(),
                e.getOutcome(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
