package com.campus.erp.attendance;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/conflicts")
@PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
public class AttendanceConflictController {

    private final AttendanceImportService importService;

    public AttendanceConflictController(AttendanceImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<AttendanceConflictDTO> resolveConflict(
            @PathVariable UUID id,
            @Valid @RequestBody ResolveConflictRequest request) {
        return ResponseEntity.ok(importService.resolveConflict(id, request));
    }
}
