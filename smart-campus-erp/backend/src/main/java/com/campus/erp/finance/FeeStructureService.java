package com.campus.erp.finance;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Transactional
public class FeeStructureService {

    private static final Logger log = LoggerFactory.getLogger(FeeStructureService.class);
    private static final AtomicLong INVOICE_SEQ = new AtomicLong(System.currentTimeMillis() % 1000000);

    private final FeeStructureRepository feeStructureRepository;
    private final StudentFeeAssignmentRepository assignmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final AcademicTermRepository academicTermRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final FinanceAuditLogRepository auditLogRepository;
    private final FeeCalculationService feeCalculationService;
    private final AuthorizationService authorizationService;

    public FeeStructureService(
        FeeStructureRepository feeStructureRepository,
        StudentFeeAssignmentRepository assignmentRepository,
        InvoiceRepository invoiceRepository,
        AcademicTermRepository academicTermRepository,
        DepartmentRepository departmentRepository,
        StudentRepository studentRepository,
        FinanceAuditLogRepository auditLogRepository,
        FeeCalculationService feeCalculationService,
        AuthorizationService authorizationService
    ) {
        this.feeStructureRepository = feeStructureRepository;
        this.assignmentRepository = assignmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.academicTermRepository = academicTermRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.feeCalculationService = feeCalculationService;
        this.authorizationService = authorizationService;
    }

    public FeeStructureDTO createFeeStructure(CreateFeeStructureRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can create fee structures");
        }

        AcademicTerm term = academicTermRepository.findById(req.getAcademicTermId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic term not found"));

        Department dept = null;
        if (req.getDepartmentId() != null) {
            dept = departmentRepository.findById(req.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        }

        FeeStructure fs = new FeeStructure(
            req.getName(),
            term,
            dept,
            req.getFeeType(),
            req.getAmount(),
            req.getDueDate(),
            req.getDescription(),
            req.getActive() != null ? req.getActive() : true
        );

        FeeStructure saved = feeStructureRepository.save(fs);

        User currentUser = authorizationService.getCurrentUserEntity();
        auditLogRepository.save(new FinanceAuditLog(
            currentUser,
            "FEE_STRUCTURE",
            saved.getId(),
            "CREATE",
            null,
            "Created " + saved.getName() + " amount: " + saved.getAmount(),
            "Fee structure initialized"
        ));

        log.info("Fee structure created: id={}, name={}, amount={}", saved.getId(), saved.getName(), saved.getAmount());
        return FeeStructureDTO.fromEntity(saved);
    }

    public FeeStructureDTO updateFeeStructure(UUID id, CreateFeeStructureRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can update fee structures");
        }

        FeeStructure fs = feeStructureRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        AcademicTerm term = academicTermRepository.findById(req.getAcademicTermId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic term not found"));

        Department dept = null;
        if (req.getDepartmentId() != null) {
            dept = departmentRepository.findById(req.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        }

        String oldVal = fs.getName() + " (Amount: " + fs.getAmount() + ")";

        fs.setName(req.getName());
        fs.setAcademicTerm(term);
        fs.setDepartment(dept);
        fs.setFeeType(req.getFeeType());
        fs.setAmount(req.getAmount());
        fs.setDueDate(req.getDueDate());
        fs.setDescription(req.getDescription());
        if (req.getActive() != null) fs.setActive(req.getActive());

        FeeStructure updated = feeStructureRepository.save(fs);

        User currentUser = authorizationService.getCurrentUserEntity();
        auditLogRepository.save(new FinanceAuditLog(
            currentUser,
            "FEE_STRUCTURE",
            updated.getId(),
            "UPDATE",
            oldVal,
            updated.getName() + " (Amount: " + updated.getAmount() + ")",
            "Fee structure updated"
        ));

        return FeeStructureDTO.fromEntity(updated);
    }

    public void deleteFeeStructure(UUID id) {
        if (!authorizationService.isAdminOrPrincipal()) {
            throw new org.springframework.security.access.AccessDeniedException("Only Admin can delete fee structures");
        }
        FeeStructure fs = feeStructureRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));
        feeStructureRepository.delete(fs);
    }

