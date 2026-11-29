package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.document.StudentDocument;
import com.campus.erp.document.StudentDocumentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class GetDocumentStatusTool implements Tool {

    private final StudentDocumentRepository documentRepository;
    private final UserRepository userRepository;

    public GetDocumentStatusTool(StudentDocumentRepository documentRepository,
                                UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getDocumentStatus";
    }

    @Override
    public String getDescription() {
        return "Checks the status, issue date, and validity of a document by verification code or document number. Input: {\"query\":\"<verification-code-or-doc-number>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"query\":\"string-required\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (input == null || !input.has("query") || input.get("query").asText().isBlank()) {
            return ToolResult.error("Query parameter (verification code or document number) is required.");
        }

        String query = input.get("query").asText().trim();
        Optional<StudentDocument> opt = documentRepository.findByVerificationCode(query);
        if (opt.isEmpty()) {
            opt = documentRepository.findByDocumentNumber(query);
        }

        if (opt.isEmpty()) {
            return ToolResult.error("No document found matching: " + query);
        }

        StudentDocument doc = opt.get();

        // Check ownership if student
        User u = userRepository.findById(context.getUserId()).orElse(null);
        if (context.principal().getRole() == UserRole.STUDENT && u != null && u.getStudentId() != null) {
            if (!doc.getStudent().getId().equals(u.getStudentId())) {
                return ToolResult.error("Access denied: You cannot view another student's document status.");
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("documentNumber", doc.getDocumentNumber());
        data.put("title", doc.getTitle());
        data.put("documentType", doc.getDocumentType().getDisplayName());
        data.put("studentName", doc.getStudent().getFullName());
        data.put("enrollmentNo", doc.getStudent().getEnrollmentNo());
        data.put("status", doc.getStatus().name());
        data.put("issueDate", doc.getIssueDate() != null ? doc.getIssueDate().toString() : "N/A");
        data.put("verificationCode", doc.getVerificationCode());

        return ToolResult.success(data);
    }
}
