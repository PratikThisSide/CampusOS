package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.document.DocumentCompletenessDTO;
import com.campus.erp.document.DocumentCompletenessService;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class GetMyDocumentCompletenessTool implements Tool {

    private final DocumentCompletenessService completenessService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetMyDocumentCompletenessTool(DocumentCompletenessService completenessService,
                                         StudentRepository studentRepository,
                                         UserRepository userRepository) {
        this.completenessService = completenessService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getMyDocumentCompleteness";
    }

    @Override
    public String getDescription() {
        return "Retrieves the student's authoritative academic document completion percentage, profile status (COMPLETE, ALMOST_COMPLETE, MISSING_MANDATORY), total required, uploaded, and missing counts.";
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

        DocumentCompletenessDTO c = completenessService.calculateCompleteness(student);

        Map<String, Object> data = new HashMap<>();
        data.put("studentName", c.getStudentName());
        data.put("enrollmentNo", c.getEnrollmentNo());
        data.put("currentSemester", c.getCurrentSemester());
        data.put("completionPercentage", c.getCompletionPercentage());
        data.put("profileStatus", c.getProfileStatus());
        data.put("totalRequired", c.getTotalRequiredDocuments());
        data.put("uploadedCount", c.getUploadedDocumentsCount());
        data.put("missingCount", c.getMissingDocumentsCount());
        data.put("missingMandatoryCount", c.getMissingMandatoryCount());

        return ToolResult.success(data);
    }
}
