package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ValidationException;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class ResultPublicationService {

    private static final Logger log = LoggerFactory.getLogger(ResultPublicationService.class);

    private final ExamRepository examRepo;
    private final ExamResultRepository resultRepo;
    private final StudentSemesterGpaRepository gpaRepo;
    private final StudentRepository studentRepo;
    private final AcademicTermRepository termRepo;
    private final GpaCalculationService gpaCalculationService;
    private final AuthorizationService authService;
    private final AcademicScopeService academicScopeService;
    private final UserRepository userRepo;
    private final PdfTranscriptService pdfTranscriptService;

    public ResultPublicationService(
            ExamRepository examRepo,
            ExamResultRepository resultRepo,
            StudentSemesterGpaRepository gpaRepo,
            StudentRepository studentRepo,
            AcademicTermRepository termRepo,
            GpaCalculationService gpaCalculationService,
            AuthorizationService authService,
            AcademicScopeService academicScopeService,
            UserRepository userRepo,
            PdfTranscriptService pdfTranscriptService
    ) {
        this.examRepo = examRepo;
        this.resultRepo = resultRepo;
        this.gpaRepo = gpaRepo;
        this.studentRepo = studentRepo;
        this.termRepo = termRepo;
        this.gpaCalculationService = gpaCalculationService;
        this.authService = authService;
        this.academicScopeService = academicScopeService;
        this.userRepo = userRepo;
        this.pdfTranscriptService = pdfTranscriptService;
    }

    public ExamDTO processResults(UUID examId) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));

        if (exam.getStatus() == ExamStatus.LOCKED) {
            throw new IllegalStateException("Exam is permanently LOCKED and strictly immutable.");
        }

        List<ExamResult> results = resultRepo.findByExamIdWithStudent(examId);
        if (results.isEmpty()) {
            throw new ValidationException("Cannot process results: no marks have been entered for this exam.");
        }

        exam.setStatus(ExamStatus.RESULT_PROCESSING);
        exam.setUpdatedAt(Instant.now());
        Exam savedExam = examRepo.save(exam);

        log.info("Exam results successfully PROCESSED for exam {}. Total results: {}", examId, results.size());
        return ExamDTO.fromEntity(savedExam, (long) results.size());
    }

    public ExamDTO publishResults(UUID examId) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));

        if (exam.getStatus() == ExamStatus.LOCKED) {
            throw new IllegalStateException("Exam is permanently LOCKED and strictly immutable.");
        }
        if (exam.getStatus() != ExamStatus.APPROVED && exam.getStatus() != ExamStatus.RESULT_PROCESSING) {
            throw new IllegalStateException("Cannot publish results: exam must be in APPROVED or RESULT_PROCESSING status. Current status: " + exam.getStatus());
        }

        List<ExamResult> results = resultRepo.findByExamIdWithStudent(examId);
        if (results.isEmpty()) {
            throw new ValidationException("Cannot publish results: no marks have been recorded.");
        }

        Instant now = Instant.now();
        for (ExamResult r : results) {
            r.setPublishedAt(now);
            resultRepo.save(r);
        }

        exam.setStatus(ExamStatus.PUBLISHED);
        exam.setUpdatedAt(now);
        Exam savedExam = examRepo.save(exam);

        AcademicTerm term = exam.getAcademicTerm();
        Set<UUID> studentIds = new HashSet<>();
        for (ExamResult r : results) {
            studentIds.add(r.getStudent().getId());
        }

        for (UUID studentId : studentIds) {
            try {
                gpaCalculationService.calculateAndSaveStudentTermGpa(studentId, term.getId());
            } catch (Exception e) {
                log.error("Failed to recalculate GPA for student {}: {}", studentId, e.getMessage());
            }
        }

        log.info("Exam results successfully PUBLISHED for exam {}. Recalculated GPAs for {} students.", examId, studentIds.size());
        return ExamDTO.fromEntity(savedExam, (long) results.size());
    }

    @Transactional(readOnly = true)
    public StudentTranscriptDTO getStudentTranscript(UUID studentId) {
        academicScopeService.checkStudentAccess(studentId);

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        List<ExamResult> publishedResults = resultRepo.findPublishedResultsByStudentId(studentId);
        List<StudentSemesterGpa> gpaSnapshots = gpaRepo.findByStudentIdOrderByTerm(studentId);

        Map<UUID, SemesterResultDTO> semesterMap = new LinkedHashMap<>();
        Map<UUID, StudentSemesterGpa> snapshotMap = new HashMap<>();
        for (StudentSemesterGpa gpa : gpaSnapshots) {
            snapshotMap.put(gpa.getAcademicTerm().getId(), gpa);
        }

        int totalCredits = 0;
        int totalPassed = 0;
        int totalFailed = 0;

        for (ExamResult r : publishedResults) {
            AcademicTerm term = r.getExam().getAcademicTerm();
            SemesterResultDTO sem = semesterMap.computeIfAbsent(term.getId(), k -> {
                SemesterResultDTO s = new SemesterResultDTO();
                s.setAcademicTermId(term.getId());
                s.setTermName(term.getTermName());
                StudentSemesterGpa snap = snapshotMap.get(term.getId());
                if (snap != null) {
                    s.setSemester(snap.getSemester());
                    s.setTotalCredits(snap.getTotalCredits());
                    s.setEarnedCredits(snap.getEarnedCredits());
                    s.setSgpa(snap.getSgpa());
                    s.setCgpa(snap.getCgpa());
                    s.setTotalCourses(snap.getTotalCourses());
                    s.setPassedCourses(snap.getPassedCourses());
                    s.setFailedCourses(snap.getFailedCourses());
                    s.setStanding(snap.getStanding());
                }
                return s;
            });

            CourseResultSummaryDTO courseDto = new CourseResultSummaryDTO();
            courseDto.setExamId(r.getExam().getId());
            courseDto.setExamTitle(r.getExam().getTitle());
            courseDto.setExamType(r.getExam().getExamType());
            courseDto.setCourseId(r.getExam().getCourse().getId());
            courseDto.setCourseCode(r.getExam().getCourse().getCode());
            courseDto.setCourseName(r.getExam().getCourse().getName());
            int credits = r.getExam().getCourse().getCredits() != null ? r.getExam().getCourse().getCredits() : 3;
            courseDto.setCredits(credits);
            courseDto.setMarksObtained(r.getMarksObtained());
            courseDto.setMaxMarks(r.getMaxMarks());
            courseDto.setPercentage(r.getPercentage());
            courseDto.setGrade(r.getGrade());
            courseDto.setGradePoint(r.getGradePoint());
            courseDto.setResultStatus(r.getResultStatus());
            courseDto.setRemarks(r.getRemarks());

            sem.getCourseResults().add(courseDto);

            if (r.getResultStatus() == ResultStatus.PASS) {
                totalCredits += credits;
                totalPassed++;
            } else {
                totalFailed++;
            }
        }

        StudentTranscriptDTO transcript = new StudentTranscriptDTO();
        transcript.setStudentId(student.getId());
        transcript.setEnrollmentNo(student.getEnrollmentNo());
        transcript.setStudentName(student.getFirstName() + " " + student.getLastName());
        if (student.getDepartment() != null) {
            transcript.setDepartmentName(student.getDepartment().getName());
        }
        transcript.setCurrentSemester(student.getSemester());
        transcript.setCurrentSemesterGpa(student.getCurrentSemesterGpa() != null ? student.getCurrentSemesterGpa() : 0.0);
        transcript.setCumulativeGpa(student.getCumulativeGpa() != null ? student.getCumulativeGpa() : 0.0);
        transcript.setTotalCompletedCredits(totalCredits);
        transcript.setTotalCompletedCourses(totalPassed);
        transcript.setTotalFailedCourses(totalFailed);
        transcript.setOverallStanding(gpaCalculationService.determineStanding(
                transcript.getCumulativeGpa(),
                totalFailed
        ));
        transcript.setSemesters(new ArrayList<>(semesterMap.values()));

        List<String> insights = new ArrayList<>();
        if (transcript.getCumulativeGpa() >= 8.5) {
            insights.add("Outstanding academic performance. Consistently maintains First Class with Distinction.");
        } else if (transcript.getCumulativeGpa() >= 7.0) {
            insights.add("Solid academic trajectory. Strong performance in core theoretical and applied modules.");
        } else if (transcript.getCumulativeGpa() < 5.5) {
            insights.add("Academic attention required: Current CGPA indicates risk of probation.");
        }

        if (totalFailed > 0) {
            insights.add("Detected " + totalFailed + " backlog(s) requiring re-examination in upcoming cycle.");
        } else {
            insights.add("Clean academic record with 100% course clearance rate.");
        }
        transcript.setAiPerformanceInsights(insights);

        return transcript;
    }

    @Transactional(readOnly = true)
    public byte[] getStudentTranscriptPdf(UUID studentId) {
        StudentTranscriptDTO transcript = getStudentTranscript(studentId);
        return pdfTranscriptService.generateTranscriptPdf(transcript);
    }
}
