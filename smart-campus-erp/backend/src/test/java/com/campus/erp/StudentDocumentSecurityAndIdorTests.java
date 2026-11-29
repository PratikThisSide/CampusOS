package com.campus.erp;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRole;
import com.campus.erp.auth.AcademicScopeService;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class StudentDocumentSecurityAndIdorTests {

    @Mock
    private StudentDocumentRepository documentRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private AcademicScopeService academicScopeService;
    @Mock
    private StudentDocumentStorageService storageService;

    @InjectMocks
    private StudentDocumentService documentService;

    private Student studentA;
    private Student studentB;
    private User userStudentA;
    private User userStudentB;
    private StudentDocument docA;

    @BeforeEach
    void setUp() {
        studentA = new Student();
        studentA.setId(UUID.randomUUID());
        studentA.setEnrollmentNo("STU-A");
        studentA.setFirstName("Alice");
        studentA.setLastName("Smith");

        studentB = new Student();
        studentB.setId(UUID.randomUUID());
        studentB.setEnrollmentNo("STU-B");
        studentB.setFirstName("Bob");
        studentB.setLastName("Jones");

        userStudentA = new User("alice", "alice@campus.edu", "hash", UserRole.STUDENT);
        userStudentA.setId(UUID.randomUUID());
        userStudentA.setStudentId(studentA.getId());

        userStudentB = new User("bob", "bob@campus.edu", "hash", UserRole.STUDENT);
        userStudentB.setId(UUID.randomUUID());
        userStudentB.setStudentId(studentB.getId());

        docA = new StudentDocument();
        docA.setId(UUID.randomUUID());
        docA.setStudent(studentA);
        docA.setDocumentType(DocumentType.TRANSCRIPT);
        docA.setStatus(DocumentStatus.ISSUED);
        docA.setDocumentNumber("DOC-TRA-STUA-1001");
        docA.setVerificationCode("VER-ALICE-123");
    }

    @Test
    @DisplayName("Student A can access their own document metadata")
    void testOwnerAccessAllowed() {
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));

        StudentDocumentDTO result = documentService.getDocumentById(docA.getId(), userStudentA);
        assertNotNull(result);
        assertEquals(docA.getId(), result.getId());
    }

    @Test
    @DisplayName("IDOR Prevention: Student B accessing Student A document throws AccessDeniedException")
    void testCrossStudentAccessBlocked() {
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));

        assertThrows(AccessDeniedException.class, () ->
                documentService.getDocumentById(docA.getId(), userStudentB));
    }

    @Test
    @DisplayName("IDOR Prevention: Student B downloading Student A document throws AccessDeniedException")
    void testCrossStudentDownloadBlocked() {
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));

        assertThrows(AccessDeniedException.class, () ->
                documentService.downloadDocument(docA.getId(), userStudentB));
    }

    @Test
    @DisplayName("Unauthenticated request throws AccessDeniedException")
    void testUnauthenticatedAccessBlocked() {
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));

        assertThrows(AccessDeniedException.class, () ->
                documentService.getDocumentById(docA.getId(), null));
    }

    @Test
    @DisplayName("Faculty can access a document only after academic scope verification")
    void facultyDocumentAccessUsesAcademicScope() {
        User faculty = new User("faculty", "faculty@campus.edu", "hash", UserRole.FACULTY);
        faculty.setId(UUID.randomUUID());
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));

        StudentDocumentDTO result = documentService.getDocumentById(docA.getId(), faculty);

        assertNotNull(result);
        verify(academicScopeService).checkStudentAccess(studentA.getId());
    }

    @Test
    @DisplayName("Faculty outside the student's assignment cannot view or download their document")
    void facultyOutsideScopeCannotReadDocument() {
        User faculty = new User("faculty", "faculty@campus.edu", "hash", UserRole.FACULTY);
        faculty.setId(UUID.randomUUID());
        when(documentRepository.findById(docA.getId())).thenReturn(Optional.of(docA));
        org.mockito.Mockito.doThrow(new AccessDeniedException("out of scope"))
                .when(academicScopeService).checkStudentAccess(studentA.getId());

        assertThrows(AccessDeniedException.class, () -> documentService.getDocumentById(docA.getId(), faculty));
        assertThrows(AccessDeniedException.class, () -> documentService.downloadDocument(docA.getId(), faculty));
        verify(storageService, never()).loadAsResource(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Student cannot use staff document list or search operations")
    void studentCannotUseStaffDocumentOperations() {
        assertThrows(AccessDeniedException.class, () -> documentService.getStudentDocuments(studentA.getId(), userStudentA));
        assertThrows(AccessDeniedException.class, () -> documentService.searchDocuments(null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 10), userStudentA));
        verify(documentRepository, never()).searchDocuments(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Faculty document search is constrained to accessible students")
    void facultySearchUsesScopedRepositoryQuery() {
        User faculty = new User("faculty", "faculty@campus.edu", "hash", UserRole.FACULTY);
        faculty.setId(UUID.randomUUID());
        Set<UUID> accessibleIds = Set.of(studentA.getId());
        when(academicScopeService.getAccessibleStudentIds()).thenReturn(accessibleIds);
        when(documentRepository.searchDocumentsWithinStudentScope(null, null, "Alice", accessibleIds, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(java.util.List.of(docA), PageRequest.of(0, 10), 1));

        var result = documentService.searchDocuments(null, null, "Alice", PageRequest.of(0, 10), faculty);

        assertEquals(1, result.getTotalElements());
        verify(documentRepository).searchDocumentsWithinStudentScope(null, null, "Alice", accessibleIds, PageRequest.of(0, 10));
        verify(documentRepository, never()).searchDocuments(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Faculty direct student document list verifies assignment scope")
    void facultyDirectListChecksStudentScope() {
        User faculty = new User("faculty", "faculty@campus.edu", "hash", UserRole.FACULTY);
        faculty.setId(UUID.randomUUID());
        when(studentRepository.findById(studentA.getId())).thenReturn(Optional.of(studentA));
        when(documentRepository.findByStudentId(studentA.getId())).thenReturn(java.util.List.of(docA));

        var result = documentService.getStudentDocuments(studentA.getId(), faculty);

        assertEquals(1, result.size());
        verify(academicScopeService).checkStudentAccess(studentA.getId());
    }
}

