package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.document.DocumentCompletenessDTO;
import com.campus.erp.document.DocumentCompletenessService;
import com.campus.erp.document.MissingDocumentItemDTO;
import com.campus.erp.document.StudentDocumentDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetStudentDocumentProfileTool implements Tool {

    private final DocumentCompletenessService completenessService;
    private final StudentRepository studentRepository;

    public GetStudentDocumentProfileTool(DocumentCompletenessService completenessService,
                                         StudentRepository studentRepository) {
        this.completenessService = completenessService;
        this.studentRepository = studentRepository;
    }

    @Override
    public String getName() {
        return "getStudentDocumentProfile";
    }

    @Override
    public String getDescription() {
        return "Admin and Faculty tool to inspect any student's complete document profile, completion %, uploaded items, and missing items by studentId or enrollmentNo. Input: {\"studentId\":\"<uuid-or-enrollment>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"studentId\":\"string-required\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        return role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.FACULTY || role == UserRole.PRINCIPAL;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (input == null || !input.has("studentId") || input.get("studentId").asText().isBlank()) {
            return ToolResult.error("studentId parameter is required.");
        }

        String target = input.get("studentId").asText().trim();
        Student student = null;
        try {
            UUID uid = UUID.fromString(target);
            student = studentRepository.findById(uid).orElse(null);
        } catch (IllegalArgumentException e) {
            student = studentRepository.findByEnrollmentNo(target).orElse(null);
        }

        if (student == null) {
            return ToolResult.error("Student record not found for: " + target);
        }

        DocumentCompletenessDTO c = completenessService.calculateCompleteness(student);

        Map<String, Object> data = new HashMap<>();
        data.put("studentName", student.getFullName());
        data.put("enrollmentNo", student.getEnrollmentNo());
        data.put("semester", student.getSemester());
        data.put("completionPercentage", c.getCompletionPercentage());
        data.put("profileStatus", c.getProfileStatus());
        data.put("totalRequired", c.getTotalRequiredDocuments());
        data.put("uploadedCount", c.getUploadedDocumentsCount());
        data.put("missingCount", c.getMissingDocumentsCount());

        List<String> missingNames = c.getMissingDocuments().stream().map(MissingDocumentItemDTO::getTitle).toList();
        data.put("missingDocuments", missingNames);

        List<String> uploadedNames = c.getUploadedDocuments().stream().map(StudentDocumentDTO::getTitle).toList();
        data.put("uploadedDocuments", uploadedNames);

        return ToolResult.success(data);
    }
}