    @Transactional(readOnly = true)
    public FeeStructureDTO getFeeStructure(UUID id) {
        FeeStructure fs = feeStructureRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));
        return FeeStructureDTO.fromEntity(fs);
    }

    @Transactional(readOnly = true)
    public Page<FeeStructureDTO> listFeeStructures(UUID termId, UUID deptId, FeeType feeType, Boolean active, Pageable pageable) {
        return feeStructureRepository.findFiltered(termId, deptId, feeType, active, pageable)
            .map(FeeStructureDTO::fromEntity);
    }

    /**
     * Assign fee structure to a single student and create corresponding invoice.
     */
    public StudentFeeAssignmentDTO assignFeeToStudent(AssignFeeRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can assign fees");
        }

        Student student = studentRepository.findById(req.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        FeeStructure structure = feeStructureRepository.findById(req.getFeeStructureId())
            .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        if (assignmentRepository.findByStudentIdAndFeeStructureId(student.getId(), structure.getId()).isPresent()) {
            throw new ValidationException("Fee structure already assigned to this student");
        }

        BigDecimal originalAmount = req.getCustomOriginalAmount() != null ? req.getCustomOriginalAmount() : structure.getAmount();
        LocalDate dueDate = req.getCustomDueDate() != null ? req.getCustomDueDate() : structure.getDueDate();
        BigDecimal finalAmount = feeCalculationService.calculateFinalAmount(originalAmount, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);

        StudentFeeAssignment assignment = new StudentFeeAssignment(
            student,
            structure,
            originalAmount,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            finalAmount,
            BigDecimal.ZERO,
            InvoiceStatus.ISSUED,
            dueDate
        );

        StudentFeeAssignment savedAsg = assignmentRepository.save(assignment);

        // Generate Invoice
        String invNumber = generateInvoiceNumber();
        Invoice invoice = new Invoice(
            invNumber,
            student,
            savedAsg,
            finalAmount,
            BigDecimal.ZERO,
            dueDate,
            InvoiceStatus.ISSUED,
            null,
            "Initial invoice for " + structure.getName()
        );
        invoiceRepository.save(invoice);

        User currentUser = authorizationService.getCurrentUserEntity();
        auditLogRepository.save(new FinanceAuditLog(
            currentUser,
            "FEE_ASSIGNMENT",
            savedAsg.getId(),
            "ASSIGN",
            null,
            "Assigned " + structure.getName() + " to " + student.getEnrollmentNo() + " (Inv: " + invNumber + ")",
            "Individual fee assignment"
        ));

        log.info("Assigned fee: student={}, structure={}, invoice={}", student.getEnrollmentNo(), structure.getName(), invNumber);
        return StudentFeeAssignmentDTO.fromEntity(savedAsg);
    }

    /**
     * Bulk assign fee structure to students matching filters (department, semester, or explicit IDs) and generate invoices.
     */
    public List<StudentFeeAssignmentDTO> bulkAssignFee(BulkAssignFeeRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can perform bulk fee assignment");
        }

        FeeStructure structure = feeStructureRepository.findById(req.getFeeStructureId())
            .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found"));

        List<Student> targetStudents;
        if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
            targetStudents = studentRepository.findAllById(req.getStudentIds());
        } else if (req.getDepartmentId() != null && req.getSemester() != null) {
            targetStudents = studentRepository.findByDepartmentIdAndSemester(req.getDepartmentId(), req.getSemester());
        } else if (req.getDepartmentId() != null) {
            targetStudents = studentRepository.findByDepartmentId(req.getDepartmentId());
        } else if (req.getSemester() != null) {
            targetStudents = studentRepository.findBySemester(req.getSemester());
        } else {
            targetStudents = studentRepository.findAll();
        }

        List<StudentFeeAssignmentDTO> createdList = new ArrayList<>();
        LocalDate dueDate = req.getCustomDueDate() != null ? req.getCustomDueDate() : structure.getDueDate();
        BigDecimal originalAmount = structure.getAmount();

        for (Student s : targetStudents) {
            if (assignmentRepository.findByStudentIdAndFeeStructureId(s.getId(), structure.getId()).isPresent()) {
                continue; // Skip if already assigned
            }

            BigDecimal finalAmount = feeCalculationService.calculateFinalAmount(originalAmount, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
            StudentFeeAssignment assignment = new StudentFeeAssignment(
                s,
                structure,
                originalAmount,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                finalAmount,
                BigDecimal.ZERO,
                InvoiceStatus.ISSUED,
                dueDate
            );
            StudentFeeAssignment savedAsg = assignmentRepository.save(assignment);

            String invNumber = generateInvoiceNumber();
            Invoice invoice = new Invoice(
                invNumber,
                s,
                savedAsg,
                finalAmount,
                BigDecimal.ZERO,
                dueDate,
                InvoiceStatus.ISSUED,
                null,
                "Bulk fee invoice for " + structure.getName()
            );
            invoiceRepository.save(invoice);

            createdList.add(StudentFeeAssignmentDTO.fromEntity(savedAsg));
        }

        User currentUser = authorizationService.getCurrentUserEntity();
        auditLogRepository.save(new FinanceAuditLog(
            currentUser,
            "FEE_STRUCTURE",
            structure.getId(),
            "BULK_ASSIGN",
            null,
            "Bulk assigned to " + createdList.size() + " students",
            "Batch student assignment"
        ));

        log.info("Bulk fee assignment completed: structure={}, totalCreated={}", structure.getName(), createdList.size());
        return createdList;
    }

    private String generateInvoiceNumber() {
        long seq = INVOICE_SEQ.incrementAndGet();
        return String.format("INV-%d-%06d", Year.now().getValue(), seq % 1000000);
    }
}
