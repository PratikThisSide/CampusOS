package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fees/assignments")
public class FeeAssignmentController {

    private final FeeStructureService feeStructureService;
    private final StudentFeeAssignmentRepository assignmentRepository;
    private final AuthorizationService authorizationService;

    public FeeAssignmentController(FeeStructureService feeStructureService, StudentFeeAssignmentRepository assignmentRepository,
                                   AuthorizationService authorizationService) {
        this.feeStructureService = feeStructureService;
        this.assignmentRepository = assignmentRepository;
        this.authorizationService = authorizationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<StudentFeeAssignmentDTO> assignToStudent(@Valid @RequestBody AssignFeeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feeStructureService.assignFeeToStudent(req));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<List<StudentFeeAssignmentDTO>> bulkAssign(@Valid @RequestBody BulkAssignFeeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feeStructureService.bulkAssignFee(req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<Page<StudentFeeAssignmentDTO>> list(
        @RequestParam(required = false) UUID studentId,
        @RequestParam(required = false) UUID structureId,
        @RequestParam(required = false) InvoiceStatus status,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(assignmentRepository.findFiltered(studentId, structureId, status, pageable)
            .map(StudentFeeAssignmentDTO::fromEntity));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<StudentFeeAssignmentDTO> getById(@PathVariable UUID id) {
        StudentFeeAssignment asg = assignmentRepository.findById(id)
            .orElseThrow(() -> new com.campus.erp.common.ResourceNotFoundException("Fee assignment not found"));
        authorizationService.checkStudentAccess(asg.getStudent().getId());
        return ResponseEntity.ok(StudentFeeAssignmentDTO.fromEntity(asg));
    }
}
