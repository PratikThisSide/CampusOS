package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AttendanceImportService {
    ColumnDetectionDTO detectColumns(MultipartFile file);
    AttendanceImportDTO uploadImport(MultipartFile file, ColumnMappingDTO columnMapping);
    AttendanceImportDTO getImport(UUID importId);
    Page<AttendanceImportDTO> listImports(String status, Pageable pageable);
    List<AttendanceImportRecordDTO> getImportRecords(UUID importId, String validationStatus);
    AttendanceImportDTO confirmImport(UUID importId);
    Page<AttendanceConflictDTO> getImportConflicts(UUID importId, Pageable pageable);
    AttendanceConflictDTO resolveConflict(UUID conflictId, ResolveConflictRequest request);
}
