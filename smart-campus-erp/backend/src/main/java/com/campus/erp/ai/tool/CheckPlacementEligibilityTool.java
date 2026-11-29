package com.campus.erp.ai.tool;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.placement.PlacementDrive;
import com.campus.erp.placement.PlacementDriveRepository;
import com.campus.erp.placement.PlacementEligibilityDTO;
import com.campus.erp.placement.PlacementEligibilityService;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class CheckPlacementEligibilityTool implements Tool {

    private final PlacementDriveRepository driveRepository;
    private final PlacementEligibilityService eligibilityService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public CheckPlacementEligibilityTool(PlacementDriveRepository driveRepository,
                                         PlacementEligibilityService eligibilityService,
                                         StudentRepository studentRepository,
                                         UserRepository userRepository) {
        this.driveRepository = driveRepository;
        this.eligibilityService = eligibilityService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "checkPlacementEligibility";
    }

    @Override
    public String getDescription() {
        return "Evaluates multi-factor placement eligibility (CGPA, attendance %, backlogs, department) for a student against a specific placement drive. Input: {\"driveId\":\"<uuid>\", \"studentId\":\"<optional>\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"driveId\":\"uuid-required\", \"studentId\":\"string-optional\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        return true;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        if (input == null || !input.has("driveId") || input.get("driveId").asText().isBlank()) {
            return ToolResult.error("driveId is required.");
        }

        UUID driveId;
        try {
            driveId = UUID.fromString(input.get("driveId").asText().trim());
        } catch (Exception e) {
            return ToolResult.error("Invalid driveId UUID format.");
        }

        PlacementDrive drive = driveRepository.findById(driveId).orElse(null);
        if (drive == null) {
            return ToolResult.error("Placement drive not found: " + driveId);
        }

        Student student = null;
        if (input.has("studentId") && !input.get("studentId").asText().isBlank()) {
            String q = input.get("studentId").asText().trim();
            try {
                student = studentRepository.findById(UUID.fromString(q)).orElse(null);
            } catch (Exception e) {
                student = studentRepository.findByEnrollmentNo(q).orElse(null);
            }
        }

        if (student == null && context != null && context.getUserId() != null) {
            User u = userRepository.findById(context.getUserId()).orElse(null);
            if (u != null && u.getStudentId() != null) {
                student = studentRepository.findById(u.getStudentId()).orElse(null);
            }
        }

        if (student == null) {
            return ToolResult.error("Student profile not found.");
        }

        PlacementEligibilityDTO verdict = eligibilityService.checkEligibility(student, drive);

        Map<String, Object> data = new HashMap<>();
        data.put("eligible", verdict.isEligible());
        data.put("companyName", verdict.getCompanyName());
        data.put("jobRole", verdict.getJobRole());
        data.put("studentName", verdict.getStudentName());
        data.put("currentCgpa", verdict.getCurrentCgpa());
        data.put("requiredCgpa", verdict.getRequiredCgpa());
        data.put("currentAttendance", verdict.getCurrentAttendancePct() + "%");
        data.put("requiredAttendance", verdict.getRequiredAttendancePct() + "%");
        data.put("activeBacklogs", verdict.getActiveBacklogs());
        data.put("maxAllowedBacklogs", verdict.getMaxAllowedBacklogs());
        data.put("departmentEligible", verdict.isDepartmentEligible());
        data.put("reasons", verdict.getReasons());

        return ToolResult.success(data);
    }
}
