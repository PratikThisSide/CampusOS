package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.document.DocumentCompletenessDTO;
import com.campus.erp.document.DocumentCompletenessService;
import com.campus.erp.document.MissingDocumentItemDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetMissingDocumentsTool implements Tool {

    private final DocumentCompletenessService completenessService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetMissingDocumentsTool(DocumentCompletenessService completenessService,
                                  StudentRepository studentRepository,
                                  UserRepository userRepository) {
        this.completenessService = completenessService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getMissingDocuments";
    }

    @Override
    public String getDescription() {
        return "Returns the exact list of missing required academic documents (e.g. Class 10, Class 12, specific semester marksheets) for a student. Input: {\"studentId\":\"<optional-uuid-or-enrollment>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"studentId\":\"string-optional\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        UserRole role = context.principal().getRole();
        if (role == UserRole.ADMIN || role == UserRole.HOD || role == UserRole.FACULTY || role == UserRole.PRINCIPAL) {
            return true;
        }
        if (role == UserRole.STUDENT) {
            if (input == null || !input.has("studentId") || input.get("studentId").asText().isBlank()) {
                return true;
            }
            String target = input.get("studentId").asText().trim();
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                Optional<Student> student = studentRepository.findById(u.getStudentId());
                return student.isPresent() && (student.get().getId().toString().equalsIgnoreCase(target) ||
                        student.get().getEnrollmentNo().equalsIgnoreCase(target));
            }
        }
        return false;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        Student student = null;
        if (input != null && input.has("studentId") && !input.get("studentId").asText().isBlank()) {
            String target = input.get("studentId").asText().trim();
            try {
                UUID uid = UUID.fromString(target);
                student = studentRepository.findById(uid).orElse(null);
            } catch (IllegalArgumentException e) {
                student = studentRepository.findByEnrollmentNo(target).orElse(null);
            }
        } else {
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                student = studentRepository.findById(u.getStudentId()).orElse(null);
            }
        }

        if (student == null) {
            return ToolResult.error("Student record not found.");
        }

        DocumentCompletenessDTO c = completenessService.calculateCompleteness(student);

        Map<String, Object> data = new HashMap<>();
        data.put("studentName", student.getFullName());
        data.put("enrollmentNo", student.getEnrollmentNo());
        data.put("missingCount", c.getMissingDocumentsCount());
        data.put("profileStatus", c.getProfileStatus());

        List<Map<String, Object>> missingList = new ArrayList<>();
        for (MissingDocumentItemDTO m : c.getMissingDocuments()) {
            Map<String, Object> item = new HashMap<>();
            item.put("documentType", m.getDocumentType().name());
            item.put("title", m.getTitle());
            item.put("mandatory", m.isMandatory());
            item.put("semester", m.getSemester());
            item.put("description", m.getDescription());
            missingList.add(item);
        }
        data.put("missingDocuments", missingList);

        return ToolResult.success(data);
    }
}
