package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final ReceiptRepository receiptRepository;
    private final AuthorizationService authorizationService;

    public PaymentController(
        PaymentService paymentService,
        PaymentRepository paymentRepository,
        ReceiptRepository receiptRepository,
        AuthorizationService authorizationService
    ) {
        this.paymentService = paymentService;
        this.paymentRepository = paymentRepository;
        this.receiptRepository = receiptRepository;
        this.authorizationService = authorizationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<PaymentDTO> recordPayment(@Valid @RequestBody RecordPaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.recordPayment(req));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<PaymentDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<Page<PaymentDTO>> list(
        @RequestParam(required = false) UUID studentId,
        @RequestParam(required = false) PaymentMethod method,
        @RequestParam(required = false) PaymentStatus status,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(paymentService.listPayments(studentId, method, status, pageable));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PaymentDTO>> getMyPayments() {
        User user = authorizationService.getCurrentUserEntity();
        if (user == null || user.getStudentId() == null) {
            throw new ResourceNotFoundException("Logged-in user is not associated with a student account");
        }
        List<Payment> list = paymentRepository.findByStudentIdOrderByPaidAtDesc(user.getStudentId());
        return ResponseEntity.ok(list.stream().map(p -> {
            String recNum = receiptRepository.findByPaymentId(p.getId()).map(Receipt::getReceiptNumber).orElse(null);
            return PaymentDTO.fromEntity(p, recNum);
        }).collect(Collectors.toList()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<List<PaymentDTO>> getStudentPayments(@PathVariable UUID studentId) {
        authorizationService.checkStudentAccess(studentId);
        List<Payment> list = paymentRepository.findByStudentIdOrderByPaidAtDesc(studentId);
        return ResponseEntity.ok(list.stream().map(p -> {
            String recNum = receiptRepository.findByPaymentId(p.getId()).map(Receipt::getReceiptNumber).orElse(null);
            return PaymentDTO.fromEntity(p, recNum);
        }).collect(Collectors.toList()));
    }
}
