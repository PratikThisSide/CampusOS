package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.assessment.AssessmentScheme;
import com.campus.erp.academic.assessment.AssessmentSchemeRepository;
import com.campus.erp.academic.assessment.StudentAssessmentMark;
import com.campus.erp.academic.assessment.StudentAssessmentMarkRepository;
import com.campus.erp.ai.agent.AiEvent;
import com.campus.erp.ai.agent.AiEventService;
import com.campus.erp.ai.agent.AiEventSeverity;
import com.campus.erp.ai.agent.AiEventType;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.course.Course;
import com.campus.erp.faculty.FacultyCourseAssignmentRepository;
import com.campus.erp.notification.NotificationService;
import com.campus.erp.notification.NotificationType;
import com.campus.erp.student.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class ResultWorkflowService {

    private static final Logger log = LoggerFactory.getLogger(ResultWorkflowService.class);

    private final ExamRepository examRepo;
    private final ExamRegistrationRepository registrationRepo;
    private final ExamResultRepository resultRepo;
    private final ExamResultAuditRepository auditRepo;
    private final GradingService gradingService;
    private final AcademicResultCalculationService calculationService;
    private final AcademicProgressionService progressionService;
    private final AcademicAnomalyDetector anomalyDetector;
    private final AiEventService aiEventService;
    private final NotificationService notificationService;
    private final FacultyCourseAssignmentRepository assignmentRepo;
    private final UserRepository userRepo;
    private final AuthorizationService authService;
    private final AssessmentSchemeRepository schemeRepo;
    private final StudentAssessmentMarkRepository markRepo;

    public ResultWorkflowService(
            ExamRepository examRepo,
            ExamRegistrationRepository registrationRepo,
            ExamResultRepository resultRepo,
            ExamResultAuditRepository auditRepo,
            GradingService gradingService,
            AcademicResultCalculationService calculationService,
            AcademicProgressionService progressionService,
            AcademicAnomalyDetector anomalyDetector,
            AiEventService aiEventService,
            NotificationService notificationService,
            FacultyCourseAssignmentRepository assignmentRepo,
            UserRepository userRepo,
            AuthorizationService authService,
            AssessmentSchemeRepository schemeRepo,
            StudentAssessmentMarkRepository markRepo
    ) {
        this.examRepo = examRepo;
        this.registrationRepo = registrationRepo;
        this.resultRepo = resultRepo;
        this.auditRepo = auditRepo;
        this.gradingService = gradingService;
        this.calculationService = calculationService;
        this.progressionService = progressionService;
        this.anomalyDetector = anomalyDetector;
        this.aiEventService = aiEventService;
        this.notificationService = notificationService;
        this.assignmentRepo = assignmentRepo;
        this.userRepo = userRepo;
        this.authService = authService;
        this.schemeRepo = schemeRepo;
        this.markRepo = markRepo;
    }

    public ExamDTO executeWorkflowAction(ResultWorkflowActionRequest req) {
        Exam exam = examRepo.findByIdWithDetails(req.examId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + req.examId()));

        if (exam.getStatus() == ExamStatus.LOCKED) {
            throw new IllegalStateException("Exam is permanently LOCKED and strictly immutable across all operations and roles.");
        }

        String action = req.action().toUpperCase().trim();
        User currentUser = getCurrentUser();
        String username = currentUser != null ? currentUser.getUsername() : "system";

        switch (action) {
            case "CALCULATE":
                return handleCalculate(exam, currentUser);
            case "SUBMIT":
                return handleSubmit(exam, currentUser);
            case "APPROVE":
                return handleApprove(exam, currentUser);
            case "REJECT":
            case "REQUEST_CORRECTION":
                return handleRejectOrCorrection(exam, currentUser, req.reason());
            case "PUBLISH":
                return handlePublish(exam, currentUser);
            case "LOCK":
                return handleLock(exam, currentUser, req.reason());
            default:
                throw new ValidationException("Unsupported result workflow action: " + action);
        }
    }

    private ExamDTO handleCalculate(Exam exam, User user) {
        if (exam.getStatus() == ExamStatus.SUBMITTED ||
            exam.getStatus() == ExamStatus.APPROVED ||
            exam.getStatus() == ExamStatus.PUBLISHED) {
            throw new IllegalStateException("Cannot recalculate results while exam is in " + exam.getStatus() + " status. Request marks correction first.");
        }

        List<ExamRegistration> registrations = registrationRepo.findByExamIdWithStudent(exam.getId());
        List<ExamResult> existingResults = resultRepo.findByExamIdWithStudent(exam.getId());

        Map<UUID, ExamResult> resultMap = new HashMap<>();
        for (ExamResult r : existingResults) {
            resultMap.put(r.getStudent().getId(), r);
        }

        // Performance Optimization: Batch fetch active scheme and component marks in 2 queries
        AssessmentScheme scheme = schemeRepo.findActiveSchemeByCourseAndTerm(exam.getCourse().getId(), exam.getAcademicTerm().getId()).orElse(null);
        List<StudentAssessmentMark> allCourseMarks = markRepo.findByCourseIdAndAcademicTermId(exam.getCourse().getId(), exam.getAcademicTerm().getId());
        Map<UUID, List<StudentAssessmentMark>> studentMarksMap = new HashMap<>();
        for (StudentAssessmentMark m : allCourseMarks) {
            studentMarksMap.computeIfAbsent(m.getStudent().getId(), k -> new ArrayList<>()).add(m);
        }

        List<ExamResult> toSave = new ArrayList<>();

        for (ExamRegistration reg : registrations) {
            Student student = reg.getStudent();
            ExamResult result = resultMap.get(student.getId());

            List<StudentAssessmentMark> studentMarks = studentMarksMap.getOrDefault(student.getId(), Collections.emptyList());
            Double componentPercentage = calculationService.calculateCourseScore(scheme, studentMarks);

            Double finalMarks = result != null ? result.getMarksObtained() : null;
            Double maxMarks = exam.getMaxMarks() != null ? exam.getMaxMarks() : 100.0;
            Double percentage = componentPercentage;

            if (percentage != null && finalMarks == null) {
                finalMarks = Math.round((percentage / 100.0) * maxMarks * 10.0) / 10.0;
            } else if (finalMarks != null && percentage == null) {
                percentage = gradingService.calculatePercentage(finalMarks, maxMarks);
            }

            ResultStatus status = ResultStatus.PASS;
            if (percentage == null || percentage < exam.getPassingMarks()) {
                status = ResultStatus.FAIL;
            }

            GradingPolicy policy = gradingService.resolveGradingPolicy(percentage, status);

            if (result == null) {
                result = new ExamResult();
                result.setExam(exam);
                result.setStudent(student);
                result.setMaxMarks(maxMarks);
                result.setMarksObtained(finalMarks);
                result.setEnteredBy(user);
            } else {
                result.setMarksObtained(finalMarks);
                result.setMaxMarks(maxMarks);
            }

            result.setPercentage(percentage);
            result.setGrade(policy.getGrade());
            result.setGradePoint(policy.getGradePoint());
            result.setResultStatus(status);
            toSave.add(result);
        }

        resultRepo.saveAll(toSave);

        // Run deterministic anomaly detection
        List<AcademicAnomaly> anomalies = anomalyDetector.detectAnomalies(exam);
        if (!anomalies.isEmpty()) {
            exam.setStatus(ExamStatus.UNDER_REVIEW);
            aiEventService.publishEvent(
                    AiEventType.RESULT_ANOMALY_DETECTED,
                    "ACADEMIC_RESULTS_SERVICE",
                    AiEventSeverity.HIGH,
                    "EXAM",
                    exam.getId(),
                    "EXAM_ANOMALY_" + exam.getId() + "_" + System.currentTimeMillis(),
                    "{\"anomaliesCount\":" + anomalies.size() + ",\"examId\":\"" + exam.getId() + "\"}"
            );
        } else {
            exam.setStatus(ExamStatus.CALCULATED);
            aiEventService.publishEvent(
                    AiEventType.RESULT_CALCULATION_COMPLETED,
                    "ACADEMIC_RESULTS_SERVICE",
                    AiEventSeverity.LOW,
                    "EXAM",
                    exam.getId(),
                    "EXAM_CALC_" + exam.getId() + "_" + System.currentTimeMillis(),
                    "{\"calculatedCount\":" + toSave.size() + "}"
            );
        }

        exam.setUpdatedAt(Instant.now());
        Exam saved = examRepo.save(exam);
        recordAudit(saved, null, user, "RESULT_CALCULATED", "Deterministic results calculated for " + toSave.size() + " students.");
        return ExamDTO.fromEntity(saved, (long) toSave.size());
    }

    private ExamDTO handleSubmit(Exam exam, User user) {
        verifyFacultyCourseScope(exam, user);

        if (exam.getStatus() != ExamStatus.CALCULATED) {
            throw new IllegalStateException("Exam must be in CALCULATED status before submission for review. Current status: " + exam.getStatus());
        }

        exam.setStatus(ExamStatus.SUBMITTED);
        exam.setUpdatedAt(Instant.now());
        Exam saved = examRepo.save(exam);

        aiEventService.publishEvent(
                AiEventType.RESULT_SUBMITTED,
                "ACADEMIC_RESULTS_SERVICE",
                AiEventSeverity.MEDIUM,
                "EXAM",
                exam.getId(),
                "EXAM_SUBMIT_" + exam.getId() + "_" + System.currentTimeMillis(),
                "{\"courseCode\":\"" + exam.getCourse().getCode() + "\"}"
        );

        recordAudit(saved, null, user, "RESULT_SUBMITTED", "Results submitted for departmental review.");
        return ExamDTO.fromEntity(saved, (long) resultRepo.countByExamId(exam.getId()));
    }

    private ExamDTO handleApprove(Exam exam, User user) {
        verifyHodOrAdminRole();

        if (exam.getStatus() != ExamStatus.SUBMITTED) {
            throw new IllegalStateException("Exam results must be in SUBMITTED status before approval. Current status: " + exam.getStatus());
        }

        exam.setStatus(ExamStatus.APPROVED);
        exam.setUpdatedAt(Instant.now());
        Exam saved = examRepo.save(exam);

        aiEventService.publishEvent(
                AiEventType.RESULT_APPROVED,
                "ACADEMIC_RESULTS_SERVICE",
                AiEventSeverity.LOW,
                "EXAM",
                exam.getId(),
                "EXAM_APPROVE_" + exam.getId() + "_" + System.currentTimeMillis(),
                "{\"approvedBy\":\"" + (user != null ? user.getUsername() : "system") + "\"}"
        );

        recordAudit(saved, null, user, "RESULT_APPROVED", "Exam results officially approved by department/dean.");
        return ExamDTO.fromEntity(saved, (long) resultRepo.countByExamId(exam.getId()));
    }

    private ExamDTO handleRejectOrCorrection(Exam exam, User user, String reason) {
        verifyHodOrAdminRole();

        if (exam.getStatus() != ExamStatus.SUBMITTED && exam.getStatus() != ExamStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Correction/rejection can only be requested for SUBMITTED or UNDER_REVIEW exams. Current status: " + exam.getStatus());
        }

        exam.setStatus(ExamStatus.DRAFT);
        exam.setUpdatedAt(Instant.now());
        Exam saved = examRepo.save(exam);

        String msg = reason != null ? reason : "Marks revision / correction requested by reviewer.";
        aiEventService.publishEvent(
                AiEventType.RESULT_CORRECTION_REQUESTED,
                "ACADEMIC_RESULTS_SERVICE",
                AiEventSeverity.MEDIUM,
                "EXAM",
                exam.getId(),
                "EXAM_CORRECT_" + exam.getId() + "_" + System.currentTimeMillis(),
                "{\"reason\":\"" + msg + "\"}"
        );

        recordAudit(saved, null, user, "RESULT_CORRECTION_REQUESTED", msg);
        return ExamDTO.fromEntity(saved, (long) resultRepo.countByExamId(exam.getId()));
    }

    private ExamDTO handlePublish(Exam exam, User user) {
        verifyHodOrAdminRole();

        if (exam.getStatus() != ExamStatus.APPROVED) {
            throw new IllegalStateException("Exam results must be APPROVED by HOD/Admin before publication. Current status: " + exam.getStatus());
        }

        List<ExamResult> results = resultRepo.findByExamIdWithStudent(exam.getId());
        if (results.isEmpty()) {
            throw new ValidationException("Cannot publish results: no marks recorded for this exam.");
        }

        Instant now = Instant.now();
        for (ExamResult r : results) {
            r.setPublishedAt(now);
            resultRepo.save(r);

            // Re-evaluate progression for student
            try {
                progressionService.evaluateAndPersistProgression(r.getStudent().getId(), exam.getAcademicTerm().getId());
            } catch (Exception ex) {
                log.warn("Failed to update progression for student {}: {}", r.getStudent().getId(), ex.getMessage());
            }

            // Send notification to student
            try {
                notificationService.sendNotification(
                        r.getStudent().getId(),
                        r.getStudent().getEmail(),
                        "STUDENT",
                        "Official Exam Result Published",
                        "Your results for " + exam.getCourse().getCode() + " (" + exam.getTitle() + ") are now officially published. Grade: " + (r.getGrade() != null ? r.getGrade() : "N/A"),
                        NotificationType.ACADEMIC_ALERT,
                        "EXAM_RESULT",
                        r.getId()
                );
            } catch (Exception ex) {
                log.warn("Failed to notify student {}: {}", r.getStudent().getId(), ex.getMessage());
            }
        }

        exam.setStatus(ExamStatus.PUBLISHED);
        exam.setUpdatedAt(now);
        Exam saved = examRepo.save(exam);

        aiEventService.publishEvent(
                AiEventType.EXAM_RESULT_PUBLISHED,
                "ACADEMIC_RESULTS_SERVICE",
                AiEventSeverity.LOW,
                "EXAM",
                exam.getId(),
                "EXAM_PUB_" + exam.getId() + "_" + System.currentTimeMillis(),
                "{\"publishedCount\":" + results.size() + "}"
        );

        recordAudit(saved, null, user, "RESULT_PUBLISHED", "Official results published and broadcasted to enrolled students.");
        return ExamDTO.fromEntity(saved, (long) results.size());
    }

    private ExamDTO handleLock(Exam exam, User user, String reason) {
        verifyAdminRole();

        if (exam.getStatus() != ExamStatus.PUBLISHED) {
            throw new IllegalStateException("Only officially PUBLISHED examinations can be transitioned to LOCKED status. Current status: " + exam.getStatus());
        }

        exam.setStatus(ExamStatus.LOCKED);
        exam.setUpdatedAt(Instant.now());
        Exam saved = examRepo.save(exam);

        // Cascade permanent lock to all component marks for this course and term
        List<StudentAssessmentMark> courseMarks = markRepo.findByCourseIdAndAcademicTermId(exam.getCourse().getId(), exam.getAcademicTerm().getId());
        for (StudentAssessmentMark m : courseMarks) {
            m.setStatus(StudentAssessmentMark.AssessmentMarkStatus.LOCKED);
        }
        markRepo.saveAll(courseMarks);

        String msg = reason != null ? reason : "Exam records permanently locked following institutional review deadline.";
        aiEventService.publishEvent(
                AiEventType.RESULT_LOCKED,
                "ACADEMIC_RESULTS_SERVICE",
                AiEventSeverity.LOW,
                "EXAM",
                exam.getId(),
                "EXAM_LOCK_" + exam.getId() + "_" + System.currentTimeMillis(),
                "{\"lockedBy\":\"" + (user != null ? user.getUsername() : "admin") + "\"}"
        );

        recordAudit(saved, null, user, "RESULT_LOCKED", msg);
        return ExamDTO.fromEntity(saved, (long) resultRepo.countByExamId(exam.getId()));
    }

    private void verifyFacultyCourseScope(Exam exam, User user) {
        if (user != null && "FACULTY".equalsIgnoreCase(user.getRole().name())) {
            UUID facultyId = user.getFacultyId();
            if (facultyId == null) {
                throw new org.springframework.security.access.AccessDeniedException("Faculty profile not linked to user account");
            }
            Set<UUID> assignedCourses = assignmentRepo.findActiveCourseIdsByFacultyId(facultyId);
            if (!assignedCourses.contains(exam.getCourse().getId())) {
                throw new org.springframework.security.access.AccessDeniedException("Faculty is not assigned to course " + exam.getCourse().getCode());
            }
        }
    }

    private void verifyHodOrAdminRole() {
        String role = getCurrentUserRole();
        if (!"ADMIN".equalsIgnoreCase(role) && !"HOD".equalsIgnoreCase(role) && !"PRINCIPAL".equalsIgnoreCase(role)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: only HOD, Principal, or Admin can execute this workflow step");
        }
    }

    private void verifyAdminRole() {
        String role = getCurrentUserRole();
        if (!"ADMIN".equalsIgnoreCase(role) && !"PRINCIPAL".equalsIgnoreCase(role)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: only Admin or Principal can LOCK academic results");
        }
    }

    private User getCurrentUser() {
        try {
            return userRepo.findById(authService.getCurrentUserId()).orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String getCurrentUserRole() {
        try {
            return authService.getCurrentUser().getRole().name();
        } catch (Exception ignored) {
            return "ANONYMOUS";
        }
    }

    private void recordAudit(Exam exam, Student student, User actor, String action, String reason) {
        try {
            ExamResultAudit audit = new ExamResultAudit();
            audit.setExam(exam);
            audit.setStudent(student);
            audit.setActorUser(actor);
            audit.setActorUsername(actor != null ? actor.getUsername() : "system");
            audit.setAction(action);
            audit.setReason(reason);
            auditRepo.save(audit);
        } catch (Exception ex) {
            log.warn("Failed to persist audit entry for exam {}: {}", exam != null ? exam.getId() : "none", ex.getMessage());
        }
    }
}
