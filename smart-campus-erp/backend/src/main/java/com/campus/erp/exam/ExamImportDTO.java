package com.campus.erp.exam;

import com.campus.erp.attendance.ImportSource;
import com.campus.erp.attendance.ImportStatus;

import java.time.Instant;
import java.util.UUID;

public class ExamImportDTO {

    private UUID id;
    private String filename;
    private ImportSource source;
    private UUID examId;
    private String examTitle;
    private ImportStatus status;
    private int totalRows;
    private int validRows;
    private int invalidRows;
    private int duplicateRows;
    private int unknownStudents;
    private String errorMessage;
    private Instant createdAt;

    public ExamImportDTO() {}

    public static ExamImportDTO fromEntity(ExamImport imp) {
        ExamImportDTO dto = new ExamImportDTO();
        dto.setId(imp.getId());
        dto.setFilename(imp.getFilename());
        dto.setSource(imp.getSource());
        if (imp.getExam() != null) {
            dto.setExamId(imp.getExam().getId());
            dto.setExamTitle(imp.getExam().getTitle());
        }
        dto.setStatus(imp.getStatus());
        dto.setTotalRows(imp.getTotalRows());
        dto.setValidRows(imp.getValidRows());
        dto.setInvalidRows(imp.getInvalidRows());
        dto.setDuplicateRows(imp.getDuplicateRows());
        dto.setUnknownStudents(imp.getUnknownStudents());
        dto.setErrorMessage(imp.getErrorMessage());
        dto.setCreatedAt(imp.getCreatedAt());
        return dto;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public ImportSource getSource() { return source; }
    public void setSource(ImportSource source) { this.source = source; }

    public UUID getExamId() { return examId; }
    public void setExamId(UUID examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public ImportStatus getStatus() { return status; }
    public void setStatus(ImportStatus status) { this.status = status; }

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getValidRows() { return validRows; }
    public void setValidRows(int validRows) { this.validRows = validRows; }

    public int getInvalidRows() { return invalidRows; }
    public void setInvalidRows(int invalidRows) { this.invalidRows = invalidRows; }

    public int getDuplicateRows() { return duplicateRows; }
    public void setDuplicateRows(int duplicateRows) { this.duplicateRows = duplicateRows; }

    public int getUnknownStudents() { return unknownStudents; }
    public void setUnknownStudents(int unknownStudents) { this.unknownStudents = unknownStudents; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
