package com.campus.erp.exam;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exams/{id}/marks")
public class ExamMarksController {

    private final MarksEntryService marksEntryService;

    public ExamMarksController(MarksEntryService marksEntryService) {
        this.marksEntryService = marksEntryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<List<MarksEntryRowDTO>> getMarksGrid(@PathVariable UUID id) {
        List<MarksEntryRowDTO> rows = marksEntryService.getMarksGrid(id);
        return ResponseEntity.ok(rows);
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<List<ExamResultDTO>> submitBatchMarks(
            @PathVariable UUID id,
            @Valid @RequestBody BatchMarksEntryRequest request
    ) {
        List<ExamResultDTO> saved = marksEntryService.submitBatchMarks(id, request);
        return ResponseEntity.ok(saved);
    }
}
