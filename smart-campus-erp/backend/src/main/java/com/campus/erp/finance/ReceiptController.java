package com.campus.erp.finance;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/receipts")
public class ReceiptController {

    private final PaymentService paymentService;

    public ReceiptController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<ReceiptDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getReceiptById(id));
    }

    @GetMapping("/number/{receiptNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'STUDENT')")
    public ResponseEntity<ReceiptDTO> getByNumber(@PathVariable String receiptNumber) {
        return ResponseEntity.ok(paymentService.getReceiptByNumber(receiptNumber));
    }
}
