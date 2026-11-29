package com.campus.erp.academic;

import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/academic-terms")
@Transactional(readOnly = true)
public class AcademicTermController {

    private final AcademicTermRepository repo;

    public AcademicTermController(AcademicTermRepository repo) { this.repo = repo; }

    @GetMapping
    public ResponseEntity<List<AcademicTermDTO>> list(
            @RequestParam(required = false, defaultValue = "true") Boolean active) {
        return ResponseEntity.ok(repo.findByActive(active).stream().map(AcademicTermDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicTermDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(repo.findById(id).map(AcademicTermDTO::from)
            .orElseThrow(() -> new ResourceNotFoundException("Academic term not found")));
    }
}
