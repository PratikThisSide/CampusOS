package com.campus.erp.student;

import com.campus.erp.academic.risk.AcademicRiskAssessment;
import com.campus.erp.academic.risk.AcademicRiskAssessmentRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.knowledge.KnowledgeRetrievalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class StudentAiAssistantService {

    private final StudentIntelligenceService intelligenceService;
    private final StudentRepository studentRepo;
    private final AcademicRiskAssessmentRepository riskRepo;
    private final KnowledgeRetrievalService retrievalService;

    public record StudentAiChatResponse(
            String answer,
            List<String> citations,
            boolean isGrounded
    ) {}

    public record ExplainableRiskResponse(
            Double riskScore,
            String riskLevel,
            String trajectory,
            List<String> factorExplanations,
            String disclaimer
    ) {}

    public record WeeklyFocusPlanResponse(
            List<String> focusItems,
            int totalItemsCount,
            String planRationale
    ) {}

    public StudentAiAssistantService(
            StudentIntelligenceService intelligenceService,
            StudentRepository studentRepo,
            AcademicRiskAssessmentRepository riskRepo,
            KnowledgeRetrievalService retrievalService
    ) {
        this.intelligenceService = intelligenceService;
        this.studentRepo = studentRepo;
        this.riskRepo = riskRepo;
        this.retrievalService = retrievalService;
    }

    /**
     * Scoped grounded syllabus & policy assistant with mandatory citations.
     */
    public StudentAiChatResponse askAssistant(UUID studentId, String question) {
        return askAssistant(studentId, question, false);
    }

    public StudentAiChatResponse askAssistant(UUID studentId, String question, boolean allowKnowledgeRetrieval) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        if (question == null || question.trim().isEmpty()) {
            return new StudentAiChatResponse("Please ask a valid question about your academic courses, attendance, or university policies.", List.of(), false);
        }

        String q = question.toLowerCase();

        // Check if query is about personal attendance
        if (q.contains("attendance") || q.contains("absence") || q.contains("miss")) {
            if (student.getAttendancePercentage() == null) {
                return new StudentAiChatResponse(
                        "Your attendance figure is not available in the student record yet. Please contact the academic office if you believe this is an error.",
                        List.of(),
                        false
                );
            }
            var margins = intelligenceService.getCourseAttendanceMargins(studentId);
            double minThreshold = intelligenceService.getMinimumAttendanceThreshold();
            StringBuilder sb = new StringBuilder();
            sb.append("Your current overall attendance is ").append(student.getAttendancePercentage()).append("%.\n");
            sb.append("Institutional policy requires a minimum of ").append((int) minThreshold).append("% attendance.\n\nCourse status:\n");
            boolean hasCourseData = false;
            for (var m : margins) {
                if (m.attendancePercentage() == null) continue;
                hasCourseData = true;
                sb.append("• ").append(m.courseCode()).append(" (").append(m.courseName()).append("): ")
                        .append(m.attendancePercentage()).append("% — ")
                        .append(m.message()).append("\n");
            }
            if (!hasCourseData) sb.append("Course-level session attendance records are not available yet.\n");
            return new StudentAiChatResponse(
                    sb.toString(),
                    List.of("[Institutional Policy: minimum_attendance_percentage (" + (int) minThreshold + "%)]", "[Your student attendance record]"),
                    true
            );
        }

        // Check if query is about CGPA or grades
        if (q.contains("cgpa") || q.contains("gpa") || q.contains("grade") || q.contains("credit")) {
            var credits = intelligenceService.getCreditCompletion(studentId);
            String cgpaText = student.getCumulativeGpa() == null
                    ? "Your cumulative CGPA is not available in the student record. "
                    : "Your cumulative CGPA is " + student.getCumulativeGpa() + ". ";
            String ans = cgpaText + "You have completed " + credits.completedCredits() +
                    " credits out of " + credits.graduationRequirementCredits() + " required credits (" +
                    credits.completionPercentage() + "% completed). Projected graduation is " + credits.projectedGraduationSemester() + ".";
            return new StudentAiChatResponse(
                    ans,
                    List.of("[Your academic results and credit-completion records]"),
                    true
            );
        }

        // Student/staff AI access stays fail-closed until the knowledge base has an audience policy.
        if (allowKnowledgeRetrieval) {
            try {
                var matches = retrievalService.search(question, 3, 0.40, null, null);
                if (!matches.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    List<String> citations = new ArrayList<>();
                    for (var m : matches) {
                        sb.append(m.content()).append("\n\n");
                        citations.add("[Document: " + m.documentTitle() + " (Section: " + (m.section() != null ? m.section() : "General") + ")]");
                    }
                    return new StudentAiChatResponse(sb.toString().trim(), citations, true);
                }
            } catch (Exception ignored) {}
        }

        return new StudentAiChatResponse(
                "Grounded syllabus/policy information is unavailable for this query. Please consult your academic advisor or course coordinator.",
                List.of(),
                false
        );
    }

    /**
     * Explainable Academic Risk.
     * Deterministic risk factors explained without altering authoritative score.
     */
    public ExplainableRiskResponse explainAcademicRisk(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        AcademicRiskAssessment latest = riskRepo.findFirstByStudentIdOrderByAssessedAtDesc(studentId).orElse(null);

        Double score = latest != null ? latest.getRiskScore() : null;
        String level = latest != null ? latest.getRiskLevel().name() : "UNASSESSED";
        String trajectory = latest != null && latest.getTrend() != null
                ? latest.getTrend().name()
                : latest == null ? "INSUFFICIENT_HISTORY" : "UNAVAILABLE";

        List<String> explanations = new ArrayList<>();
        if (student.getCumulativeGpa() != null) {
            explanations.add("Recorded cumulative GPA: " + student.getCumulativeGpa() + ".");
        }
        if (student.getAttendancePercentage() != null) {
            explanations.add("Recorded attendance: " + student.getAttendancePercentage() + "%.");
        }
        if (latest == null) {
            explanations.add("No formal academic risk assessment is available yet.");
        }

        return new ExplainableRiskResponse(
                score,
                level,
                trajectory,
                explanations,
                "AI provides explanatory narrative only. Authoritative risk status is deterministically computed from ERP records."
        );
    }

    /**
     * Weekly Focus Planner (maximum 5 items).
     */
    public WeeklyFocusPlanResponse getWeeklyFocusPlan(UUID studentId) {
        var overview = intelligenceService.getDashboardOverview(studentId, null);
        List<String> items = overview.focusItems();

        return new WeeklyFocusPlanResponse(
                items,
                items.size(),
                "Deterministic priority synthesis based on timetable slots, attendance margins, fee schedules, and assessment dates."
        );
    }
}
