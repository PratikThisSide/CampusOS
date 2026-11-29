package com.campus.erp.section;

import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sections")
@Transactional(readOnly = true)
public class SectionController {

    private final SectionRepository repo;

    public SectionController(SectionRepository repo) { this.repo = repo; }

    @GetMapping
    public ResponseEntity<Page<SectionDTO>> list(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID academicTermId,
            Pageable pageable) {
        return ResponseEntity.ok(repo.findAllFiltered(courseId, academicTermId, pageable).map(SectionDTO::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectionDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(repo.findById(id).map(SectionDTO::from)
            .orElseThrow(() -> new ResourceNotFoundException("Section not found")));
    }
}
