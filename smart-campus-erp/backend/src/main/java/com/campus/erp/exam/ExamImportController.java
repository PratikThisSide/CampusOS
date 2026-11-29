package com.campus.erp.exam;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/results/import")
public class ExamImportController {

    private final ExamImportService importService;

    public ExamImportController(ExamImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/detect-columns")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamColumnDetectionDTO> detectColumns(@RequestParam("file") MultipartFile file) {
        ExamColumnDetectionDTO detection = importService.detectColumns(file);
        return ResponseEntity.ok(detection);
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamImportDTO> uploadAndValidate(
            @RequestParam("file") MultipartFile file,
            @RequestPart("mapping") ExamColumnMappingDTO mapping
    ) {
        ExamImportDTO dto = importService.uploadAndValidate(file, mapping);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{importId}/records")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<List<ExamImportRecordDTO>> getImportRecords(@PathVariable UUID importId) {
        List<ExamImportRecordDTO> records = importService.getImportRecords(importId);
        return ResponseEntity.ok(records);
    }

    @PostMapping("/{importId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamImportDTO> confirmImport(@PathVariable UUID importId) {
        ExamImportDTO completed = importService.confirmImport(importId);
        return ResponseEntity.ok(completed);
    }
}
