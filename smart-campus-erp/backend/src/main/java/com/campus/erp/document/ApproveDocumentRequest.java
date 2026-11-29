package com.campus.erp.document;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ApproveDocumentRequest {
    @NotNull
    private UUID documentId;
    private String notes;

    public ApproveDocumentRequest() {}

    public UUID getDocumentId() { return documentId; }
    public void setDocumentId(UUID documentId) { this.documentId = documentId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
