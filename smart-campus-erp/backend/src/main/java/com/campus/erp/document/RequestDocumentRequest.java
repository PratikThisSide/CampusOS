package com.campus.erp.document;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class RequestDocumentRequest {
    private UUID studentId;
    @NotNull
    private DocumentType documentType;
    private String title;
    private String description;
    private String purpose;

    public RequestDocumentRequest() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
}
