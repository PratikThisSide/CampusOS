package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Transactional
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final AtomicLong RECEIPT_SEQ = new AtomicLong(System.currentTimeMillis() % 1000000);

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final StudentFeeAssignmentRepository assignmentRepository;
    private final ReceiptRepository receiptRepository;
    private final StudentRepository studentRepository;
    private final FinanceAuditLogRepository auditLogRepository;
    private final AuthorizationService authorizationService;

    public PaymentService(
        PaymentRepository paymentRepository,
        InvoiceRepository invoiceRepository,
        StudentFeeAssignmentRepository assignmentRepository,
        ReceiptRepository receiptRepository,
        StudentRepository studentRepository,
        FinanceAuditLogRepository auditLogRepository,
        AuthorizationService authorizationService
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.assignmentRepository = assignmentRepository;
        this.receiptRepository = receiptRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.authorizationService = authorizationService;
    }

    /**
     * Records a payment against an invoice or allocates across oldest unpaid invoices.
     */
    public PaymentDTO recordPayment(RecordPaymentRequest req) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Payment amount must be greater than zero");
        }

        if (req.getTransactionReference() != null && !req.getTransactionReference().isBlank()) {
            if (paymentRepository.findByTransactionReference(req.getTransactionReference()).isPresent()) {
                throw new ValidationException("Duplicate transaction reference: " + req.getTransactionReference());
            }
        }

        Invoice invoice;
        Student student;

        if (req.getInvoiceId() != null) {
            invoice = invoiceRepository.findById(req.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
            student = invoice.getStudent();
        } else if (req.getStudentId() != null) {
            student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            List<Invoice> outstanding = invoiceRepository.findOutstandingByStudentId(student.getId());
            if (outstanding.isEmpty()) {
                throw new ValidationException("No outstanding invoices found for student: " + student.getEnrollmentNo());
            }
            invoice = outstanding.get(0); // Oldest outstanding invoice
        } else {
            throw new ValidationException("Either invoiceId or studentId must be provided");
        }

        authorizationService.checkStudentAccess(student.getId());

        if (invoice.getStatus() == InvoiceStatus.CANCELLED || invoice.getStatus() == InvoiceStatus.WAIVED) {
            throw new ValidationException("Cannot make payments on " + invoice.getStatus() + " invoice");
        }

        BigDecimal outstanding = invoice.getOutstandingBalance();
        if (req.getAmount().compareTo(outstanding) > 0) {
            throw new ValidationException(String.format("Payment amount (₹%s) exceeds invoice outstanding balance (₹%s)", req.getAmount(), outstanding));
        }

        User recorder = authorizationService.getCurrentUserEntity();

        String ref = req.getTransactionReference();
        if (ref == null || ref.isBlank()) {
            ref = "TXN-" + req.getPaymentMethod() + "-" + System.currentTimeMillis();
        }

        Payment payment = new Payment(
            invoice,
            student,
            req.getAmount(),
            req.getPaymentMethod(),
            ref,
            PaymentStatus.SUCCESS,
            recorder,
            req.getRemarks()
        );
        Payment savedPayment = paymentRepository.save(payment);

        // Update Invoice Paid Amount and Status
        BigDecimal newPaidAmount = invoice.getPaidAmount().add(req.getAmount());
        invoice.setPaidAmount(newPaidAmount);
        if (newPaidAmount.compareTo(invoice.getAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
            invoice.setPaidAt(Instant.now());
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        invoiceRepository.save(invoice);

        // Update Assignment Paid Amount and Status
        StudentFeeAssignment asg = invoice.getAssignment();
        if (asg != null) {
            BigDecimal asgPaid = asg.getPaidAmount().add(req.getAmount());
            asg.setPaidAmount(asgPaid);
            if (asgPaid.compareTo(asg.getFinalAmount()) >= 0) {
                asg.setStatus(InvoiceStatus.PAID);
            } else {
                asg.setStatus(InvoiceStatus.PARTIALLY_PAID);
            }
            assignmentRepository.save(asg);
        }

        // Generate Official Receipt
        String receiptNumber = generateReceiptNumber();
        Receipt receipt = new Receipt(
            savedPayment,
            receiptNumber,
            "Official payment receipt for invoice " + invoice.getInvoiceNumber()
        );
        receiptRepository.save(receipt);

        auditLogRepository.save(new FinanceAuditLog(
            recorder,
            "PAYMENT",
            savedPayment.getId(),
            "RECORD_PAYMENT",
            null,
            String.format("Recorded ₹%s for %s via %s (Ref: %s)", savedPayment.getAmount(), student.getEnrollmentNo(), req.getPaymentMethod(), ref),
            "Payment settlement"
        ));

        log.info("Payment recorded successfully: id={}, student={}, amount={}, receipt={}", savedPayment.getId(), student.getEnrollmentNo(), savedPayment.getAmount(), receiptNumber);
        return PaymentDTO.fromEntity(savedPayment, receiptNumber);
    }

    @Transactional(readOnly = true)
    public PaymentDTO getPaymentById(UUID id) {
        Payment payment = paymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        authorizationService.checkStudentAccess(payment.getStudent().getId());
        String receiptNum = receiptRepository.findByPaymentId(payment.getId()).map(Receipt::getReceiptNumber).orElse(null);
        return PaymentDTO.fromEntity(payment, receiptNum);
    }

    @Transactional(readOnly = true)
    public ReceiptDTO getReceiptById(UUID id) {
        Receipt receipt = receiptRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Receipt not found"));
        authorizationService.checkStudentAccess(receipt.getPayment().getStudent().getId());
        return ReceiptDTO.fromEntity(receipt);
    }

    @Transactional(readOnly = true)
    public ReceiptDTO getReceiptByNumber(String receiptNumber) {
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
            .orElseThrow(() -> new ResourceNotFoundException("Receipt not found"));
        authorizationService.checkStudentAccess(receipt.getPayment().getStudent().getId());
        return ReceiptDTO.fromEntity(receipt);
    }

    @Transactional(readOnly = true)
    public Page<PaymentDTO> listPayments(UUID studentId, PaymentMethod method, PaymentStatus status, Pageable pageable) {
        if (studentId != null) {
            authorizationService.checkStudentAccess(studentId);
        } else {
            authorizationService.checkListAccess();
        }
        return paymentRepository.findFiltered(studentId, method, status, pageable)
            .map(p -> {
                String recNum = receiptRepository.findByPaymentId(p.getId()).map(Receipt::getReceiptNumber).orElse(null);
                return PaymentDTO.fromEntity(p, recNum);
            });
    }

    private String generateReceiptNumber() {
        long seq = RECEIPT_SEQ.incrementAndGet();
        return String.format("REC-%d-%06d", Year.now().getValue(), seq % 1000000);
    }
}
