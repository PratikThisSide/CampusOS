package com.campus.erp.exam;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class MarksEntryService {

    private static final Logger log = LoggerFactory.getLogger(MarksEntryService.class);

    private final ExamRepository examRepo;
    private final ExamRegistrationRepository registrationRepo;
    private final ExamResultRepository resultRepo;
    private final ExamResultAuditRepository auditRepo;
    private final StudentRepository studentRepo;
    private final GradingService gradingService;
    private final UserRepository userRepo;
    private final AuthorizationService authService;
    private final AcademicScopeService academicScopeService;

    public MarksEntryService(
            ExamRepository examRepo,
            ExamRegistrationRepository registrationRepo,
            ExamResultRepository resultRepo,
            ExamResultAuditRepository auditRepo,
            StudentRepository studentRepo,
            GradingService gradingService,
            UserRepository userRepo,
            AuthorizationService authService,
            AcademicScopeService academicScopeService
    ) {
        this.examRepo = examRepo;
        this.registrationRepo = registrationRepo;
        this.resultRepo = resultRepo;
        this.auditRepo = auditRepo;
        this.studentRepo = studentRepo;
        this.gradingService = gradingService;
        this.userRepo = userRepo;
        this.authService = authService;
        this.academicScopeService = academicScopeService;
    }

    public List<MarksEntryRowDTO> getMarksGrid(UUID examId) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));
        academicScopeService.checkCourseAccess(exam.getCourse().getId());

        List<ExamRegistration> registrations = registrationRepo.findByExamIdWithStudent(examId);
        List<ExamResult> existingResults = resultRepo.findByExamIdWithStudent(examId);

        Map<UUID, ExamResult> resultMap = new HashMap<>();
        for (ExamResult r : existingResults) {
            resultMap.put(r.getStudent().getId(), r);
        }

        List<MarksEntryRowDTO> rows = new ArrayList<>();
        for (ExamRegistration reg : registrations) {
            Student s = reg.getStudent();
            MarksEntryRowDTO row = new MarksEntryRowDTO();
            row.setStudentId(s.getId());
            row.setEnrollmentNo(s.getEnrollmentNo());
            row.setStudentName(s.getFirstName() + " " + s.getLastName());
            row.setMaxMarks(exam.getMaxMarks());

            ExamResult res = resultMap.get(s.getId());
            if (res != null) {
                row.setMarksObtained(res.getMarksObtained());
                row.setResultStatus(res.getResultStatus());
                row.setRemarks(res.getRemarks());
            } else {
                row.setResultStatus(ResultStatus.PASS);
            }
            rows.add(row);
        }

        return rows;
    }

    @Transactional
    public List<ExamResultDTO> submitBatchMarks(UUID examId, BatchMarksEntryRequest req) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));
        academicScopeService.checkCourseAccess(exam.getCourse().getId());

        if (exam.getStatus() == ExamStatus.LOCKED) {
            throw new IllegalStateException("Exam is LOCKED and strictly immutable.");
        }
        if (exam.getStatus() == ExamStatus.SUBMITTED ||
            exam.getStatus() == ExamStatus.UNDER_REVIEW ||
            exam.getStatus() == ExamStatus.APPROVED) {
            throw new IllegalStateException("Cannot enter marks while exam is in " + exam.getStatus() + " status. Request marks correction first.");
        }
        if (exam.getStatus() == ExamStatus.PUBLISHED && !authService.isAdminOrPrincipal()) {
            throw new IllegalStateException("Published exam results cannot be modified without Admin authority");
        }

        User actor = null;
        String actorUsername = "system";
        try {
            actor = userRepo.findById(authService.getCurrentUserId()).orElse(null);
            actorUsername = authService.getCurrentUser().getUsername();
        } catch (Exception ignored) {}

        List<ExamResultDTO> savedResults = new ArrayList<>();
        double maxMarks = exam.getMaxMarks() != null ? exam.getMaxMarks() : 100.0;
        double passingMarks = exam.getPassingMarks() != null ? exam.getPassingMarks() : 40.0;

        for (MarksEntryRowDTO row : req.getRows()) {
            if (row.getStudentId() == null) continue;

            Student student = studentRepo.findById(row.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + row.getStudentId()));
            if (registrationRepo.findByExamIdAndStudentId(examId, student.getId()).isEmpty()) {
                throw new ValidationException("Student is not registered for this exam");
            }

            Double marks = row.getMarksObtained();
            ResultStatus status = row.getResultStatus() != null ? row.getResultStatus() : ResultStatus.PASS;

            // Validate marks range
            if (status != ResultStatus.ABSENT && marks != null) {
                if (marks < 0.0) {
                    throw new IllegalArgumentException("Marks cannot be negative for student " + student.getEnrollmentNo());
                }
                if (marks > maxMarks) {
                    throw new IllegalArgumentException("Marks (" + marks + ") cannot exceed maximum marks (" + maxMarks + ") for student " + student.getEnrollmentNo());
                }
            }

            if (status == ResultStatus.ABSENT) {
                marks = 0.0;
            } else if (marks != null) {
                if (marks < passingMarks && status == ResultStatus.PASS) {
                    status = ResultStatus.FAIL;
                } else if (marks >= passingMarks && status == ResultStatus.FAIL) {
                    status = ResultStatus.PASS;
                }
            }

            Double percentage = (status == ResultStatus.ABSENT || marks == null) ? 0.0 : gradingService.calculatePercentage(marks, maxMarks);
            GradingPolicy policy = gradingService.resolveGradingPolicy(percentage, status);

            Optional<ExamResult> existingOpt = resultRepo.findByExamIdAndStudentId(examId, student.getId());
            ExamResult result = existingOpt.orElse(new ExamResult());

            Double oldMarks = result.getMarksObtained();
            String oldGrade = result.getGrade();

            result.setExam(exam);
            result.setStudent(student);
            result.setMarksObtained(marks);
            result.setMaxMarks(maxMarks);
            result.setPercentage(percentage);
            result.setGrade(policy.getGrade());
            result.setGradePoint(policy.getGradePoint());
            result.setResultStatus(status);
            result.setRemarks(row.getRemarks());
            result.setEnteredBy(actor);

            ExamResult saved = resultRepo.save(result);
            savedResults.add(ExamResultDTO.fromEntity(saved));

            // Log audit trail if changed
            if (existingOpt.isPresent() && (!Objects.equals(oldMarks, marks) || !Objects.equals(oldGrade, policy.getGrade()))) {
                ExamResultAudit audit = new ExamResultAudit();
                audit.setResult(saved);
                audit.setExam(exam);
                audit.setStudent(student);
                audit.setActorUser(actor);
                audit.setActorUsername(actorUsername);
                audit.setAction("MARKS_UPDATED");
                audit.setOldMarks(oldMarks);
                audit.setNewMarks(marks);
                audit.setOldGrade(oldGrade);
                audit.setNewGrade(policy.getGrade());
                audit.setReason(req.getAuditReason() != null ? req.getAuditReason() : "Batch marks update");
                auditRepo.save(audit);
            }
        }

        // Auto transition exam status to RESULT_PROCESSING if completed or ongoing
        if (exam.getStatus() == ExamStatus.ONGOING || exam.getStatus() == ExamStatus.COMPLETED) {
            exam.setStatus(ExamStatus.RESULT_PROCESSING);
            examRepo.save(exam);
        }

        log.info("Batch marks saved for exam {}: count={}", examId, savedResults.size());
        return savedResults;
    }
}
