package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.common.ValidationException;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.finance.*;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PaymentAndReceiptTests {

    @Autowired private PaymentService paymentService;
    @Autowired private FeeStructureService feeStructureService;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private ReceiptRepository receiptRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;

    private Student student;
    private Invoice invoice;

    @BeforeEach
    void setUp() {
        userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        Department dept = departmentRepository.save(new Department("PAY_TEST", "Payment Dept", "Pay"));

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Spring 2026");
        term.setAcademicYear("2025-26");
        term.setSemesterNumber(2);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 5, 30));
        term.setActive(true);
        term = termRepository.save(term);

        student = new Student();
        student.setEnrollmentNo("PAY-STU-001");
        student.setFirstName("Charlie");
        student.setLastName("Payee");
        student.setEmail("charlie.pay@test.edu");
        student.setDepartment(dept);
        student.setSemester(2);
        student.setSection("A");
        student.setStatus(Student.StudentStatus.ACTIVE);
        student = studentRepository.save(student);

        CreateFeeStructureRequest req = new CreateFeeStructureRequest();
        req.setName("Spring Tuition");
        req.setAcademicTermId(term.getId());
        req.setDepartmentId(dept.getId());
        req.setFeeType(FeeType.TUITION);
        req.setAmount(new BigDecimal("50000.00"));
        req.setDueDate(LocalDate.of(2026, 3, 1));

        FeeStructureDTO structure = feeStructureService.createFeeStructure(req);
        feeStructureService.assignFeeToStudent(new AssignFeeRequest(student.getId(), structure.getId()));
        invoice = invoiceRepository.findByStudentId(student.getId()).get(0);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void recordPartialPayment_updatesInvoiceAndGeneratesReceipt() {
        RecordPaymentRequest req = new RecordPaymentRequest(
            invoice.getId(),
            new BigDecimal("20000.00"),
            PaymentMethod.UPI,
            "TXN-UPI-TEST-1001"
        );

        PaymentDTO payment = paymentService.recordPayment(req);
        assertNotNull(payment.getId());
        assertEquals(new BigDecimal("20000.00"), payment.getAmount());
        assertNotNull(payment.getReceiptNumber());
        assertTrue(payment.getReceiptNumber().startsWith("REC-"));

        // Verify Invoice status changed to PARTIALLY_PAID
        Invoice updatedInv = invoiceRepository.findById(invoice.getId()).orElseThrow();
        assertEquals(new BigDecimal("20000.00"), updatedInv.getPaidAmount());
        assertEquals(new BigDecimal("30000.00"), updatedInv.getOutstandingBalance());
        assertEquals(InvoiceStatus.PARTIALLY_PAID, updatedInv.getStatus());

        // Verify Receipt entity exists
        ReceiptDTO receipt = paymentService.getReceiptByNumber(payment.getReceiptNumber());
        assertEquals(payment.getReceiptNumber(), receipt.getReceiptNumber());
        assertEquals(new BigDecimal("20000.00"), receipt.getAmountPaid());
        assertEquals(new BigDecimal("30000.00"), receipt.getRemainingBalance());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void recordFullPayment_settlesInvoice() {
        RecordPaymentRequest req = new RecordPaymentRequest(
            invoice.getId(),
            new BigDecimal("50000.00"),
            PaymentMethod.BANK_TRANSFER,
            "TXN-NEFT-TEST-2002"
        );

        PaymentDTO payment = paymentService.recordPayment(req);
        assertEquals(InvoiceStatus.PAID, payment.getInvoiceNumber() != null ? invoiceRepository.findById(invoice.getId()).get().getStatus() : null);

        Invoice updatedInv = invoiceRepository.findById(invoice.getId()).orElseThrow();
        assertEquals(new BigDecimal("50000.00"), updatedInv.getPaidAmount());
        assertEquals(new BigDecimal("0.00"), updatedInv.getOutstandingBalance());
        assertEquals(InvoiceStatus.PAID, updatedInv.getStatus());
        assertNotNull(updatedInv.getPaidAt());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void recordOverpayment_throwsValidationException() {
        RecordPaymentRequest req = new RecordPaymentRequest(
            invoice.getId(),
            new BigDecimal("60000.00"), // Exceeds 50,000
            PaymentMethod.CASH,
            "TXN-CASH-TEST-3003"
        );

        assertThrows(ValidationException.class, () -> paymentService.recordPayment(req));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void recordDuplicateTransactionRef_throwsValidationException() {
        RecordPaymentRequest req1 = new RecordPaymentRequest(
            invoice.getId(),
            new BigDecimal("10000.00"),
            PaymentMethod.UPI,
            "TXN-DUP-REF-999"
        );
        paymentService.recordPayment(req1);

        RecordPaymentRequest req2 = new RecordPaymentRequest(
            invoice.getId(),
            new BigDecimal("10000.00"),
            PaymentMethod.UPI,
            "TXN-DUP-REF-999" // duplicate
        );
        assertThrows(ValidationException.class, () -> paymentService.recordPayment(req2));
    }
}

