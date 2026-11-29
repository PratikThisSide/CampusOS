package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.document.StudentDocument;
import com.campus.erp.document.StudentDocumentRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetMyDocumentSummaryTool implements Tool {

    private final StudentDocumentRepository documentRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetMyDocumentSummaryTool(StudentDocumentRepository documentRepository,
                                   StudentRepository studentRepository,
                                   UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getMyDocumentSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves the authenticated student's uploaded academic and institutional documents roster, document numbers, issue dates, and verification status.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        User u = userRepository.findById(context.getUserId()).orElse(null);
        if (u == null || u.getStudentId() == null) {
            return ToolResult.error("Authenticated user is not linked to a student record.");
        }

        Student student = studentRepository.findById(u.getStudentId()).orElse(null);
        if (student == null) {
            return ToolResult.error("Student profile not found.");
        }

        List<StudentDocument> docs = documentRepository.findByStudentId(student.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("studentName", student.getFullName());
        data.put("enrollmentNo", student.getEnrollmentNo());
        data.put("totalDocuments", docs.size());

        List<Map<String, Object>> docList = new ArrayList<>();
        for (StudentDocument d : docs) {
            Map<String, Object> item = new HashMap<>();
            item.put("documentType", d.getDocumentType().getDisplayName());
            item.put("documentNumber", d.getDocumentNumber());
            item.put("title", d.getTitle());
            item.put("status", d.getStatus().name());
            item.put("issueDate", d.getIssueDate() != null ? d.getIssueDate().toString() : "N/A");
            item.put("verificationCode", d.getVerificationCode());
            docList.add(item);
        }
        data.put("documents", docList);

        return ToolResult.success(data);
    }
}
