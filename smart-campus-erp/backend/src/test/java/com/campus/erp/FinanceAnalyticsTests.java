package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FinanceAnalyticsTests {

    @Autowired private FinanceAnalyticsService analyticsService;
    @Autowired private FeeStructureService feeStructureService;
    @Autowired private PaymentService paymentService;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;

    private Department dept;
    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        dept = departmentRepository.save(new Department("ANA_FIN", "Analytics Dept", "Ana"));

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-27");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        student1 = new Student();
        student1.setEnrollmentNo("ANA-STU-001");
        student1.setFirstName("Dan");
        student1.setLastName("Data");
        student1.setEmail("dan.data@test.edu");
        student1.setDepartment(dept);
        student1.setSemester(1);
        student1.setSection("A");
        student1.setStatus(Student.StudentStatus.ACTIVE);
        student1 = studentRepository.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("ANA-STU-002");
        student2.setFirstName("Eva");
        student2.setLastName("Echo");
        student2.setEmail("eva.echo@test.edu");
        student2.setDepartment(dept);
        student2.setSemester(1);
        student2.setSection("A");
        student2.setStatus(Student.StudentStatus.ACTIVE);
        student2 = studentRepository.save(student2);

        // Create tuition structure
        CreateFeeStructureRequest req = new CreateFeeStructureRequest();
        req.setName("Semester Tuition");
        req.setAcademicTermId(term.getId());
        req.setDepartmentId(dept.getId());
        req.setFeeType(FeeType.TUITION);
        req.setAmount(new BigDecimal("50000.00"));
        req.setDueDate(LocalDate.now().minusDays(5)); // overdue

        FeeStructureDTO structure = feeStructureService.createFeeStructure(req);
        feeStructureService.assignFeeToStudent(new AssignFeeRequest(student1.getId(), structure.getId()));
        feeStructureService.assignFeeToStudent(new AssignFeeRequest(student2.getId(), structure.getId()));

        Invoice inv1 = invoiceRepository.findByStudentId(student1.getId()).get(0);
        paymentService.recordPayment(new RecordPaymentRequest(inv1.getId(), new BigDecimal("50000.00"), PaymentMethod.UPI, "TXN-ANA-01"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void getFinanceDashboard_aggregations() {
        FinanceDashboardDTO dashboard = analyticsService.getFinanceDashboard(dept.getId());
        assertNotNull(dashboard);
        assertTrue(dashboard.getTotalBilled().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(dashboard.getTotalCollected().compareTo(BigDecimal.ZERO) > 0);
        assertNotNull(dashboard.getCollectionRate());
        assertFalse(dashboard.getMonthlyTrend().isEmpty());
        assertFalse(dashboard.getCategoryBreakdown().isEmpty());
        assertFalse(dashboard.getDepartmentCollections().isEmpty());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void getOverdueStudents_identifiesUnpaidOverdue() {
        List<OverdueStudentDTO> overdueList = analyticsService.getOverdueStudents(dept.getId(), BigDecimal.ZERO);
        assertFalse(overdueList.isEmpty());
        OverdueStudentDTO overdue = overdueList.get(0);
        assertEquals(student2.getEnrollmentNo(), overdue.getEnrollmentNo());
        assertEquals(new BigDecimal("50000.00"), overdue.getOverdueAmount());
    }
}

