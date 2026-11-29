package com.campus.erp;

import com.campus.erp.ai.tool.*;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.document.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentAiToolTests {

    @Mock
    private StudentDocumentRepository documentRepository;
    @Mock
    private DocumentCompletenessService completenessService;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Student student;
    private User studentUser;
    private ToolContext studentContext;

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

        studentContext = new ToolContext(new com.campus.erp.auth.SecurityUser(studentUser));
    }

    @Test
    @DisplayName("GetMyDocumentSummaryTool returns student documents")
    void testGetMyDocumentSummaryTool() {
        GetMyDocumentSummaryTool tool = new GetMyDocumentSummaryTool(documentRepository, studentRepository, userRepository);

        when(userRepository.findById(studentUser.getId())).thenReturn(Optional.of(studentUser));
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));

        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setDocumentType(DocumentType.CLASS_10_MARKSHEET);
        doc.setDocumentNumber("DOC-10TH-001");
        doc.setTitle("Class 10 Marksheet");
        doc.setStatus(DocumentStatus.ISSUED);
        doc.setVerificationCode("VER-12345");

        when(documentRepository.findByStudentId(student.getId())).thenReturn(List.of(doc));

        ToolResult res = tool.execute(studentContext, objectMapper.createObjectNode());

        assertEquals(ToolResult.Status.SUCCESS, res.status());
        assertNotNull(res.data());
    }

    @Test
    @DisplayName("GetMyDocumentCompletenessTool returns completion metrics")
    void testGetMyDocumentCompletenessTool() {
        GetMyDocumentCompletenessTool tool = new GetMyDocumentCompletenessTool(completenessService, studentRepository, userRepository);

        when(userRepository.findById(studentUser.getId())).thenReturn(Optional.of(studentUser));
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));

        DocumentCompletenessDTO dto = new DocumentCompletenessDTO();
        dto.setStudentName("Aarav Sharma");
        dto.setEnrollmentNo("STU-0001");
        dto.setCurrentSemester(6);
        dto.setCompletionPercentage(87.5);
        dto.setProfileStatus("ALMOST_COMPLETE");
        dto.setTotalRequiredDocuments(8);
        dto.setUploadedDocumentsCount(7);
        dto.setMissingDocumentsCount(1);
        dto.setMissingMandatoryCount(1);

        when(completenessService.calculateCompleteness(student)).thenReturn(dto);

        ToolResult res = tool.execute(studentContext, objectMapper.createObjectNode());

        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test
    @DisplayName("GetMissingDocumentsTool returns list of missing marksheets")
    void testGetMissingDocumentsTool() {
        GetMissingDocumentsTool tool = new GetMissingDocumentsTool(completenessService, studentRepository, userRepository);

        when(userRepository.findById(studentUser.getId())).thenReturn(Optional.of(studentUser));
        when(studentRepository.findById(student.getId())).thenReturn(Optional.of(student));

        DocumentCompletenessDTO dto = new DocumentCompletenessDTO();
        dto.setMissingDocumentsCount(1);
        dto.setProfileStatus("ALMOST_COMPLETE");
        dto.setMissingDocuments(List.of(
                new MissingDocumentItemDTO(DocumentType.SEMESTER_6_MARKSHEET, "Semester 6 Marksheet", true, 6, "Grade sheet")
        ));

        when(completenessService.calculateCompleteness(student)).thenReturn(dto);

        ToolResult res = tool.execute(studentContext, objectMapper.createObjectNode());

        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }

    @Test
    @DisplayName("GetDocumentStatusTool returns document status by verification code")
    void testGetDocumentStatusTool() {
        GetDocumentStatusTool tool = new GetDocumentStatusTool(documentRepository, userRepository);

        when(userRepository.findById(studentUser.getId())).thenReturn(Optional.of(studentUser));

        StudentDocument doc = new StudentDocument();
        doc.setId(UUID.randomUUID());
        doc.setStudent(student);
        doc.setDocumentType(DocumentType.BONAFIDE);
        doc.setDocumentNumber("DOC-BON-001");
        doc.setTitle("Bonafide Certificate");
        doc.setStatus(DocumentStatus.ISSUED);
        doc.setVerificationCode("VER-ABC-123");

        when(documentRepository.findByVerificationCode("VER-ABC-123")).thenReturn(Optional.of(doc));

        ObjectNode input = objectMapper.createObjectNode();
        input.put("query", "VER-ABC-123");

        ToolResult res = tool.execute(studentContext, input);

        assertEquals(ToolResult.Status.SUCCESS, res.status());
    }
}

