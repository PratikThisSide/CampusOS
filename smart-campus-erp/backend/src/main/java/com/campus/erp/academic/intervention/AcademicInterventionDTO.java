package com.campus.erp.academic.intervention;

import com.campus.erp.academic.risk.RiskLevel;

import java.time.Instant;
import java.util.UUID;

public class AcademicInterventionDTO {

    private UUID id;
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private String departmentName;

    private UUID sourceAssessmentId;
    private Double initialRiskScore;
    private RiskLevel initialRiskLevel;

    private InterventionType interventionType;
    private InterventionPriority priority;
    private InterventionStatus status;
    private InterventionHealth health;

    // Recurrence / Follow-up Linkage
    private UUID previousInterventionId;
    private Boolean isRecurring;
    private String recurrenceReason;
    private Integer recurrenceIntervalDays;

    private String title;
    private String description;

    private UUID assignedFacultyId;
    private String assignedFacultyName;
    private UUID assignedById;
    private String assignedByName;
    private Instant assignedAt;
    private Instant dueDate;
    private boolean overdue;

    // SLA Tracking Deadlines
    private Instant ackSlaDueAt;
    private Instant startSlaDueAt;
    private Instant completionSlaDueAt;

    private Instant acknowledgedAt;
    private UUID acknowledgedById;
    private String acknowledgedByName;

    private Instant startedAt;

    private Instant completedAt;
    private UUID completedById;
    private String completedByName;
    private String resolutionNotes;

    private Instant escalatedAt;
    private UUID escalatedById;
    private String escalatedByName;
    private String escalationReason;

    private Instant cancelledAt;
    private UUID cancelledById;
    private String cancelledByName;
    private String cancellationReason;

    private UUID reassessmentId;
    private Double reassessmentRiskScore;
    private RiskLevel reassessmentRiskLevel;
    private Double scoreDelta;
    private Double effectivenessPercentageChange;
    private String factorEffectivenessJson;
    private InterventionOutcome outcome;

    private Long version;
    private Instant createdAt;
    private Instant updatedAt;

