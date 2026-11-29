package com.campus.erp;

import com.campus.erp.academic.risk.AcademicRiskAssessmentRepository;
import com.campus.erp.knowledge.KnowledgeRetrievalService;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentAiAssistantService;
import com.campus.erp.student.StudentIntelligenceService;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentAiAssistantDataIntegrityTests {

    @Test
    void attendanceQuestionDoesNotInventAValueWhenStudentRecordIsMissing() {
        UUID studentId = UUID.randomUUID();
        Student student = new Student();
        student.setId(studentId);
        StudentRepository students = mock(StudentRepository.class);
        StudentIntelligenceService intelligence = mock(StudentIntelligenceService.class);
        when(students.findById(studentId)).thenReturn(Optional.of(student));

        StudentAiAssistantService service = new StudentAiAssistantService(
                intelligence,
                students,
                mock(AcademicRiskAssessmentRepository.class),
                mock(KnowledgeRetrievalService.class)
        );

        var response = service.askAssistant(studentId, "What is my attendance?");

        assertFalse(response.isGrounded());
        assertTrue(response.answer().contains("not available"));
        assertTrue(response.citations().isEmpty());
        verifyNoInteractions(intelligence);
    }

    @Test
    void studentAssistantDoesNotSearchDocumentsBeforeAudiencePolicyExists() {
        UUID studentId = UUID.randomUUID();
        Student student = new Student();
        student.setId(studentId);
        StudentRepository students = mock(StudentRepository.class);
        KnowledgeRetrievalService retrieval = mock(KnowledgeRetrievalService.class);
        when(students.findById(studentId)).thenReturn(Optional.of(student));

        StudentAiAssistantService service = new StudentAiAssistantService(
                mock(StudentIntelligenceService.class),
                students,
                mock(AcademicRiskAssessmentRepository.class),
                retrieval
        );

        var response = service.askAssistant(studentId, "What does the policy say about withdrawals?");

        assertFalse(response.isGrounded());
        assertTrue(response.answer().contains("unavailable"));
        assertTrue(response.citations().isEmpty());
        verifyNoInteractions(retrieval);
    }

    @Test
    void missingRiskAssessmentIsReportedAsUnassessed() {
        UUID studentId = UUID.randomUUID();
        Student student = new Student();
        student.setId(studentId);
        StudentRepository students = mock(StudentRepository.class);
        AcademicRiskAssessmentRepository risks = mock(AcademicRiskAssessmentRepository.class);
        when(students.findById(studentId)).thenReturn(Optional.of(student));
        when(risks.findFirstByStudentIdOrderByAssessedAtDesc(studentId)).thenReturn(Optional.empty());

        StudentAiAssistantService service = new StudentAiAssistantService(
                mock(StudentIntelligenceService.class),
                students,
                risks,
                mock(KnowledgeRetrievalService.class)
        );

        var response = service.explainAcademicRisk(studentId);

        assertNull(response.riskScore());
        assertEquals("UNASSESSED", response.riskLevel());
        assertEquals("INSUFFICIENT_HISTORY", response.trajectory());
        assertTrue(response.factorExplanations().stream().anyMatch(text -> text.contains("No formal")));
    }
}

