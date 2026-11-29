package com.campus.erp.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<Page<StudentDTO>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) String section,
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(service.list(search, departmentId, semester, section, status, pageable));
    }

    @GetMapping("/summary")
    public ResponseEntity<StudentSummaryDTO> summary() {
        return ResponseEntity.ok(service.getSummary());
    }

    @GetMapping("/hierarchy")
    public ResponseEntity<List<DepartmentHierarchyDTO>> getHierarchy() {
        return ResponseEntity.ok(service.getHierarchy());
    }

    @GetMapping("/me")
    public ResponseEntity<StudentDTO> getMyProfile() {
        return ResponseEntity.ok(service.getMyProfile());
    }

    @PatchMapping("/me")
    public ResponseEntity<StudentDTO> updateMyProfile(@Valid @RequestBody StudentSelfUpdateRequest request) {
        return ResponseEntity.ok(service.updateMyProfile(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL')")
    public ResponseEntity<StudentDTO> create(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL')")
    public ResponseEntity<StudentDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateStudentRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
