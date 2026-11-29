package com.campus.erp.document;

import java.util.List;
import java.util.Map;

public class DocumentDashboardDTO {
    private long totalDocuments;
    private long totalStudents;
    private long fullyCompleteStudents;
    private long incompleteStudents;
    private double overallCompletionPercentage;
    private long pendingRequestsCount;
    private long issuedCount;
    private long revokedCount;
    private Map<String, Long> documentTypeCounts;
    private List<StudentDocumentDTO> recentDocuments;

    public DocumentDashboardDTO() {}

    public long getTotalDocuments() { return totalDocuments; }
    public void setTotalDocuments(long totalDocuments) { this.totalDocuments = totalDocuments; }
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getFullyCompleteStudents() { return fullyCompleteStudents; }
    public void setFullyCompleteStudents(long fullyCompleteStudents) { this.fullyCompleteStudents = fullyCompleteStudents; }
    public long getIncompleteStudents() { return incompleteStudents; }
    public void setIncompleteStudents(long incompleteStudents) { this.incompleteStudents = incompleteStudents; }
    public double getOverallCompletionPercentage() { return overallCompletionPercentage; }
    public void setOverallCompletionPercentage(double overallCompletionPercentage) { this.overallCompletionPercentage = overallCompletionPercentage; }
    public long getPendingRequestsCount() { return pendingRequestsCount; }
    public void setPendingRequestsCount(long pendingRequestsCount) { this.pendingRequestsCount = pendingRequestsCount; }
    public long getIssuedCount() { return issuedCount; }
    public void setIssuedCount(long issuedCount) { this.issuedCount = issuedCount; }
    public long getRevokedCount() { return revokedCount; }
    public void setRevokedCount(long revokedCount) { this.revokedCount = revokedCount; }
    public Map<String, Long> getDocumentTypeCounts() { return documentTypeCounts; }
    public void setDocumentTypeCounts(Map<String, Long> documentTypeCounts) { this.documentTypeCounts = documentTypeCounts; }
    public List<StudentDocumentDTO> getRecentDocuments() { return recentDocuments; }
    public void setRecentDocuments(List<StudentDocumentDTO> recentDocuments) { this.recentDocuments = recentDocuments; }
}
