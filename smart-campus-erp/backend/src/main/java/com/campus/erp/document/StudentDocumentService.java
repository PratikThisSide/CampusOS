package com.campus.erp.document;

import com.campus.erp.auth.User;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.UserRole;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentDocumentService {

    private static final String HEX = "0123456789ABCDEF";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StudentDocumentRepository documentRepository;
    private final DocumentAuditLogRepository auditLogRepository;
    private final StudentRepository studentRepository;
    private final StudentDocumentStorageService storageService;
    private final DocumentCompletenessService completenessService;
    private final AcademicScopeService academicScopeService;

    public StudentDocumentService(StudentDocumentRepository documentRepository,
                                  DocumentAuditLogRepository auditLogRepository,
                                  StudentRepository studentRepository,
                                  StudentDocumentStorageService storageService,
                                  DocumentCompletenessService completenessService,
                                  AcademicScopeService academicScopeService) {
        this.documentRepository = documentRepository;
        this.auditLogRepository = auditLogRepository;
        this.studentRepository = studentRepository;
        this.storageService = storageService;
        this.completenessService = completenessService;
        this.academicScopeService = academicScopeService;
    }

    public List<StudentDocumentDTO> getMyDocuments(User user) {
        requireRole(user, UserRole.STUDENT);
        Student student = resolveStudent(user, null);
        return documentRepository.findByStudentId(student.getId()).stream()
                .map(StudentDocumentDTO::new)
                .toList();
    }

    public DocumentCompletenessDTO getMyCompleteness(User user) {
        requireRole(user, UserRole.STUDENT);
        Student student = resolveStudent(user, null);
        return completenessService.calculateCompleteness(student);
    }

    public StudentDocumentDTO getDocumentById(UUID id, User user) {
        StudentDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));

        verifyAccess(doc, user);
        return new StudentDocumentDTO(doc);
    }

    public Resource downloadDocument(UUID id, User user) {
        StudentDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));

        verifyAccess(doc, user);

        return storageService.loadAsResource(
                doc.getFilePath(),
                doc.getStudent(),
                doc.getDocumentType(),
                doc.getDocumentNumber(),
                doc.getVerificationCode()
        );
    }

    public StudentDocumentDTO requestDocument(RequestDocumentRequest req, User user) {
        Student student = resolveStudent(user, req.getStudentId());
        academicScopeService.checkStudentAccess(student.getId());

        String docNumber = generateDocumentNumber(req.getDocumentType(), student.getEnrollmentNo());
        String verCode = generateVerificationCode();

        String title = req.getTitle() != null && !req.getTitle().isBlank()
                ? req.getTitle()
                : req.getDocumentType().getDisplayName();

        StudentDocument doc = new StudentDocument(
                student,
                req.getDocumentType(),
                docNumber,
                title,
                req.getDescription() != null ? req.getDescription() : req.getPurpose(),
                "pending_" + docNumber + ".pdf",
                "pending",
                "application/pdf",
                0L,
                "2025-2026",
                student.getSemester(),
                null,
                DocumentStatus.REQUESTED,
                verCode,
                user.getUsername()
        );

        StudentDocument saved = documentRepository.save(doc);
        logAudit(saved, student, user, "REQUESTED", null, "REQUESTED", "Student requested " + req.getDocumentType().getDisplayName());

        return new StudentDocumentDTO(saved);
    }

    public StudentDocumentDTO uploadDocument(UUID studentId, DocumentType type, String title, String description,
                                            Integer semester, String academicYear, MultipartFile file, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        academicScopeService.checkStudentAccess(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        StudentDocumentStorageService.StoredFile stored = storageService.storeUploadedFile(file, student.getId());

        String docNumber = generateDocumentNumber(type, student.getEnrollmentNo());
        String verCode = generateVerificationCode();

        String docTitle = title != null && !title.isBlank() ? title : type.getDisplayName();

        StudentDocument doc = new StudentDocument(
                student,
                type,
                docNumber,
                docTitle,
                description,
                stored.fileName(),
                stored.filePath(),
                stored.mimeType(),
                stored.fileSize(),
                academicYear != null ? academicYear : "2025-2026",
                semester != null ? semester : student.getSemester(),
                LocalDate.now(),
                DocumentStatus.ISSUED,
                verCode,
                actor != null ? actor.getUsername() : "system"
        );
        doc.setVerifiedAt(Instant.now());

        StudentDocument saved = documentRepository.save(doc);
        logAudit(saved, student, actor, "UPLOADED", null, "ISSUED", "Uploaded by " + (actor != null ? actor.getUsername() : "system"));

        return new StudentDocumentDTO(saved);
    }

    public StudentDocumentDTO approveDocument(UUID id, String notes, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        StudentDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        verifyStaffAccess(doc, actor);

        if (!doc.getStatus().canTransitionTo(DocumentStatus.ISSUED)) {
            throw new ValidationException("Cannot approve document currently in status " + doc.getStatus());
        }

        String oldStatus = doc.getStatus().name();
        doc.setStatus(DocumentStatus.ISSUED);
        doc.setApprovedBy(actor.getUsername());
        doc.setApprovedAt(Instant.now());
        doc.setIssueDate(LocalDate.now());
        doc.setVerifiedAt(Instant.now());

        // Generate synthetic PDF file for requested document
        StudentDocumentStorageService.StoredFile stored = storageService.storeSyntheticPdf(
                doc.getStudent(), doc.getDocumentType(), doc.getDocumentNumber(), doc.getVerificationCode()
        );
        doc.setFileName(stored.fileName());
        doc.setFilePath(stored.filePath());
        doc.setFileSize(stored.fileSize());

        StudentDocument saved = documentRepository.save(doc);
        logAudit(saved, doc.getStudent(), actor, "APPROVED", oldStatus, "ISSUED", notes);

        return new StudentDocumentDTO(saved);
    }

    public StudentDocumentDTO rejectDocument(UUID id, String reason, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        StudentDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        verifyStaffAccess(doc, actor);

        if (!doc.getStatus().canTransitionTo(DocumentStatus.REJECTED)) {
            throw new ValidationException("Cannot reject document currently in status " + doc.getStatus());
        }

        String oldStatus = doc.getStatus().name();
        doc.setStatus(DocumentStatus.REJECTED);
        doc.setRejectionReason(reason);

        StudentDocument saved = documentRepository.save(doc);
        logAudit(saved, doc.getStudent(), actor, "REJECTED", oldStatus, "REJECTED", reason);

        return new StudentDocumentDTO(saved);
    }

    public StudentDocumentDTO revokeDocument(UUID id, String reason, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        StudentDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        verifyStaffAccess(doc, actor);

        if (!doc.getStatus().canTransitionTo(DocumentStatus.REVOKED)) {
            throw new ValidationException("Cannot revoke document currently in status " + doc.getStatus());
        }

        String oldStatus = doc.getStatus().name();
        doc.setStatus(DocumentStatus.REVOKED);
        doc.setRevokedAt(Instant.now());
        doc.setRejectionReason(reason);

        StudentDocument saved = documentRepository.save(doc);
        logAudit(saved, doc.getStudent(), actor, "REVOKED", oldStatus, "REVOKED", reason);

        return new StudentDocumentDTO(saved);
    }

    public List<StudentDocumentDTO> getStudentDocuments(UUID studentId, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY, UserRole.HOD);
        academicScopeService.checkStudentAccess(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        return documentRepository.findByStudentId(student.getId()).stream()
                .map(StudentDocumentDTO::new)
                .toList();
    }

    public DocumentCompletenessDTO getStudentCompleteness(UUID studentId, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY, UserRole.HOD);
        academicScopeService.checkStudentAccess(studentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        return completenessService.calculateCompleteness(student);
    }

    public Page<StudentDocumentDTO> getPendingRequests(Pageable pageable, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        Set<UUID> accessibleStudentIds = getStaffStudentScope(actor);
        Page<StudentDocument> documents = accessibleStudentIds == null
                ? documentRepository.findByStatus(DocumentStatus.REQUESTED, pageable)
                : accessibleStudentIds.isEmpty()
                    ? Page.empty(pageable)
                    : documentRepository.findByStatusAndStudentIdIn(DocumentStatus.REQUESTED, accessibleStudentIds, pageable);
        return documents
                .map(StudentDocumentDTO::new);
    }

    public Page<StudentDocumentDTO> searchDocuments(DocumentStatus status, DocumentType docType, String query, Pageable pageable, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY, UserRole.HOD);
        Set<UUID> accessibleStudentIds = getStaffStudentScope(actor);
        Page<StudentDocument> documents = accessibleStudentIds == null
                ? documentRepository.searchDocuments(status, docType, query, pageable)
                : accessibleStudentIds.isEmpty()
                    ? Page.empty(pageable)
                    : documentRepository.searchDocumentsWithinStudentScope(status, docType, query, accessibleStudentIds, pageable);
        return documents
                .map(StudentDocumentDTO::new);
    }

    public DocumentDashboardDTO getDocumentDashboard(User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL);
        DocumentDashboardDTO dto = new DocumentDashboardDTO();
        List<Student> students = studentRepository.findAll();
        dto.setTotalStudents(students.size());
        dto.setTotalDocuments(documentRepository.count());
        dto.setPendingRequestsCount(documentRepository.countByStatus(DocumentStatus.REQUESTED));
        dto.setIssuedCount(documentRepository.countByStatus(DocumentStatus.ISSUED));
        dto.setRevokedCount(documentRepository.countByStatus(DocumentStatus.REVOKED));

        long completeCount = 0;
        double sumPct = 0.0;
        for (Student s : students) {
            DocumentCompletenessDTO c = completenessService.calculateCompleteness(s);
            if ("COMPLETE".equals(c.getProfileStatus())) {
                completeCount++;
            }
            sumPct += c.getCompletionPercentage();
        }

        dto.setFullyCompleteStudents(completeCount);
        dto.setIncompleteStudents(Math.max(0, students.size() - completeCount));
        dto.setOverallCompletionPercentage(students.size() > 0 ? Math.round((sumPct / students.size()) * 10.0) / 10.0 : 0.0);

        List<StudentDocument> all = documentRepository.findAll();
        Map<String, Long> typeCounts = all.stream()
                .collect(Collectors.groupingBy(d -> d.getDocumentType().name(), Collectors.counting()));
        dto.setDocumentTypeCounts(typeCounts);

        List<StudentDocumentDTO> recent = all.stream()
                .sorted(Comparator.comparing(StudentDocument::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .map(StudentDocumentDTO::new)
                .toList();
        dto.setRecentDocuments(recent);

        return dto;
    }

    public VerifyDocumentResponse verifyDocument(String verificationCode) {
        if (verificationCode == null || verificationCode.trim().isEmpty()) {
            return new VerifyDocumentResponse(false, null, null, null, null, null, null, null, "Invalid or missing verification code.");
        }

        Optional<StudentDocument> opt = documentRepository.findByVerificationCode(verificationCode.trim());
        if (opt.isEmpty()) {
            return new VerifyDocumentResponse(false, null, null, null, null, null, null, verificationCode, "No document found matching this verification code.");
        }

        StudentDocument doc = opt.get();
        if (doc.getStatus() == DocumentStatus.REVOKED) {
            return new VerifyDocumentResponse(false, doc.getDocumentType(), doc.getDocumentNumber(), doc.getTitle(),
                    doc.getIssueDate(), DocumentStatus.REVOKED, maskName(doc.getStudent().getFullName()),
                    doc.getVerificationCode(), "This document has been REVOKED by the University.");
        }

        if (doc.getStatus() == DocumentStatus.REJECTED) {
            return new VerifyDocumentResponse(false, doc.getDocumentType(), doc.getDocumentNumber(), doc.getTitle(),
                    doc.getIssueDate(), DocumentStatus.REJECTED, maskName(doc.getStudent().getFullName()),
                    doc.getVerificationCode(), "This document request was rejected.");
        }

        boolean valid = (doc.getStatus() == DocumentStatus.ISSUED || doc.getStatus() == DocumentStatus.APPROVED);
        return new VerifyDocumentResponse(
                valid,
                doc.getDocumentType(),
                doc.getDocumentNumber(),
                doc.getTitle(),
                doc.getIssueDate(),
                doc.getStatus(),
                maskName(doc.getStudent().getFullName()),
                doc.getVerificationCode(),
                valid ? "Official document verified authentic on CampusOS Ledger." : "Document status is " + doc.getStatus()
        );
    }

    private void verifyAccess(StudentDocument doc, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required");
        }
        if (user.getRole() == UserRole.STUDENT) {
            if (user.getStudentId() == null || !user.getStudentId().equals(doc.getStudent().getId())) {
                throw new AccessDeniedException("Access denied: You can only view your own documents.");
            }
            return;
        }
        requireRole(user, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY, UserRole.HOD);
        academicScopeService.checkStudentAccess(doc.getStudent().getId());
    }

    private Student resolveStudent(User user, UUID requestedStudentId) {
        if (user == null) throw new AccessDeniedException("Authentication required");
        if (user.getRole() == UserRole.STUDENT) {
            if (user.getStudentId() != null) {
                if (requestedStudentId != null && !requestedStudentId.equals(user.getStudentId())) {
                    throw new AccessDeniedException("Access denied: Students can only request documents for their own record");
                }
                return studentRepository.findById(user.getStudentId())
                        .orElseThrow(() -> new AccessDeniedException("Student record not linked"));
            }
            throw new AccessDeniedException("Student record not linked to active session");
        }
        requireRole(user, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY, UserRole.HOD);
        if (requestedStudentId != null) {
            return studentRepository.findById(requestedStudentId)
                    .orElseThrow(() -> new AccessDeniedException("Specified student not found"));
        }
        throw new AccessDeniedException("Student ID parameter required for administrative request");
    }

    private Set<UUID> getStaffStudentScope(User actor) {
        if (actor.getRole() == UserRole.ADMIN || actor.getRole() == UserRole.PRINCIPAL) return null;
        Set<UUID> accessibleIds = academicScopeService.getAccessibleStudentIds();
        if (accessibleIds == null) {
            throw new AccessDeniedException("Access denied: unable to verify the caller's document scope");
        }
        return accessibleIds;
    }

    private void verifyStaffAccess(StudentDocument doc, User actor) {
        requireRole(actor, UserRole.ADMIN, UserRole.PRINCIPAL, UserRole.FACULTY);
        academicScopeService.checkStudentAccess(doc.getStudent().getId());
    }

    private void requireRole(User user, UserRole... allowedRoles) {
        if (user == null || user.getRole() == null
                || Arrays.stream(allowedRoles).noneMatch(role -> role == user.getRole())) {
            throw new AccessDeniedException("Access denied: role is not permitted for this document operation");
        }
    }

    private String generateDocumentNumber(DocumentType type, String enrollmentNo) {
        String prefix = switch (type) {
            case CLASS_10_MARKSHEET -> "DOC-10TH";
            case CLASS_12_MARKSHEET -> "DOC-12TH";
            case BONAFIDE -> "DOC-BON";
            case ID_CARD -> "DOC-IDC";
            case TRANSCRIPT -> "DOC-TRA";
            case FEE_RECEIPT -> "DOC-FEE";
            case NO_DUES -> "DOC-NOD";
            default -> "DOC-SEM" + (type.getSemester() > 0 ? type.getSemester() : "GEN");
        };
        int rand = 1000 + RANDOM.nextInt(9000);
        return prefix + "-" + enrollmentNo.replace("-", "") + "-" + rand;
    }

    private String generateVerificationCode() {
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(HEX.charAt(RANDOM.nextInt(HEX.length())));
        }
        return "VER-" + sb.toString();
    }

    private String maskName(String name) {
        if (name == null || name.length() <= 2) return "***";
        String[] parts = name.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.length() > 2) {
                sb.append(p.charAt(0)).append("***").append(p.charAt(p.length() - 1));
            } else {
                sb.append(p.charAt(0)).append("*");
            }
            if (i < parts.length - 1) sb.append(" ");
        }
        return sb.toString();
    }

    private void logAudit(StudentDocument doc, Student student, User actor, String action, String oldStatus, String newStatus, String notes) {
        auditLogRepository.save(new DocumentAuditLog(
                doc,
                student,
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                action,
                oldStatus,
                newStatus,
                notes
        ));
    }
}
