package com.campus.erp.attendance;

import java.time.Instant;
import java.util.UUID;

public record AttendanceImportDTO(
    UUID id,
    String filename,
    String source,
    String uploadedBy,
    String status,
    int totalRows,
    int validRows,
    int invalidRows,
    int duplicateRows,
    int conflictRows,
    int unknownStudents,
    int unknownCourses,
    String errorMessage,
    Instant createdAt
) {
    public static AttendanceImportDTO from(AttendanceImport i) {
        return new AttendanceImportDTO(
            i.getId(),
            i.getFilename(),
            i.getSource().name(),
            i.getUploadedBy().getUsername(),
            i.getStatus().name(),
            i.getTotalRows(),
            i.getValidRows(),
            i.getInvalidRows(),
            i.getDuplicateRows(),
            i.getConflictRows(),
            i.getUnknownStudents(),
            i.getUnknownCourses(),
            i.getErrorMessage(),
            i.getCreatedAt()
        );
    }
}
