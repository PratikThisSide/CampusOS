package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.finance.ScholarshipDTO;
import com.campus.erp.finance.ScholarshipService;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetScholarshipSummaryTool implements Tool {

    private final ScholarshipService scholarshipService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetScholarshipSummaryTool(
        ScholarshipService scholarshipService,
        StudentRepository studentRepository,
        UserRepository userRepository
    ) {
        this.scholarshipService = scholarshipService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getScholarshipSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves active scholarships and fee concessions awarded to students. Input: {\"enrollmentNo\":\"STU-2023-0001\"} (optional).";
    }

    @Override
    public String getInputSchema() {
        return "{\"enrollmentNo\":\"STU-2023-0001\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        UserRole callerRole = context.principal().getRole();
        UUID callerUserId = context.getUserId();

        List<ScholarshipDTO> scholarships;

        if (callerRole == UserRole.STUDENT) {
            User user = userRepository.findById(callerUserId).orElse(null);
            if (user != null && user.getStudentId() != null) {
                scholarships = scholarshipService.getStudentScholarships(user.getStudentId());
            } else {
                scholarships = Collections.emptyList();
            }
        } else if (input != null && input.has("enrollmentNo") && !input.get("enrollmentNo").asText().isBlank()) {
            String enrollNo = input.get("enrollmentNo").asText().trim();
            Student target = studentRepository.findByEnrollmentNo(enrollNo).orElse(null);
            if (target != null) {
                scholarships = scholarshipService.getStudentScholarships(target.getId());
            } else {
                return ToolResult.invalidInput("Student not found for enrollment: " + enrollNo);
            }
        } else {
            scholarships = scholarshipService.listScholarships("ACTIVE");
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (ScholarshipDTO s : scholarships) {
            Map<String, Object> r = new HashMap<>();
            r.put("student", s.getStudentName() + " (" + s.getEnrollmentNo() + ")");
            r.put("scholarshipName", s.getName());
            r.put("type", s.getType());
            r.put("amount", s.getAmount());
            r.put("percentage", s.getPercentage() != null ? s.getPercentage() + "%" : null);
            r.put("validFrom", s.getValidFrom() != null ? s.getValidFrom().toString() : null);
            r.put("status", s.getStatus());
            rows.add(r);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalScholarships", rows.size());
        data.put("scholarships", rows);

        return ToolResult.success(data);
    }
}
