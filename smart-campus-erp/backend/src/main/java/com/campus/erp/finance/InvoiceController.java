package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;
    private final AuthorizationService authorizationService;

    public InvoiceController(InvoiceRepository invoiceRepository, AuthorizationService authorizationService) {
        this.invoiceRepository = invoiceRepository;
        this.authorizationService = authorizationService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<InvoiceDTO> getById(@PathVariable UUID id) {
        Invoice invoice = invoiceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        authorizationService.checkStudentAccess(invoice.getStudent().getId());
        return ResponseEntity.ok(InvoiceDTO.fromEntity(invoice));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<Page<InvoiceDTO>> list(
        @RequestParam(required = false) UUID studentId,
        @RequestParam(required = false) InvoiceStatus status,
        @RequestParam(required = false) UUID deptId,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(invoiceRepository.findFiltered(studentId, status, deptId, pageable)
            .map(InvoiceDTO::fromEntity));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<InvoiceDTO>> getMyInvoices() {
        User user = authorizationService.getCurrentUserEntity();
        if (user == null || user.getStudentId() == null) {
            throw new ResourceNotFoundException("Logged-in user is not associated with a student account");
        }
        List<Invoice> list = invoiceRepository.findByStudentIdOrderByDueDateAsc(user.getStudentId());
        return ResponseEntity.ok(list.stream().map(InvoiceDTO::fromEntity).collect(Collectors.toList()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<List<InvoiceDTO>> getStudentInvoices(@PathVariable UUID studentId) {
        authorizationService.checkStudentAccess(studentId);
        List<Invoice> list = invoiceRepository.findByStudentIdOrderByDueDateAsc(studentId);
        return ResponseEntity.ok(list.stream().map(InvoiceDTO::fromEntity).collect(Collectors.toList()));
    }
}
