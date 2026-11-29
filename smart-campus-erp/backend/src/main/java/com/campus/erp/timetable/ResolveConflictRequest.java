package com.campus.erp.timetable;

import java.util.UUID;

public class ResolveConflictRequest {
    public enum ResolveAction {
        MOVE_SLOT,
        CHANGE_ROOM,
        CHANGE_FACULTY,
        IGNORE,
        CANCEL_ENTRY
    }

    private ResolveAction action;
    private UUID targetEntryId;
    private UUID targetTimeSlotId;
    private UUID targetClassroomId;
    private UUID targetFacultyId;
    private String resolutionNotes;

    public ResolveConflictRequest() {}

    public ResolveConflictRequest(ResolveAction action, UUID targetEntryId, UUID targetTimeSlotId, UUID targetClassroomId, UUID targetFacultyId, String resolutionNotes) {
        this.action = action;
        this.targetEntryId = targetEntryId;
        this.targetTimeSlotId = targetTimeSlotId;
        this.targetClassroomId = targetClassroomId;
        this.targetFacultyId = targetFacultyId;
        this.resolutionNotes = resolutionNotes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ResolveAction action;
        private UUID targetEntryId;
        private UUID targetTimeSlotId;
        private UUID targetClassroomId;
        private UUID targetFacultyId;
        private String resolutionNotes;

        public Builder action(ResolveAction action) { this.action = action; return this; }
        public Builder targetEntryId(UUID id) { this.targetEntryId = id; return this; }
        public Builder targetTimeSlotId(UUID id) { this.targetTimeSlotId = id; return this; }
        public Builder targetClassroomId(UUID id) { this.targetClassroomId = id; return this; }
        public Builder targetFacultyId(UUID id) { this.targetFacultyId = id; return this; }
        public Builder resolutionNotes(String notes) { this.resolutionNotes = notes; return this; }
        public ResolveConflictRequest build() {
            return new ResolveConflictRequest(action, targetEntryId, targetTimeSlotId, targetClassroomId, targetFacultyId, resolutionNotes);
        }
    }

    public ResolveAction getAction() { return action; }
    public void setAction(ResolveAction action) { this.action = action; }
    public UUID getTargetEntryId() { return targetEntryId; }
    public void setTargetEntryId(UUID targetEntryId) { this.targetEntryId = targetEntryId; }
    public UUID getTargetTimeSlotId() { return targetTimeSlotId; }
    public void setTargetTimeSlotId(UUID targetTimeSlotId) { this.targetTimeSlotId = targetTimeSlotId; }
    public UUID getTargetClassroomId() { return targetClassroomId; }
    public void setTargetClassroomId(UUID targetClassroomId) { this.targetClassroomId = targetClassroomId; }
    public UUID getTargetFacultyId() { return targetFacultyId; }
    public void setTargetFacultyId(UUID targetFacultyId) { this.targetFacultyId = targetFacultyId; }
    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
}
