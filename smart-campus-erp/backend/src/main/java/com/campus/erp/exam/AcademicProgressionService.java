package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AcademicProgressionService {

    private static final Logger log = LoggerFactory.getLogger(AcademicProgressionService.class);

    private final AcademicProgressionRepository progressionRepo;
    private final StudentRepository studentRepo;
    private final AcademicTermRepository termRepo;
    private final ExamResultRepository examResultRepo;
    private final AcademicResultCalculationService resultCalculationService;

    public AcademicProgressionService(
            AcademicProgressionRepository progressionRepo,
            StudentRepository studentRepo,
            AcademicTermRepository termRepo,
            ExamResultRepository examResultRepo,
            AcademicResultCalculationService resultCalculationService
    ) {
        this.progressionRepo = progressionRepo;
        this.studentRepo = studentRepo;
        this.termRepo = termRepo;
        this.examResultRepo = examResultRepo;
        this.resultCalculationService = resultCalculationService;
    }

    @Transactional(readOnly = true)
    public List<AcademicProgressionDTO> getStudentProgressionHistory(UUID studentId) {
        return progressionRepo.findLatestByStudentId(studentId).stream()
                .map(AcademicProgressionDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<AcademicProgressionDTO> getLatestStudentProgression(UUID studentId) {
        List<AcademicProgression> list = progressionRepo.findLatestByStudentId(studentId);
        return list.isEmpty() ? Optional.empty() : Optional.of(AcademicProgressionDTO.fromEntity(list.get(0)));
    }

    /**
     * Evaluates and records authoritative progression standing deterministically based on institutional rules.
     */
    public AcademicProgressionDTO evaluateAndPersistProgression(UUID studentId, UUID academicTermId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        AcademicTerm term = termRepo.findById(academicTermId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic term not found: " + academicTermId));

        int semester = student.getSemester() != null ? student.getSemester() : 1;
        int standardCreditsPerSemester = 20;
        int expectedCredits = semester * standardCreditsPerSemester;

        // Fetch all exam results for student
        List<ExamResult> allResults = examResultRepo.findPublishedResultsByStudentId(studentId);

        int earnedCredits = 0;
        int activeBacklogs = 0;

        for (ExamResult r : allResults) {
            int credits = (r.getExam().getCourse() != null && r.getExam().getCourse().getCredits() != null)
                    ? r.getExam().getCourse().getCredits() : 3;

            if (r.getResultStatus() == ResultStatus.PASS) {
                earnedCredits += credits;
            } else if (r.getResultStatus() == ResultStatus.FAIL || r.getResultStatus() == ResultStatus.REAPPEAR) {
                activeBacklogs++;
            }
        }

        double cgpa = resultCalculationService.calculateCgpa(studentId);

        // Deterministic progression rule evaluation
        AcademicProgression.ProgressionStatus status;
        String remarks;

        if (activeBacklogs == 0 && cgpa >= 5.0) {
            status = AcademicProgression.ProgressionStatus.ELIGIBLE;
            remarks = "Eligible to advance to next semester. Clear academic record.";
        } else if (activeBacklogs <= 2 && cgpa >= 4.5) {
            status = AcademicProgression.ProgressionStatus.CONDITIONALLY_ELIGIBLE;
            remarks = "Conditionally eligible with " + activeBacklogs + " backlog course(s). Must clear backlogs in remedial term.";
        } else if (activeBacklogs <= 4 || cgpa < 4.5) {
            status = AcademicProgression.ProgressionStatus.AT_RISK;
            remarks = "Academic standing AT RISK (" + activeBacklogs + " backlogs, CGPA: " + cgpa + "). Faculty mentoring and academic counseling mandated.";
        } else {
            status = AcademicProgression.ProgressionStatus.NOT_ELIGIBLE;
            remarks = "Not eligible for promotion (" + activeBacklogs + " backlogs exceeds maximum threshold). Must repeat semester.";
        }

        Optional<AcademicProgression> existingOpt = progressionRepo.findByStudentIdAndAcademicTermId(studentId, academicTermId);
        AcademicProgression progression;
        if (existingOpt.isPresent()) {
            progression = existingOpt.get();
            progression.setCurrentSemester(semester);
            progression.setTotalEarnedCredits(earnedCredits);
            progression.setRequiredCredits(expectedCredits);
            progression.setCumulativeCgpa(cgpa);
            progression.setActiveBacklogsCount(activeBacklogs);
            progression.setProgressionStatus(status);
            progression.setRemarks(remarks);
            progression.setCalculatedAt(Instant.now());
        } else {
            progression = new AcademicProgression(
                    student,
                    term,
                    semester,
                    earnedCredits,
                    expectedCredits,
                    cgpa,
                    activeBacklogs,
                    status,
                    remarks
            );
        }

        AcademicProgression saved = progressionRepo.save(progression);
        log.info("Evaluated academic progression for student {}: status={}, backlogs={}, cgpa={}",
                student.getEnrollmentNo(), status, activeBacklogs, cgpa);
        return AcademicProgressionDTO.fromEntity(saved);
    }
}