    public static AcademicInterventionDTO fromEntity(AcademicIntervention e) {
        if (e == null) return null;
        AcademicInterventionDTO dto = new AcademicInterventionDTO();
        dto.id = e.getId();
        if (e.getStudent() != null) {
            dto.studentId = e.getStudent().getId();
            dto.studentName = e.getStudent().getFirstName() + " " + e.getStudent().getLastName();
            dto.enrollmentNo = e.getStudent().getEnrollmentNo();
            if (e.getStudent().getDepartment() != null) {
                dto.departmentName = e.getStudent().getDepartment().getName();
            }
        }
        if (e.getSourceAssessment() != null) {
            dto.sourceAssessmentId = e.getSourceAssessment().getId();
        }
        dto.initialRiskScore = e.getInitialRiskScore();
        dto.initialRiskLevel = e.getInitialRiskLevel();
        dto.interventionType = e.getInterventionType();
        dto.priority = e.getPriority();
        dto.status = e.getStatus();
        dto.health = e.getHealth();
        if (e.getPreviousIntervention() != null) {
            dto.previousInterventionId = e.getPreviousIntervention().getId();
        }
        dto.isRecurring = e.getIsRecurring();
        dto.recurrenceReason = e.getRecurrenceReason();
        dto.recurrenceIntervalDays = e.getRecurrenceIntervalDays();
        dto.title = e.getTitle();
        dto.description = e.getDescription();

        if (e.getAssignedFaculty() != null) {
            dto.assignedFacultyId = e.getAssignedFaculty().getId();
            dto.assignedFacultyName = e.getAssignedFaculty().getFirstName() + " " + e.getAssignedFaculty().getLastName();
        }
        if (e.getAssignedBy() != null) {
            dto.assignedById = e.getAssignedBy().getId();
            dto.assignedByName = e.getAssignedBy().getUsername();
        }
        dto.assignedAt = e.getAssignedAt();
        dto.dueDate = e.getDueDate();
        dto.overdue = e.isOverdue();
        dto.ackSlaDueAt = e.getAckSlaDueAt();
        dto.startSlaDueAt = e.getStartSlaDueAt();
        dto.completionSlaDueAt = e.getCompletionSlaDueAt();

        dto.acknowledgedAt = e.getAcknowledgedAt();
        if (e.getAcknowledgedBy() != null) {
            dto.acknowledgedById = e.getAcknowledgedBy().getId();
            dto.acknowledgedByName = e.getAcknowledgedBy().getUsername();
        }

        dto.startedAt = e.getStartedAt();

        dto.completedAt = e.getCompletedAt();
        if (e.getCompletedBy() != null) {
            dto.completedById = e.getCompletedBy().getId();
            dto.completedByName = e.getCompletedBy().getUsername();
        }
        dto.resolutionNotes = e.getResolutionNotes();

        dto.escalatedAt = e.getEscalatedAt();
        if (e.getEscalatedBy() != null) {
            dto.escalatedById = e.getEscalatedBy().getId();
            dto.escalatedByName = e.getEscalatedBy().getUsername();
        }
        dto.escalationReason = e.getEscalationReason();

        dto.cancelledAt = e.getCancelledAt();
        if (e.getCancelledBy() != null) {
            dto.cancelledById = e.getCancelledBy().getId();
            dto.cancelledByName = e.getCancelledBy().getUsername();
        }
        dto.cancellationReason = e.getCancellationReason();

        if (e.getReassessment() != null) {
            dto.reassessmentId = e.getReassessment().getId();
        }
        dto.reassessmentRiskScore = e.getReassessmentRiskScore();
        dto.reassessmentRiskLevel = e.getReassessmentRiskLevel();
        dto.scoreDelta = e.getScoreDelta();
        dto.effectivenessPercentageChange = e.getEffectivenessPercentageChange();
        dto.factorEffectivenessJson = e.getFactorEffectivenessJson();
        dto.outcome = e.getOutcome();

        dto.version = e.getVersion();
        dto.createdAt = e.getCreatedAt();
        dto.updatedAt = e.getUpdatedAt();

        return dto;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public UUID getSourceAssessmentId() { return sourceAssessmentId; }
    public void setSourceAssessmentId(UUID sourceAssessmentId) { this.sourceAssessmentId = sourceAssessmentId; }
    public Double getInitialRiskScore() { return initialRiskScore; }
    public void setInitialRiskScore(Double initialRiskScore) { this.initialRiskScore = initialRiskScore; }
    public RiskLevel getInitialRiskLevel() { return initialRiskLevel; }
    public void setInitialRiskLevel(RiskLevel initialRiskLevel) { this.initialRiskLevel = initialRiskLevel; }
    public InterventionType getInterventionType() { return interventionType; }
    public void setInterventionType(InterventionType interventionType) { this.interventionType = interventionType; }
    public InterventionPriority getPriority() { return priority; }
    public void setPriority(InterventionPriority priority) { this.priority = priority; }
    public InterventionStatus getStatus() { return status; }
    public void setStatus(InterventionStatus status) { this.status = status; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public UUID getAssignedFacultyId() { return assignedFacultyId; }
    public void setAssignedFacultyId(UUID assignedFacultyId) { this.assignedFacultyId = assignedFacultyId; }
    public String getAssignedFacultyName() { return assignedFacultyName; }
    public void setAssignedFacultyName(String assignedFacultyName) { this.assignedFacultyName = assignedFacultyName; }
    public UUID getAssignedById() { return assignedById; }
    public void setAssignedById(UUID assignedById) { this.assignedById = assignedById; }
    public String getAssignedByName() { return assignedByName; }
    public void setAssignedByName(String assignedByName) { this.assignedByName = assignedByName; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public boolean isOverdue() { return overdue; }
    public void setOverdue(boolean overdue) { this.overdue = overdue; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
    public UUID getAcknowledgedById() { return acknowledgedById; }
    public void setAcknowledgedById(UUID acknowledgedById) { this.acknowledgedById = acknowledgedById; }
    public String getAcknowledgedByName() { return acknowledgedByName; }
    public void setAcknowledgedByName(String acknowledgedByName) { this.acknowledgedByName = acknowledgedByName; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public UUID getCompletedById() { return completedById; }
    public void setCompletedById(UUID completedById) { this.completedById = completedById; }
    public String getCompletedByName() { return completedByName; }
    public void setCompletedByName(String completedByName) { this.completedByName = completedByName; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public Instant getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(Instant escalatedAt) { this.escalatedAt = escalatedAt; }
    public UUID getEscalatedById() { return escalatedById; }
    public void setEscalatedById(UUID escalatedById) { this.escalatedById = escalatedById; }
    public String getEscalatedByName() { return escalatedByName; }
    public void setEscalatedByName(String escalatedByName) { this.escalatedByName = escalatedByName; }
    public String getEscalationReason() { return escalationReason; }
    public void setEscalationReason(String escalationReason) { this.escalationReason = escalationReason; }
    public Instant getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Instant cancelledAt) { this.cancelledAt = cancelledAt; }
    public UUID getCancelledById() { return cancelledById; }
    public void setCancelledById(UUID cancelledById) { this.cancelledById = cancelledById; }
    public String getCancelledByName() { return cancelledByName; }
    public void setCancelledByName(String cancelledByName) { this.cancelledByName = cancelledByName; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public UUID getReassessmentId() { return reassessmentId; }
    public void setReassessmentId(UUID reassessmentId) { this.reassessmentId = reassessmentId; }
    public Double getReassessmentRiskScore() { return reassessmentRiskScore; }
    public void setReassessmentRiskScore(Double reassessmentRiskScore) { this.reassessmentRiskScore = reassessmentRiskScore; }
    public RiskLevel getReassessmentRiskLevel() { return reassessmentRiskLevel; }
    public void setReassessmentRiskLevel(RiskLevel reassessmentRiskLevel) { this.reassessmentRiskLevel = reassessmentRiskLevel; }
    public Double getScoreDelta() { return scoreDelta; }
    public void setScoreDelta(Double scoreDelta) { this.scoreDelta = scoreDelta; }
    public InterventionOutcome getOutcome() { return outcome; }
    public void setOutcome(InterventionOutcome outcome) { this.outcome = outcome; }
    public Double getEffectivenessPercentageChange() { return effectivenessPercentageChange; }
    public void setEffectivenessPercentageChange(Double effectivenessPercentageChange) { this.effectivenessPercentageChange = effectivenessPercentageChange; }
    public String getFactorEffectivenessJson() { return factorEffectivenessJson; }
    public void setFactorEffectivenessJson(String factorEffectivenessJson) { this.factorEffectivenessJson = factorEffectivenessJson; }
    public InterventionHealth getHealth() { return health; }
    public void setHealth(InterventionHealth health) { this.health = health; }
    public UUID getPreviousInterventionId() { return previousInterventionId; }
    public void setPreviousInterventionId(UUID previousInterventionId) { this.previousInterventionId = previousInterventionId; }
    public Boolean getIsRecurring() { return isRecurring; }
    public Boolean getRecurring() { return isRecurring; }
    public void setIsRecurring(Boolean isRecurring) { this.isRecurring = isRecurring; }
    public String getRecurrenceReason() { return recurrenceReason; }
    public void setRecurrenceReason(String recurrenceReason) { this.recurrenceReason = recurrenceReason; }
    public Integer getRecurrenceIntervalDays() { return recurrenceIntervalDays; }
    public void setRecurrenceIntervalDays(Integer recurrenceIntervalDays) { this.recurrenceIntervalDays = recurrenceIntervalDays; }
    public Instant getAckSlaDueAt() { return ackSlaDueAt; }
    public void setAckSlaDueAt(Instant ackSlaDueAt) { this.ackSlaDueAt = ackSlaDueAt; }
    public Instant getStartSlaDueAt() { return startSlaDueAt; }
    public void setStartSlaDueAt(Instant startSlaDueAt) { this.startSlaDueAt = startSlaDueAt; }
    public Instant getCompletionSlaDueAt() { return completionSlaDueAt; }
    public void setCompletionSlaDueAt(Instant completionSlaDueAt) { this.completionSlaDueAt = completionSlaDueAt; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
