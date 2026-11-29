package com.campus.erp.timetable;

import java.time.Instant;
import java.util.UUID;

public class TimetableConflictDTO {
    private UUID id;
    private UUID academicTermId;
    private String termName;
    private TimetableEntryDTO entry1;
    private TimetableEntryDTO entry2;
    private ConflictType conflictType;
    private ConflictSeverity severity;
    private String description;
    private ConflictStatus status;
    private String resolutionDetails;
    private Instant detectedAt;
    private Instant resolvedAt;

    public TimetableConflictDTO() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final TimetableConflictDTO dto = new TimetableConflictDTO();

        public Builder id(UUID id) { dto.id = id; return this; }
        public Builder academicTermId(UUID id) { dto.academicTermId = id; return this; }
        public Builder termName(String name) { dto.termName = name; return this; }
        public Builder entry1(TimetableEntryDTO entry1) { dto.entry1 = entry1; return this; }
        public Builder entry2(TimetableEntryDTO entry2) { dto.entry2 = entry2; return this; }
        public Builder conflictType(ConflictType type) { dto.conflictType = type; return this; }
        public Builder severity(ConflictSeverity severity) { dto.severity = severity; return this; }
        public Builder description(String desc) { dto.description = desc; return this; }
        public Builder status(ConflictStatus status) { dto.status = status; return this; }
        public Builder resolutionDetails(String details) { dto.resolutionDetails = details; return this; }
        public Builder detectedAt(Instant at) { dto.detectedAt = at; return this; }
        public Builder resolvedAt(Instant at) { dto.resolvedAt = at; return this; }

        public TimetableConflictDTO build() {
            return dto;
        }
    }

    public static TimetableConflictDTO fromEntity(TimetableConflict tc) {
        if (tc == null) return null;
        return builder()
                .id(tc.getId())
                .academicTermId(tc.getAcademicTerm() != null ? tc.getAcademicTerm().getId() : null)
                .termName(tc.getAcademicTerm() != null ? tc.getAcademicTerm().getTermName() : null)
                .entry1(TimetableEntryDTO.fromEntity(tc.getEntry1()))
                .entry2(tc.getEntry2() != null ? TimetableEntryDTO.fromEntity(tc.getEntry2()) : null)
                .conflictType(tc.getConflictType())
                .severity(tc.getSeverity())
                .description(tc.getDescription())
                .status(tc.getStatus())
                .resolutionDetails(tc.getResolutionDetails())
                .detectedAt(tc.getDetectedAt())
                .resolvedAt(tc.getResolvedAt())
                .build();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }
    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }
    public TimetableEntryDTO getEntry1() { return entry1; }
    public void setEntry1(TimetableEntryDTO entry1) { this.entry1 = entry1; }
    public TimetableEntryDTO getEntry2() { return entry2; }
    public void setEntry2(TimetableEntryDTO entry2) { this.entry2 = entry2; }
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
}
