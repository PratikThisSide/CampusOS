package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.exam.CourseResultSummaryDTO;
import com.campus.erp.exam.ResultPublicationService;
import com.campus.erp.exam.SemesterResultDTO;
import com.campus.erp.exam.StudentTranscriptDTO;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetStudentAcademicPerformanceTool implements Tool {

    private final ResultPublicationService publicationService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public GetStudentAcademicPerformanceTool(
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
        return "getStudentAcademicPerformance";
    }

    @Override
    public String getDescription() {
        return "Retrieves academic performance, current SGPA, CGPA, semester breakdowns, and letter grades for a student. Staff must provide an explicit enrollmentNo; student users are always scoped to their own linked record.";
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
        if (!isAuthorized(context, input)) return ToolResult.unauthorized("You are not authorized to view academic performance.");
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
            if (enrollNo == null || enrollNo.isBlank()) return ToolResult.invalidInput("Specify an enrollmentNo to retrieve a student's academic performance.");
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
            data.put("department", transcript.getDepartmentName());
            data.put("currentSemester", transcript.getCurrentSemester());
            data.put("currentSemesterGpa", transcript.getCurrentSemesterGpa());
            data.put("cumulativeGpa", transcript.getCumulativeGpa());
            data.put("totalCompletedCredits", transcript.getTotalCompletedCredits());
            data.put("totalPassedCourses", transcript.getTotalCompletedCourses());
            data.put("totalFailedCourses", transcript.getTotalFailedCourses());
            data.put("academicStanding", transcript.getOverallStanding());
            data.put("insights", transcript.getAiPerformanceInsights());

            List<Map<String, Object>> semList = new ArrayList<>();
            for (SemesterResultDTO s : transcript.getSemesters()) {
                Map<String, Object> semMap = new LinkedHashMap<>();
                semMap.put("termName", s.getTermName());
                semMap.put("sgpa", s.getSgpa());
                semMap.put("cgpa", s.getCgpa());
                semMap.put("standing", s.getStanding());
                List<Map<String, Object>> courseList = new ArrayList<>();
                for (CourseResultSummaryDTO c : s.getCourseResults()) {
                    Map<String, Object> cm = new LinkedHashMap<>();
                    cm.put("courseCode", c.getCourseCode());
                    cm.put("courseName", c.getCourseName());
                    cm.put("credits", c.getCredits());
                    cm.put("marks", c.getMarksObtained());
                    cm.put("maxMarks", c.getMaxMarks());
                    cm.put("grade", c.getGrade());
                    cm.put("status", c.getResultStatus());
                    courseList.add(cm);
                }
                semMap.put("courses", courseList);
                semList.add(semMap);
            }
            data.put("semesters", semList);

            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Failed to retrieve academic performance: " + e.getMessage());
        }
    }
}
