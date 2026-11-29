package com.campus.erp.student;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/student/ai", "/api/v1/ai/student"})
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'PRINCIPAL')")
public class StudentAiController {

    private final StudentAiAssistantService aiAssistantService;
    private final AuthorizationService authService;

    public StudentAiController(
            StudentAiAssistantService aiAssistantService,
            AuthorizationService authService
    ) {
        this.aiAssistantService = aiAssistantService;
        this.authService = authService;
    }

    private UUID resolveTargetStudentId(UUID requestedStudentId) {
        if (authService.getCurrentUserRole() == UserRole.STUDENT) {
            return authService.resolveStudentScope(requestedStudentId);
        }
        if (requestedStudentId != null) {
            return requestedStudentId;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required for staff requests");
    }

    @PostMapping({"/ask", "/chat"})
    public ResponseEntity<StudentAiAssistantService.StudentAiChatResponse> ask(
            @RequestParam(required = false) UUID studentId,
            @RequestBody Map<String, String> body
    ) {
        UUID targetId = resolveTargetStudentId(studentId);
        String question = body != null ? body.get("question") : "";
        boolean allowKnowledgeRetrieval = authService.getCurrentUserRole() == UserRole.ADMIN;
        return ResponseEntity.ok(aiAssistantService.askAssistant(targetId, question, allowKnowledgeRetrieval));
    }

    @GetMapping({"/explain-risk", "/risk"})
    public ResponseEntity<StudentAiAssistantService.ExplainableRiskResponse> explainRisk(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(aiAssistantService.explainAcademicRisk(targetId));
    }

    @GetMapping({"/weekly-focus", "/focus-plan"})
    public ResponseEntity<StudentAiAssistantService.WeeklyFocusPlanResponse> weeklyFocus(
            @RequestParam(required = false) UUID studentId
    ) {
        UUID targetId = resolveTargetStudentId(studentId);
        return ResponseEntity.ok(aiAssistantService.getWeeklyFocusPlan(targetId));
    }
}
