package com.campus.erp.finance;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fees/structures")
public class FeeStructureController {

    private final FeeStructureService feeStructureService;

    public FeeStructureController(FeeStructureService feeStructureService) {
        this.feeStructureService = feeStructureService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<FeeStructureDTO> create(@Valid @RequestBody CreateFeeStructureRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feeStructureService.createFeeStructure(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<FeeStructureDTO> update(@PathVariable UUID id, @Valid @RequestBody CreateFeeStructureRequest req) {
        return ResponseEntity.ok(feeStructureService.updateFeeStructure(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        feeStructureService.deleteFeeStructure(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeeStructureDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(feeStructureService.getFeeStructure(id));
    }

    @GetMapping
    public ResponseEntity<Page<FeeStructureDTO>> list(
        @RequestParam(required = false) UUID termId,
        @RequestParam(required = false) UUID deptId,
        @RequestParam(required = false) FeeType feeType,
        @RequestParam(required = false) Boolean active,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(feeStructureService.listFeeStructures(termId, deptId, feeType, active, pageable));
    }
}
