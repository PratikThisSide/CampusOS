package com.campus.erp.finance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScholarshipService {

    private static final Logger log = LoggerFactory.getLogger(ScholarshipService.class);

    private final ScholarshipRepository scholarshipRepository;
    private final FeeWaiverRepository feeWaiverRepository;
    private final StudentFeeAssignmentRepository assignmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final StudentRepository studentRepository;
    private final FinanceAuditLogRepository auditLogRepository;
    private final FeeCalculationService feeCalculationService;
    private final AuthorizationService authorizationService;

    public ScholarshipService(
        ScholarshipRepository scholarshipRepository,
        FeeWaiverRepository feeWaiverRepository,
        StudentFeeAssignmentRepository assignmentRepository,
        InvoiceRepository invoiceRepository,
        StudentRepository studentRepository,
        FinanceAuditLogRepository auditLogRepository,
        FeeCalculationService feeCalculationService,
        AuthorizationService authorizationService
    ) {
        this.scholarshipRepository = scholarshipRepository;
        this.feeWaiverRepository = feeWaiverRepository;
        this.assignmentRepository = assignmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.feeCalculationService = feeCalculationService;
        this.authorizationService = authorizationService;
    }

    public ScholarshipDTO grantScholarship(CreateScholarshipRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can grant scholarships");
        }

        Student student = studentRepository.findById(req.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (req.getAmount() == null && req.getPercentage() == null) {
            throw new ValidationException("Either scholarship amount or percentage must be specified");
        }

        User approver = authorizationService.getCurrentUserEntity();

        Scholarship scholarship = new Scholarship(
            student,
            req.getName(),
            req.getType(),
            req.getAmount(),
            req.getPercentage(),
            req.getValidFrom(),
            req.getValidUntil(),
            "ACTIVE",
            approver
        );
        Scholarship saved = scholarshipRepository.save(scholarship);

        // Apply scholarship to active tuition / academic fee assignments for student
        List<StudentFeeAssignment> assignments = assignmentRepository.findByStudentId(student.getId());
        for (StudentFeeAssignment asg : assignments) {
            if (asg.getStatus() == InvoiceStatus.PAID || asg.getStatus() == InvoiceStatus.CANCELLED) {
                continue;
            }
            if (asg.getFeeStructure().getFeeType() == FeeType.TUITION || asg.getFeeStructure().getFeeType() == FeeType.DEVELOPMENT) {
                BigDecimal discount = req.getAmount();
                if (discount == null && req.getPercentage() != null) {
                    discount = asg.getOriginalAmount().multiply(req.getPercentage())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                }
                if (discount != null) {
                    asg.setScholarshipAmount(asg.getScholarshipAmount().add(discount));
                    BigDecimal newFinal = feeCalculationService.calculateFinalAmount(
                        asg.getOriginalAmount(),
                        asg.getScholarshipAmount(),
                        asg.getWaiverAmount(),
                        asg.getLateFee()
                    );
                    asg.setFinalAmount(newFinal);
                    if (asg.getPaidAmount().compareTo(newFinal) >= 0) {
                        asg.setStatus(InvoiceStatus.PAID);
                    }
                    assignmentRepository.save(asg);

                    invoiceRepository.findByAssignmentId(asg.getId()).ifPresent(inv -> {
                        inv.setAmount(newFinal);
                        if (inv.getPaidAmount().compareTo(newFinal) >= 0) {
                            inv.setStatus(InvoiceStatus.PAID);
                        }
                        invoiceRepository.save(inv);
                    });
                }
            }
        }

        auditLogRepository.save(new FinanceAuditLog(
            approver,
            "SCHOLARSHIP",
            saved.getId(),
            "APPLY_SCHOLARSHIP",
            null,
            String.format("Granted %s to %s (Amt: %s, Pct: %s%%)", saved.getName(), student.getEnrollmentNo(), saved.getAmount(), saved.getPercentage()),
            "Scholarship awarded"
        ));

        log.info("Scholarship awarded: id={}, student={}, name={}", saved.getId(), student.getEnrollmentNo(), saved.getName());
        return ScholarshipDTO.fromEntity(saved);
    }

    public FeeWaiverDTO applyWaiver(ApplyWaiverRequest req) {
        if (!authorizationService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can apply fee waivers");
        }

        StudentFeeAssignment assignment = assignmentRepository.findById(req.getAssignmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Fee assignment not found"));

        if (assignment.getStatus() == InvoiceStatus.PAID || assignment.getStatus() == InvoiceStatus.CANCELLED) {
            throw new ValidationException("Cannot apply waiver to a " + assignment.getStatus() + " fee assignment");
        }

        BigDecimal outstanding = assignment.getOutstandingBalance();
        if (req.getAmount().compareTo(outstanding) > 0) {
            throw new ValidationException(String.format("Waiver amount (₹%s) exceeds assignment balance (₹%s)", req.getAmount(), outstanding));
        }

        User approver = authorizationService.getCurrentUserEntity();
        Student student = assignment.getStudent();

        FeeWaiver waiver = new FeeWaiver(
            assignment,
            student,
            req.getAmount(),
            req.getReason(),
            approver
        );
        FeeWaiver savedWaiver = feeWaiverRepository.save(waiver);

        // Adjust Assignment
        assignment.setWaiverAmount(assignment.getWaiverAmount().add(req.getAmount()));
        BigDecimal newFinal = feeCalculationService.calculateFinalAmount(
            assignment.getOriginalAmount(),
            assignment.getScholarshipAmount(),
            assignment.getWaiverAmount(),
            assignment.getLateFee()
        );
        assignment.setFinalAmount(newFinal);
        if (assignment.getPaidAmount().compareTo(newFinal) >= 0) {
            assignment.setStatus(InvoiceStatus.PAID);
        }
        assignmentRepository.save(assignment);

        // Adjust Invoice
        invoiceRepository.findByAssignmentId(assignment.getId()).ifPresent(inv -> {
            inv.setAmount(newFinal);
            if (inv.getPaidAmount().compareTo(newFinal) >= 0) {
                inv.setStatus(InvoiceStatus.PAID);
            }
            invoiceRepository.save(inv);
        });

        auditLogRepository.save(new FinanceAuditLog(
            approver,
            "WAIVER",
            savedWaiver.getId(),
            "WAIVE",
            null,
            String.format("Waived ₹%s for %s on %s. Reason: %s", req.getAmount(), student.getEnrollmentNo(), assignment.getFeeStructure().getName(), req.getReason()),
            req.getReason()
        ));

        log.info("Waiver applied: id={}, student={}, amount={}", savedWaiver.getId(), student.getEnrollmentNo(), req.getAmount());
        return FeeWaiverDTO.fromEntity(savedWaiver);
    }

    @Transactional(readOnly = true)
    public List<ScholarshipDTO> getStudentScholarships(UUID studentId) {
        authorizationService.checkStudentAccess(studentId);
        return scholarshipRepository.findByStudentId(studentId).stream()
            .map(ScholarshipDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeeWaiverDTO> getStudentWaivers(UUID studentId) {
        authorizationService.checkStudentAccess(studentId);
        return feeWaiverRepository.findByStudentId(studentId).stream()
            .map(FeeWaiverDTO::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ScholarshipDTO> listScholarships(String status) {
        if (status != null && !status.isBlank()) {
            return scholarshipRepository.findByStatus(status).stream().map(ScholarshipDTO::fromEntity).collect(Collectors.toList());
        }
        return scholarshipRepository.findAll().stream().map(ScholarshipDTO::fromEntity).collect(Collectors.toList());
    }
}
