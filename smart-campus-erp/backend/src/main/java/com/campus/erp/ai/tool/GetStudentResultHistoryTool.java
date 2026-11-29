package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.ResultPublicationService;
import com.campus.erp.exam.SemesterResultDTO;
import com.campus.erp.exam.StudentTranscriptDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetStudentResultHistoryTool implements Tool {

    private final ResultPublicationService publicationService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetStudentResultHistoryTool(
            ResultPublicationService publicationService,
            StudentRepository studentRepository,
            UserRepository userRepository
    ) {
        this.publicationService = publicationService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "getStudentResultHistory";
    }

    @Override
    public String getDescription() {
        return "Retrieves the semester-by-semester GPA trend and pass/fail history for a student transcript. Staff must provide an explicit enrollmentNo; student users are always scoped to their own linked record.";
    }

    @Override
    public String getInputSchema() {
        return "{\"enrollmentNo\":\"STU-2023-0001\"}";
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input == null || input.isNull() || input.isEmpty()) return null;
        if (!input.isObject() || input.size() != 1 || !input.has("enrollmentNo") || !input.get("enrollmentNo").isTextual()) {
            return "Provide only enrollmentNo as a string.";
        }
        if (input.get("enrollmentNo").asText().isBlank()) return "enrollmentNo cannot be blank.";
        return null;
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) return ToolResult.invalidInput(validation);
        if (!isAuthorized(context, input)) return ToolResult.unauthorized("You are not authorized to view result history.");
        UserRole callerRole = context.principal().getRole();
        UUID callerUserId = context.getUserId();

        Student targetStudent = null;
        if (callerRole == UserRole.STUDENT) {
            User user = userRepository.findById(callerUserId).orElse(null);
            if (user == null || user.getStudentId() == null) {
                return ToolResult.notFound("No student record linked to caller account");
            }
            targetStudent = studentRepository.findById(user.getStudentId()).orElse(null);
        } else {
            String enrollNo = input != null && input.has("enrollmentNo") ? input.get("enrollmentNo").asText().trim() : null;
            if (enrollNo == null || enrollNo.isBlank()) return ToolResult.invalidInput("Specify an enrollmentNo to retrieve a student's result history.");
            targetStudent = studentRepository.findByEnrollmentNo(enrollNo).orElse(null);
        }

        if (targetStudent == null) {
            return ToolResult.notFound("Target student not found");
        }

        try {
            StudentTranscriptDTO transcript = publicationService.getStudentTranscript(targetStudent.getId());

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("studentName", transcript.getStudentName());
            data.put("enrollmentNo", transcript.getEnrollmentNo());
            data.put("cumulativeGpa", transcript.getCumulativeGpa());
            data.put("overallStanding", transcript.getOverallStanding());

            List<Map<String, Object>> trend = new ArrayList<>();
            for (SemesterResultDTO sem : transcript.getSemesters()) {
                Map<String, Object> sm = new LinkedHashMap<>();
                sm.put("termName", sem.getTermName());
                sm.put("semester", sem.getSemester());
                sm.put("sgpa", sem.getSgpa());
                sm.put("cgpa", sem.getCgpa());
                sm.put("passedCourses", sem.getPassedCourses());
                sm.put("failedCourses", sem.getFailedCourses());
                sm.put("standing", sem.getStanding());
                trend.add(sm);
            }
            data.put("semesterTrend", trend);

            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Failed to retrieve result history: " + e.getMessage());
        }
    }
}
