package com.campus.erp.finance;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scholarships")
public class ScholarshipController {

    private final ScholarshipService scholarshipService;

    public ScholarshipController(ScholarshipService scholarshipService) {
        this.scholarshipService = scholarshipService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ScholarshipDTO> grant(@Valid @RequestBody CreateScholarshipRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(scholarshipService.grantScholarship(req));
    }

    @PostMapping("/waivers")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<FeeWaiverDTO> applyWaiver(@Valid @RequestBody ApplyWaiverRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(scholarshipService.applyWaiver(req));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<List<ScholarshipDTO>> getStudentScholarships(@PathVariable UUID studentId) {
        return ResponseEntity.ok(scholarshipService.getStudentScholarships(studentId));
    }

    @GetMapping("/waivers/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<List<FeeWaiverDTO>> getStudentWaivers(@PathVariable UUID studentId) {
        return ResponseEntity.ok(scholarshipService.getStudentWaivers(studentId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<List<ScholarshipDTO>> list(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(scholarshipService.listScholarships(status));
    }
}
