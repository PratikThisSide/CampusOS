package com.campus.erp;

import com.campus.erp.document.*;
import com.campus.erp.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicDocumentVerificationTests {

    @Mock
    private StudentDocumentRepository documentRepository;

    @InjectMocks
    private StudentDocumentService documentService;

    private Student student;
    private StudentDocument validDoc;
    private StudentDocument revokedDoc;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("STU-0001");
        student.setFirstName("Aarav");
        student.setLastName("Sharma");

        validDoc = new StudentDocument();
        validDoc.setId(UUID.randomUUID());
        validDoc.setStudent(student);
        validDoc.setDocumentType(DocumentType.BONAFIDE);
        validDoc.setDocumentNumber("DOC-BON-STU0001-1001");
        validDoc.setTitle("Bonafide Certificate");
        validDoc.setIssueDate(LocalDate.of(2025, 10, 1));
        validDoc.setStatus(DocumentStatus.ISSUED);
        validDoc.setVerificationCode("VER-VALID-CODE-123");

        revokedDoc = new StudentDocument();
        revokedDoc.setId(UUID.randomUUID());
        revokedDoc.setStudent(student);
        revokedDoc.setDocumentType(DocumentType.TRANSCRIPT);
        revokedDoc.setDocumentNumber("DOC-TRA-STU0001-2002");
        revokedDoc.setTitle("Transcript");
        revokedDoc.setIssueDate(LocalDate.of(2024, 5, 20));
        revokedDoc.setStatus(DocumentStatus.REVOKED);
        revokedDoc.setVerificationCode("VER-REVOKED-CODE-456");
    }

    @Test
    @DisplayName("Valid verification code returns valid=true with masked student name")
    void testVerifyValidDocument() {
        when(documentRepository.findByVerificationCode("VER-VALID-CODE-123")).thenReturn(Optional.of(validDoc));

        VerifyDocumentResponse res = documentService.verifyDocument("VER-VALID-CODE-123");

        assertTrue(res.isValid());
        assertEquals("DOC-BON-STU0001-1001", res.getDocumentNumber());
        assertEquals(DocumentType.BONAFIDE, res.getDocumentType());
        assertEquals("CampusOS University of Technology", res.getInstitution());
        assertEquals("A***v S***a", res.getStudentNameMasked()); // Masked PII
    }

    @Test
    @DisplayName("Revoked document returns valid=false and REVOKED status")
    void testVerifyRevokedDocument() {
        when(documentRepository.findByVerificationCode("VER-REVOKED-CODE-456")).thenReturn(Optional.of(revokedDoc));

        VerifyDocumentResponse res = documentService.verifyDocument("VER-REVOKED-CODE-456");

        assertFalse(res.isValid());
        assertEquals(DocumentStatus.REVOKED, res.getStatus());
        assertTrue(res.getMessage().contains("REVOKED"));
    }

    @Test
    @DisplayName("Non-existent code returns valid=false")
    void testVerifyNonExistentCode() {
        when(documentRepository.findByVerificationCode("VER-UNKNOWN")).thenReturn(Optional.empty());

        VerifyDocumentResponse res = documentService.verifyDocument("VER-UNKNOWN");

        assertFalse(res.isValid());
        assertTrue(res.getMessage().contains("No document found"));
    }
}

