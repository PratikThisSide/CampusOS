package com.campus.erp.document;

import java.util.List;
import java.util.UUID;

public class DocumentCompletenessDTO {
    private UUID studentId;
    private String studentName;
    private String enrollmentNo;
    private Integer currentSemester;
    private String departmentName;
    private int totalRequiredDocuments;
    private int uploadedDocumentsCount;
    private int verifiedDocumentsCount;
    private int missingDocumentsCount;
    private int missingMandatoryCount;
    private double completionPercentage;
    private String profileStatus; // COMPLETE, ALMOST_COMPLETE, MISSING_MANDATORY
    private List<StudentDocumentDTO> uploadedDocuments;
    private List<MissingDocumentItemDTO> missingDocuments;
    private List<MissingDocumentItemDTO> allRequiredDocuments;

    public DocumentCompletenessDTO() {}

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }
    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public int getTotalRequiredDocuments() { return totalRequiredDocuments; }
    public void setTotalRequiredDocuments(int totalRequiredDocuments) { this.totalRequiredDocuments = totalRequiredDocuments; }
    public int getUploadedDocumentsCount() { return uploadedDocumentsCount; }
    public void setUploadedDocumentsCount(int uploadedDocumentsCount) { this.uploadedDocumentsCount = uploadedDocumentsCount; }
    public int getVerifiedDocumentsCount() { return verifiedDocumentsCount; }
    public void setVerifiedDocumentsCount(int verifiedDocumentsCount) { this.verifiedDocumentsCount = verifiedDocumentsCount; }
    public int getMissingDocumentsCount() { return missingDocumentsCount; }
    public void setMissingDocumentsCount(int missingDocumentsCount) { this.missingDocumentsCount = missingDocumentsCount; }
    public int getMissingMandatoryCount() { return missingMandatoryCount; }
    public void setMissingMandatoryCount(int missingMandatoryCount) { this.missingMandatoryCount = missingMandatoryCount; }
    public double getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; }
    public String getProfileStatus() { return profileStatus; }
    public void setProfileStatus(String profileStatus) { this.profileStatus = profileStatus; }
    public List<StudentDocumentDTO> getUploadedDocuments() { return uploadedDocuments; }
    public void setUploadedDocuments(List<StudentDocumentDTO> uploadedDocuments) { this.uploadedDocuments = uploadedDocuments; }
    public List<MissingDocumentItemDTO> getMissingDocuments() { return missingDocuments; }
    public void setMissingDocuments(List<MissingDocumentItemDTO> missingDocuments) { this.missingDocuments = missingDocuments; }
    public List<MissingDocumentItemDTO> getAllRequiredDocuments() { return allRequiredDocuments; }
    public void setAllRequiredDocuments(List<MissingDocumentItemDTO> allRequiredDocuments) { this.allRequiredDocuments = allRequiredDocuments; }
}
