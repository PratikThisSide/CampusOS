package com.campus.erp.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/import")
@PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
public class AttendanceImportController {

    private final AttendanceImportService importService;

    public AttendanceImportController(AttendanceImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/columns")
    public ResponseEntity<ColumnDetectionDTO> detectColumns(
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(importService.detectColumns(file));
    }

    @PostMapping
    public ResponseEntity<AttendanceImportDTO> uploadImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "enrollmentNoColumn", defaultValue = "0") Integer enrollmentNoColumn,
            @RequestParam(value = "studentNameColumn", defaultValue = "1") Integer studentNameColumn,
            @RequestParam(value = "courseCodeColumn", defaultValue = "2") Integer courseCodeColumn,
            @RequestParam(value = "sectionNameColumn", defaultValue = "3") Integer sectionNameColumn,
            @RequestParam(value = "dateColumn", defaultValue = "4") Integer dateColumn,
            @RequestParam(value = "statusColumn", defaultValue = "5") Integer statusColumn) {
        var mapping = new ColumnMappingDTO(enrollmentNoColumn, studentNameColumn, courseCodeColumn, sectionNameColumn, dateColumn, statusColumn);
        return ResponseEntity.ok(importService.uploadImport(file, mapping));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttendanceImportDTO> getImport(@PathVariable UUID id) {
        return ResponseEntity.ok(importService.getImport(id));
    }

    @GetMapping
    public ResponseEntity<Page<AttendanceImportDTO>> listImports(
            @RequestParam(required = false) String status, Pageable pageable) {
        return ResponseEntity.ok(importService.listImports(status, pageable));
    }

    @GetMapping("/{id}/records")
    public ResponseEntity<List<AttendanceImportRecordDTO>> getImportRecords(
            @PathVariable UUID id,
            @RequestParam(required = false) String validationStatus) {
        return ResponseEntity.ok(importService.getImportRecords(id, validationStatus));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<AttendanceImportDTO> confirmImport(@PathVariable UUID id) {
        return ResponseEntity.ok(importService.confirmImport(id));
    }

    @GetMapping("/{id}/conflicts")
    public ResponseEntity<Page<AttendanceConflictDTO>> getImportConflicts(
            @PathVariable UUID id, Pageable pageable) {
        return ResponseEntity.ok(importService.getImportConflicts(id, pageable));
    }
}
