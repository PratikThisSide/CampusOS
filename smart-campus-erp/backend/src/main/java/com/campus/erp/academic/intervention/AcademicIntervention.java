package com.campus.erp.academic.intervention;

import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.RiskLevel;
import com.campus.erp.auth.User;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.student.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_interventions", indexes = {
    @Index(name = "idx_intervention_student", columnList = "student_id"),
    @Index(name = "idx_intervention_source_assessment", columnList = "source_assessment_id"),
    @Index(name = "idx_intervention_status", columnList = "status"),
    @Index(name = "idx_intervention_priority", columnList = "priority"),
    @Index(name = "idx_intervention_type", columnList = "intervention_type"),
    @Index(name = "idx_intervention_faculty", columnList = "assigned_faculty_id"),
    @Index(name = "idx_intervention_due_date", columnList = "due_date")
})
public class AcademicIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_assessment_id", nullable = false)
    private AcademicRiskAssessment sourceAssessment;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "intervention_type", nullable = false, length = 40)
    private InterventionType interventionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private InterventionPriority priority;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private InterventionStatus status = InterventionStatus.RECOMMENDED;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "health", nullable = false, length = 30)
    private InterventionHealth health = InterventionHealth.ON_TRACK;

    // Recurrence / Follow-up Linkage
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_intervention_id")
    private AcademicIntervention previousIntervention;

    @Column(name = "is_recurring", nullable = false)
    private Boolean isRecurring = false;

    @Column(name = "recurrence_reason", columnDefinition = "TEXT")
    private String recurrenceReason;

    @Column(name = "recurrence_interval_days")
    private Integer recurrenceIntervalDays;

    @NotNull
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Assignment & Ownership
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_faculty_id")
    private Faculty assignedFaculty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "due_date")
    private Instant dueDate;

    // SLA Tracking Deadlines
    @Column(name = "ack_sla_due_at")
    private Instant ackSlaDueAt;

    @Column(name = "start_sla_due_at")
    private Instant startSlaDueAt;

    @Column(name = "completion_sla_due_at")
    private Instant completionSlaDueAt;

    // Workflow Milestones
    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acknowledged_by")
    private User acknowledgedBy;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    // Escalation
    @Column(name = "escalated_at")
    private Instant escalatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_by")
    private User escalatedBy;

    @Column(name = "escalation_reason", columnDefinition = "TEXT")
    private String escalationReason;

    // Cancellation
    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    // Reassessment & Outcome
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reassessment_id")
    private AcademicRiskAssessment reassessment;

    @NotNull
    @Column(name = "initial_risk_score", nullable = false)
    private Double initialRiskScore;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "initial_risk_level", nullable = false, length = 20)
    private RiskLevel initialRiskLevel;

    @Column(name = "reassessment_risk_score")
    private Double reassessmentRiskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "reassessment_risk_level", length = 20)
    private RiskLevel reassessmentRiskLevel;

    @Column(name = "score_delta")
    private Double scoreDelta;

    @Column(name = "effectiveness_percentage_change")
    private Double effectivenessPercentageChange;

    @Column(name = "factor_effectiveness_json", columnDefinition = "TEXT")
    private String factorEffectivenessJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome", length = 30)
    private InterventionOutcome outcome;

    // Concurrency & Timestamps
    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AcademicIntervention() {}

    public boolean isOverdue() {
        if (status != null && status.isTerminal()) return false;
        Instant now = Instant.now();
        if (completionSlaDueAt != null && now.isAfter(completionSlaDueAt)) return true;
        return dueDate != null && now.isAfter(dueDate);
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public AcademicRiskAssessment getSourceAssessment() { return sourceAssessment; }
    public void setSourceAssessment(AcademicRiskAssessment sourceAssessment) { this.sourceAssessment = sourceAssessment; }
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
    public Faculty getAssignedFaculty() { return assignedFaculty; }
    public void setAssignedFaculty(Faculty assignedFaculty) { this.assignedFaculty = assignedFaculty; }
    public User getAssignedBy() { return assignedBy; }
    public void setAssignedBy(User assignedBy) { this.assignedBy = assignedBy; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
    public User getAcknowledgedBy() { return acknowledgedBy; }
    public void setAcknowledgedBy(User acknowledgedBy) { this.acknowledgedBy = acknowledgedBy; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public User getCompletedBy() { return completedBy; }
    public void setCompletedBy(User completedBy) { this.completedBy = completedBy; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public Instant getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(Instant escalatedAt) { this.escalatedAt = escalatedAt; }
    public User getEscalatedBy() { return escalatedBy; }
    public void setEscalatedBy(User escalatedBy) { this.escalatedBy = escalatedBy; }
    public String getEscalationReason() { return escalationReason; }
    public void setEscalationReason(String escalationReason) { this.escalationReason = escalationReason; }
    public Instant getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Instant cancelledAt) { this.cancelledAt = cancelledAt; }
    public User getCancelledBy() { return cancelledBy; }
    public void setCancelledBy(User cancelledBy) { this.cancelledBy = cancelledBy; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public AcademicRiskAssessment getReassessment() { return reassessment; }
    public void setReassessment(AcademicRiskAssessment reassessment) { this.reassessment = reassessment; }
    public Double getInitialRiskScore() { return initialRiskScore; }
    public void setInitialRiskScore(Double initialRiskScore) { this.initialRiskScore = initialRiskScore; }
    public RiskLevel getInitialRiskLevel() { return initialRiskLevel; }
    public void setInitialRiskLevel(RiskLevel initialRiskLevel) { this.initialRiskLevel = initialRiskLevel; }
    public Double getReassessmentRiskScore() { return reassessmentRiskScore; }
    public void setReassessmentRiskScore(Double reassessmentRiskScore) { this.reassessmentRiskScore = reassessmentRiskScore; }
    public RiskLevel getReassessmentRiskLevel() { return reassessmentRiskLevel; }
    public void setReassessmentRiskLevel(RiskLevel reassessmentRiskLevel) { this.reassessmentRiskLevel = reassessmentRiskLevel; }
    public Double getScoreDelta() { return scoreDelta; }
    public void setScoreDelta(Double scoreDelta) { this.scoreDelta = scoreDelta; }
    public Double getEffectivenessPercentageChange() { return effectivenessPercentageChange; }
    public void setEffectivenessPercentageChange(Double effectivenessPercentageChange) { this.effectivenessPercentageChange = effectivenessPercentageChange; }
    public String getFactorEffectivenessJson() { return factorEffectivenessJson; }
    public void setFactorEffectivenessJson(String factorEffectivenessJson) { this.factorEffectivenessJson = factorEffectivenessJson; }
    public InterventionOutcome getOutcome() { return outcome; }
    public void setOutcome(InterventionOutcome outcome) { this.outcome = outcome; }
    public InterventionHealth getHealth() { return health; }
    public void setHealth(InterventionHealth health) { this.health = health; }
    public AcademicIntervention getPreviousIntervention() { return previousIntervention; }
    public void setPreviousIntervention(AcademicIntervention previousIntervention) { this.previousIntervention = previousIntervention; }
    public Boolean getIsRecurring() { return isRecurring; }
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
