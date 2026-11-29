package com.campus.erp;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRole;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.document.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentDocumentServiceTests {

    @Mock
    private StudentDocumentRepository documentRepository;
    @Mock
    private DocumentAuditLogRepository auditLogRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentDocumentStorageService storageService;
    @Mock
    private DocumentCompletenessService completenessService;
    @Mock
    private AcademicScopeService academicScopeService;

    @InjectMocks
    private StudentDocumentService documentService;

    private Student student;
    private User studentUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("STU-0001");
        student.setFirstName("Aarav");
        student.setLastName("Sharma");
        student.setSemester(6);

        studentUser = new User("student1", "student1@campus.edu", "hash", UserRole.STUDENT);
        studentUser.setId(UUID.randomUUID());
        studentUser.setStudentId(student.getId());

        adminUser = new User("admin", "admin@campus.edu", "hash", UserRole.ADMIN);
        adminUser.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Student requests Bonafide Certificate successfully")
    void testRequestDocument() {
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));
        when(documentRepository.save(any(StudentDocument.class))).thenAnswer(i -> {
            StudentDocument doc = i.getArgument(0);
            doc.setId(UUID.randomUUID());
            return doc;
        });

        RequestDocumentRequest req = new RequestDocumentRequest();
        req.setDocumentType(DocumentType.BONAFIDE);
        req.setTitle("Bonafide for Passport Application");
        req.setPurpose("Passport verification");

        StudentDocumentDTO res = documentService.requestDocument(req, studentUser);

        assertNotNull(res);
        assertEquals(DocumentType.BONAFIDE, res.getDocumentType());
        assertEquals(DocumentStatus.REQUESTED, res.getStatus());
        verify(documentRepository, times(1)).save(any(StudentDocument.class));
        verify(auditLogRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Admin approves requested document and transitions status to ISSUED")
    void testApproveDocument() {
        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setDocumentType(DocumentType.BONAFIDE);
        doc.setStatus(DocumentStatus.REQUESTED);
        doc.setDocumentNumber("DOC-BON-STU0001-1001");
        doc.setVerificationCode("VER-ABC123XYZ");

        when(documentRepository.findById(doc.getId())).thenReturn(Optional.of(doc));
        when(storageService.storeSyntheticPdf(any(), any(), any(), any()))
                .thenReturn(new StudentDocumentStorageService.StoredFile("bonafide.pdf", "data/documents/bonafide.pdf", "application/pdf", 1024L));
        when(documentRepository.save(any(StudentDocument.class))).thenAnswer(i -> i.getArgument(0));

        StudentDocumentDTO res = documentService.approveDocument(doc.getId(), "Verified and stamped", adminUser);

        assertNotNull(res);
        assertEquals(DocumentStatus.ISSUED, res.getStatus());
        assertNotNull(res.getApprovedAt());
        assertEquals("admin", res.getApprovedBy());
    }

    @Test
    @DisplayName("Revoke issued document transitions status to REVOKED")
    void testRevokeDocument() {
        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setDocumentType(DocumentType.BONAFIDE);
        doc.setStatus(DocumentStatus.ISSUED);

        when(documentRepository.findById(doc.getId())).thenReturn(Optional.of(doc));
        when(documentRepository.save(any(StudentDocument.class))).thenAnswer(i -> i.getArgument(0));

        StudentDocumentDTO res = documentService.revokeDocument(doc.getId(), "Student transferred to other college", adminUser);

        assertNotNull(res);
        assertEquals(DocumentStatus.REVOKED, res.getStatus());
        assertEquals("Student transferred to other college", res.getRejectionReason());
    }

    @Test
    @DisplayName("Invalid state transition throws ValidationException")
    void testInvalidTransitionThrowsException() {
        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setStatus(DocumentStatus.REVOKED); // Terminal state

        when(documentRepository.findById(doc.getId())).thenReturn(Optional.of(doc));

        assertThrows(ValidationException.class, () ->
                documentService.approveDocument(doc.getId(), "Try approve", adminUser));
    }
}

