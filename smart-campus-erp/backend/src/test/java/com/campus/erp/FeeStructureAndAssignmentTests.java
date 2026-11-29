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
class FeeStructureAndAssignmentTests {

    @Autowired private FeeStructureService feeStructureService;
    @Autowired private FeeStructureRepository feeStructureRepository;
    @Autowired private StudentFeeAssignmentRepository assignmentRepository;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private UserRepository userRepository;

    private AcademicTerm term;
    private Department dept;
    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        dept = departmentRepository.save(new Department("FIN_TEST", "Finance Test Dept", "Finance"));

        term = new AcademicTerm();
        term.setTermName("Fall 2026");
        term.setAcademicYear("2026-27");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 8, 1));
        term.setEndDate(LocalDate.of(2026, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        student1 = new Student();
        student1.setEnrollmentNo("FIN-STU-001");
        student1.setFirstName("Bob");
        student1.setLastName("Builder");
        student1.setEmail("bob.finance@test.edu");
        student1.setDepartment(dept);
        student1.setSemester(1);
        student1.setSection("A");
        student1.setStatus(Student.StudentStatus.ACTIVE);
        student1 = studentRepository.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("FIN-STU-002");
        student2.setFirstName("Alice");
        student2.setLastName("Wonder");
        student2.setEmail("alice.finance@test.edu");
        student2.setDepartment(dept);
        student2.setSemester(1);
        student2.setSection("A");
        student2.setStatus(Student.StudentStatus.ACTIVE);
        student2 = studentRepository.save(student2);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createFeeStructure_andAssignToStudent_createsInvoice() {
        CreateFeeStructureRequest req = new CreateFeeStructureRequest();
        req.setName("Fall Semester Tuition");
        req.setAcademicTermId(term.getId());
        req.setDepartmentId(dept.getId());
        req.setFeeType(FeeType.TUITION);
        req.setAmount(new BigDecimal("75000.00"));
        req.setDueDate(LocalDate.of(2026, 9, 30));
        req.setDescription("Tuition fee for CSE Dept");

        FeeStructureDTO created = feeStructureService.createFeeStructure(req);
        assertNotNull(created.getId());
        assertEquals(new BigDecimal("75000.00"), created.getAmount());

        // Assign to student1
        AssignFeeRequest assignReq = new AssignFeeRequest(student1.getId(), created.getId());
        StudentFeeAssignmentDTO assignment = feeStructureService.assignFeeToStudent(assignReq);

        assertNotNull(assignment.getId());
        assertEquals(new BigDecimal("75000.00"), assignment.getFinalAmount());
        assertEquals(InvoiceStatus.ISSUED, assignment.getStatus());

        // Verify Invoice Created
        List<Invoice> invoices = invoiceRepository.findByStudentId(student1.getId());
        assertEquals(1, invoices.size());
        Invoice inv = invoices.get(0);
        assertTrue(inv.getInvoiceNumber().startsWith("INV-"));
        assertEquals(0, new BigDecimal("75000.00").compareTo(inv.getAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(inv.getPaidAmount()));
        assertEquals(InvoiceStatus.ISSUED, inv.getStatus());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void bulkAssignFee_createsAssignmentsAndInvoicesForAllStudentsInDept() {
        CreateFeeStructureRequest req = new CreateFeeStructureRequest();
        req.setName("Lab Maintenance Fee");
        req.setAcademicTermId(term.getId());
        req.setDepartmentId(dept.getId());
        req.setFeeType(FeeType.LABORATORY);
        req.setAmount(new BigDecimal("5000.00"));
        req.setDueDate(LocalDate.of(2026, 10, 15));

        FeeStructureDTO structure = feeStructureService.createFeeStructure(req);

        BulkAssignFeeRequest bulkReq = new BulkAssignFeeRequest();
        bulkReq.setFeeStructureId(structure.getId());
        bulkReq.setDepartmentId(dept.getId());

        List<StudentFeeAssignmentDTO> results = feeStructureService.bulkAssignFee(bulkReq);
        assertEquals(2, results.size());

        List<Invoice> student1Invoices = invoiceRepository.findByStudentId(student1.getId());
        List<Invoice> student2Invoices = invoiceRepository.findByStudentId(student2.getId());
        assertEquals(1, student1Invoices.size());
        assertEquals(1, student2Invoices.size());
    }
}

