package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.finance.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FinanceSecurityAndIdorTests {

    @Autowired private FinanceAnalyticsService analyticsService;
    @Autowired private PaymentService paymentService;
    @Autowired private FeeStructureService feeStructureService;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User studentAUser;
    private User studentBUser;
    private Student studentA;
    private Student studentB;
    private Invoice studentBInvoice;

    @BeforeEach
    void setUp() {
        Department dept = departmentRepository.save(new Department("SEC_FIN", "Security Dept", "Sec"));

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-27");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        studentA = new Student();
        studentA.setEnrollmentNo("STU-SEC-A");
        studentA.setFirstName("Student");
        studentA.setLastName("Alpha");
        studentA.setEmail("student.a@test.edu");
        studentA.setDepartment(dept);
        studentA.setSemester(1);
        studentA.setSection("A");
        studentA.setStatus(Student.StudentStatus.ACTIVE);
        studentA = studentRepository.save(studentA);

        studentB = new Student();
        studentB.setEnrollmentNo("STU-SEC-B");
        studentB.setFirstName("Student");
        studentB.setLastName("Beta");
        studentB.setEmail("student.b@test.edu");
        studentB.setDepartment(dept);
        studentB.setSemester(1);
        studentB.setSection("A");
        studentB.setStatus(Student.StudentStatus.ACTIVE);
        studentB = studentRepository.save(studentB);

        studentAUser = new User("student_a", "studenta@test.edu", passwordEncoder.encode("pass"), UserRole.STUDENT);
        studentAUser.setStudentId(studentA.getId());
        studentAUser = userRepository.save(studentAUser);

        studentBUser = new User("student_b", "studentb@test.edu", passwordEncoder.encode("pass"), UserRole.STUDENT);
        studentBUser.setStudentId(studentB.getId());
        studentBUser = userRepository.save(studentBUser);

        // Create structure and assign to student B
        CreateFeeStructureRequest req = new CreateFeeStructureRequest();
        req.setName("Tuition Fee");
        req.setAcademicTermId(term.getId());
        req.setDepartmentId(dept.getId());
        req.setFeeType(FeeType.TUITION);
        req.setAmount(new BigDecimal("60000.00"));
        req.setDueDate(LocalDate.of(2026, 9, 30));

        // Create as admin context
        User adminUser = userRepository.save(new User("sec_admin", "sec_admin@test.edu", passwordEncoder.encode("pass"), UserRole.ADMIN));
        setAuthUser(adminUser);
        FeeStructureDTO structure = feeStructureService.createFeeStructure(req);
        feeStructureService.assignFeeToStudent(new AssignFeeRequest(studentB.getId(), structure.getId()));
        studentBInvoice = invoiceRepository.findByStudentId(studentB.getId()).get(0);
    }

    private void setAuthUser(User user) {
        SecurityUser su = new SecurityUser(user);
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(su, null, su.getAuthorities())
        );
    }

    @Test
    void studentA_canViewOwnSummary() {
        setAuthUser(studentAUser);
        StudentFinanceSummaryDTO summary = analyticsService.getStudentFinanceSummary(studentA.getId());
        assertNotNull(summary);
        assertEquals(studentA.getEnrollmentNo(), summary.getEnrollmentNo());
    }

    @Test
    void studentA_cannotViewStudentBSummary_IDOR_denied() {
        setAuthUser(studentAUser);
        assertThrows(AccessDeniedException.class, () -> analyticsService.getStudentFinanceSummary(studentB.getId()));
    }

    @Test
    void studentA_cannotPayStudentBInvoice_denied() {
        setAuthUser(studentAUser);
        RecordPaymentRequest req = new RecordPaymentRequest(
            studentBInvoice.getId(),
            new BigDecimal("1000.00"),
            PaymentMethod.UPI,
            "TXN-ATTACK-001"
        );
        assertThrows(AccessDeniedException.class, () -> paymentService.recordPayment(req));
    }
}

