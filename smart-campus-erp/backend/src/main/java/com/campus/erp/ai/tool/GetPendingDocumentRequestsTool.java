package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.document.DocumentStatus;
import com.campus.erp.document.StudentDocument;
import com.campus.erp.document.StudentDocumentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetPendingDocumentRequestsTool implements Tool {

    private final StudentDocumentRepository documentRepository;

    public GetPendingDocumentRequestsTool(StudentDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Override
    public String getName() {
        return "getPendingDocumentRequests";
    }

    @Override
    public String getDescription() {
        return "Admin tool to retrieve currently pending institutional certificate and document requests awaiting registrar approval.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.FACULTY || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        List<StudentDocument> pending = documentRepository.findByStatus(DocumentStatus.REQUESTED, PageRequest.of(0, 20)).getContent();

        Map<String, Object> data = new HashMap<>();
        data.put("pendingCount", documentRepository.countByStatus(DocumentStatus.REQUESTED));

        List<Map<String, Object>> list = new ArrayList<>();
        for (StudentDocument d : pending) {
            Map<String, Object> item = new HashMap<>();
            item.put("documentId", d.getId().toString());
            item.put("documentNumber", d.getDocumentNumber());
            item.put("documentType", d.getDocumentType().getDisplayName());
            item.put("studentName", d.getStudent().getFullName());
            item.put("enrollmentNo", d.getStudent().getEnrollmentNo());
            item.put("requestedAt", d.getUploadedAt() != null ? d.getUploadedAt().toString() : "N/A");
            list.add(item);
        }
        data.put("pendingRequests", list);

        return ToolResult.success(data);
    }
}
