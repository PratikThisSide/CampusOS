package com.campus.erp.timetable;

import com.campus.erp.academic.AcademicTerm;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "timetable_conflicts")
public class TimetableConflict {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "academic_term_id", nullable = false)
    private AcademicTerm academicTerm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry1_id", nullable = false)
    private TimetableEntry entry1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entry2_id")
    private TimetableEntry entry2;

    @Enumerated(EnumType.STRING)
    @Column(name = "conflict_type", nullable = false, length = 30)
    private ConflictType conflictType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private ConflictSeverity severity = ConflictSeverity.HIGH;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ConflictStatus status = ConflictStatus.DETECTED;

    @Column(name = "resolution_details", columnDefinition = "TEXT")
    private String resolutionDetails;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public TimetableConflict() {}

    public TimetableConflict(AcademicTerm academicTerm, TimetableEntry entry1, TimetableEntry entry2, ConflictType conflictType, ConflictSeverity severity, String description, ConflictStatus status, String resolutionDetails, Instant detectedAt, Instant resolvedAt) {
        this.academicTerm = academicTerm;
        this.entry1 = entry1;
        this.entry2 = entry2;
        this.conflictType = conflictType;
        this.severity = severity != null ? severity : ConflictSeverity.HIGH;
        this.description = description;
        this.status = status != null ? status : ConflictStatus.DETECTED;
        this.resolutionDetails = resolutionDetails;
        this.detectedAt = detectedAt != null ? detectedAt : Instant.now();
        this.resolvedAt = resolvedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private AcademicTerm academicTerm;
        private TimetableEntry entry1;
        private TimetableEntry entry2;
        private ConflictType conflictType;
        private ConflictSeverity severity = ConflictSeverity.HIGH;
        private String description;
        private ConflictStatus status = ConflictStatus.DETECTED;
        private String resolutionDetails;
        private Instant detectedAt = Instant.now();
        private Instant resolvedAt;

        public Builder academicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; return this; }
        public Builder entry1(TimetableEntry entry1) { this.entry1 = entry1; return this; }
        public Builder entry2(TimetableEntry entry2) { this.entry2 = entry2; return this; }
        public Builder conflictType(ConflictType conflictType) { this.conflictType = conflictType; return this; }
        public Builder severity(ConflictSeverity severity) { this.severity = severity; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder status(ConflictStatus status) { this.status = status; return this; }
        public Builder resolutionDetails(String resolutionDetails) { this.resolutionDetails = resolutionDetails; return this; }
        public Builder detectedAt(Instant detectedAt) { this.detectedAt = detectedAt; return this; }
        public Builder resolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public TimetableConflict build() {
            return new TimetableConflict(academicTerm, entry1, entry2, conflictType, severity, description, status, resolutionDetails, detectedAt, resolvedAt);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public AcademicTerm getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(AcademicTerm academicTerm) { this.academicTerm = academicTerm; }

    public TimetableEntry getEntry1() { return entry1; }
    public void setEntry1(TimetableEntry entry1) { this.entry1 = entry1; }

    public TimetableEntry getEntry2() { return entry2; }
    public void setEntry2(TimetableEntry entry2) { this.entry2 = entry2; }

    public ConflictType getConflictType() { return conflictType; }
    public void setConflictType(ConflictType conflictType) { this.conflictType = conflictType; }

    public ConflictSeverity getSeverity() { return severity; }
    public void setSeverity(ConflictSeverity severity) { this.severity = severity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ConflictStatus getStatus() { return status; }
    public void setStatus(ConflictStatus status) { this.status = status; }

    public String getResolutionDetails() { return resolutionDetails; }
    public void setResolutionDetails(String resolutionDetails) { this.resolutionDetails = resolutionDetails; }

    public Instant getDetectedAt() { return detectedAt; }
    public void setDetectedAt(Instant detectedAt) { this.detectedAt = detectedAt; }

    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
