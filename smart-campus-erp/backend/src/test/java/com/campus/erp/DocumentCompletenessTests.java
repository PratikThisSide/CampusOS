package com.campus.erp;

import com.campus.erp.department.Department;
import com.campus.erp.document.*;
import com.campus.erp.student.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentCompletenessTests {

    @Mock
    private StudentDocumentRepository documentRepository;

    @InjectMocks
    private DocumentCompletenessService completenessService;

    private Student createStudent(int semester) {
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("STU-TEST-001");
        student.setFirstName("John");
        student.setLastName("Doe");
        student.setSemester(semester);
        Department dept = new Department();
        dept.setName("Computer Science");
        student.setDepartment(dept);
        return student;
    }

    private StudentDocument createDoc(Student student, DocumentType type, DocumentStatus status) {
        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setDocumentType(type);
        doc.setStatus(status);
        doc.setDocumentNumber("DOC-" + type.name());
        doc.setTitle(type.getDisplayName());
        doc.setVerificationCode("VER-" + UUID.randomUUID().toString().substring(0, 8));
        return doc;
    }

    @Test
    @DisplayName("Semester 6 student requires 10th, 12th and Semesters 1 to 6 (Total: 8 required)")
    void testSemester6Requirements() {
        Student student = createStudent(6);

        // Uploaded: 10th, 12th, Sem 1, Sem 2, Sem 3, Sem 4
        // Missing: Sem 5, Sem 6
        List<StudentDocument> docs = List.of(
                createDoc(student, DocumentType.CLASS_10_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.CLASS_12_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_1_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_2_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_3_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_4_MARKSHEET, DocumentStatus.ISSUED)
        );

        when(documentRepository.findByStudentId(student.getId())).thenReturn(docs);

        DocumentCompletenessDTO result = completenessService.calculateCompleteness(student);

        assertEquals(8, result.getTotalRequiredDocuments()); // 10th + 12th + 6 sems
        assertEquals(6, result.getUploadedDocumentsCount());
        assertEquals(2, result.getMissingDocumentsCount());
        assertEquals(75.0, result.getCompletionPercentage());
        assertEquals("ALMOST_COMPLETE", result.getProfileStatus());

        List<DocumentType> missingTypes = result.getMissingDocuments().stream()
                .map(MissingDocumentItemDTO::getDocumentType).toList();
        assertTrue(missingTypes.contains(DocumentType.SEMESTER_5_MARKSHEET));
        assertTrue(missingTypes.contains(DocumentType.SEMESTER_6_MARKSHEET));
        assertFalse(missingTypes.contains(DocumentType.SEMESTER_7_MARKSHEET)); // Future sem should NOT be required
        assertFalse(missingTypes.contains(DocumentType.SEMESTER_8_MARKSHEET));
    }

    @Test
    @DisplayName("100% complete profile for final year student in Semester 8")
    void testSemester8FullyComplete() {
        Student student = createStudent(8);

        List<StudentDocument> docs = List.of(
                createDoc(student, DocumentType.CLASS_10_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.CLASS_12_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_1_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_2_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_3_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_4_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_5_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_6_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_7_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_8_MARKSHEET, DocumentStatus.ISSUED)
        );

        when(documentRepository.findByStudentId(student.getId())).thenReturn(docs);

        DocumentCompletenessDTO result = completenessService.calculateCompleteness(student);

        assertEquals(10, result.getTotalRequiredDocuments());
        assertEquals(10, result.getUploadedDocumentsCount());
        assertEquals(0, result.getMissingDocumentsCount());
        assertEquals(100.0, result.getCompletionPercentage());
        assertEquals("COMPLETE", result.getProfileStatus());
    }

    @Test
    @DisplayName("Missing mandatory Class 12 marksheet flags MISSING_MANDATORY status")
    void testMissingClass12Marksheet() {
        Student student = createStudent(4);

        // Uploaded: 10th, Sem 1, Sem 2, Sem 3, Sem 4 (Missing 12th!)
        List<StudentDocument> docs = List.of(
                createDoc(student, DocumentType.CLASS_10_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_1_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_2_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_3_MARKSHEET, DocumentStatus.ISSUED),
                createDoc(student, DocumentType.SEMESTER_4_MARKSHEET, DocumentStatus.ISSUED)
        );

        when(documentRepository.findByStudentId(student.getId())).thenReturn(docs);

        DocumentCompletenessDTO result = completenessService.calculateCompleteness(student);

        assertEquals(6, result.getTotalRequiredDocuments());
        assertEquals(5, result.getUploadedDocumentsCount());
        assertEquals(1, result.getMissingDocumentsCount());
        assertEquals("MISSING_MANDATORY", result.getProfileStatus());

        List<DocumentType> missingTypes = result.getMissingDocuments().stream()
                .map(MissingDocumentItemDTO::getDocumentType).toList();
        assertTrue(missingTypes.contains(DocumentType.CLASS_12_MARKSHEET));
    }
}

