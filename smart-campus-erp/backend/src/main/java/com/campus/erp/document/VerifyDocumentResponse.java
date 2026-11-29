package com.campus.erp.document;

import java.time.LocalDate;

public class VerifyDocumentResponse {
    private boolean valid;
    private DocumentType documentType;
    private String documentTypeDisplayName;
    private String documentNumber;
    private String title;
    private LocalDate issueDate;
    private String institution = "CampusOS University of Technology";
    private DocumentStatus status;
    private String studentNameMasked;
    private String verificationCode;
    private String message;

    public VerifyDocumentResponse() {}

    public VerifyDocumentResponse(boolean valid, DocumentType documentType, String documentNumber,
                                  String title, LocalDate issueDate, DocumentStatus status,
                                  String studentNameMasked, String verificationCode, String message) {
        this.valid = valid;
        this.documentType = documentType;
        this.documentTypeDisplayName = documentType != null ? documentType.getDisplayName() : "";
        this.documentNumber = documentNumber;
        this.title = title;
        this.issueDate = issueDate;
        this.status = status;
        this.studentNameMasked = studentNameMasked;
        this.verificationCode = verificationCode;
        this.message = message;
        this.institution = "CampusOS University of Technology";
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getDocumentTypeDisplayName() { return documentTypeDisplayName; }
    public void setDocumentTypeDisplayName(String documentTypeDisplayName) { this.documentTypeDisplayName = documentTypeDisplayName; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public DocumentStatus getStatus() { return status; }
    public void setStatus(DocumentStatus status) { this.status = status; }
    public String getStudentNameMasked() { return studentNameMasked; }
    public void setStudentNameMasked(String studentNameMasked) { this.studentNameMasked = studentNameMasked; }
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
