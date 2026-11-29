package com.campus.erp.document;

public class MissingDocumentItemDTO {
    private DocumentType documentType;
    private String title;
    private boolean mandatory;
    private Integer semester;
    private String description;

    public MissingDocumentItemDTO() {}

    public MissingDocumentItemDTO(DocumentType documentType, String title, boolean mandatory, Integer semester, String description) {
        this.documentType = documentType;
        this.title = title;
        this.mandatory = mandatory;
        this.semester = semester;
        this.description = description;
    }

    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
