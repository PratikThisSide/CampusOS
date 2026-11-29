package com.campus.erp.student;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.AcademicInterventionRepository;
import com.campus.erp.academic.intervention.InterventionOutcome;
import com.campus.erp.academic.intervention.InterventionStatus;
import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceStatus;
import com.campus.erp.attendance.InstitutionalPolicyRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.document.DocumentStatus;
import com.campus.erp.document.StudentDocument;
import com.campus.erp.document.StudentDocumentRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.exam.*;
import com.campus.erp.finance.Invoice;
import com.campus.erp.finance.InvoiceRepository;
import com.campus.erp.finance.InvoiceStatus;
import com.campus.erp.notification.NotificationRepository;
import com.campus.erp.placement.PlacementReadinessService;
import com.campus.erp.placement.StudentSkillProfile;
import com.campus.erp.placement.StudentSkillProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class StudentIntelligenceService {

    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AcademicResultCalculationService calculationService;
    private final ExamResultRepository examResultRepo;
    private final AttendanceRecordRepository attendanceRecordRepo;
    private final InstitutionalPolicyRepository policyRepo;
    private final PlacementReadinessService placementReadinessService;
    private final StudentSkillProfileRepository skillProfileRepo;
    private final StudentDocumentRepository documentRepo;
    private final InvoiceRepository invoiceRepo;
    private final AcademicInterventionRepository interventionRepo;
    private final NotificationRepository notificationRepo;
    private final CourseRepository courseRepo;
    private final AcademicTermRepository termRepo;

    public StudentIntelligenceService(
            StudentRepository studentRepo,
            EnrollmentRepository enrollmentRepo,
            AcademicResultCalculationService calculationService,
            ExamResultRepository examResultRepo,
            AttendanceRecordRepository attendanceRecordRepo,
            InstitutionalPolicyRepository policyRepo,
            PlacementReadinessService placementReadinessService,
            StudentSkillProfileRepository skillProfileRepo,
            StudentDocumentRepository documentRepo,
            InvoiceRepository invoiceRepo,
            AcademicInterventionRepository interventionRepo,
            NotificationRepository notificationRepo,
            CourseRepository courseRepo,
            AcademicTermRepository termRepo
    ) {
        this.studentRepo = studentRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.calculationService = calculationService;
        this.examResultRepo = examResultRepo;
        this.attendanceRecordRepo = attendanceRecordRepo;
        this.policyRepo = policyRepo;
        this.placementReadinessService = placementReadinessService;
        this.skillProfileRepo = skillProfileRepo;
        this.documentRepo = documentRepo;
        this.invoiceRepo = invoiceRepo;
        this.interventionRepo = interventionRepo;
        this.notificationRepo = notificationRepo;
        this.courseRepo = courseRepo;
        this.termRepo = termRepo;
    }

    /**
     * Resolves the configured institutional minimum attendance percentage.
     */
    public double getMinimumAttendanceThreshold() {
        return policyRepo.findByPolicyKey("minimum_attendance_percentage")
                .map(p -> {
                    try { return Double.parseDouble(p.getPolicyValue()); }
                    catch (NumberFormatException e) { return 75.0; }
                })
                .orElse(75.0);
    }

    /**
     * Credit Completion Tracker (Part 9).
     */
    public StudentIntelligenceDTO.CreditCompletionTrackerDTO getCreditCompletion(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(studentId);
        int completedCredits = totals.completedCredits();
        // Count credits enrolled in the uniquely active term; do not invent a semester load.
        List<AcademicTerm> activeTerms = termRepo.findByActive(true);
        AcademicTerm activeTerm = activeTerms.size() == 1 ? activeTerms.getFirst() : null;
        List<Enrollment> enrollments = enrollmentRepo.findByStudentId(studentId);
        int currentSemCredits = 0;
        for (Enrollment e : enrollments) {
            Course c = e.getCourse();
            if (activeTerm != null && e.getAcademicTerm() != null
                    && activeTerm.getId().equals(e.getAcademicTerm().getId())
                    && e.getStatus() == Enrollment.EnrollmentStatus.ENROLLED
                    && c != null && c.getCredits() != null) {
                currentSemCredits += c.getCredits();
            }
        }

        int registeredCredits = completedCredits + currentSemCredits;
        Integer graduationRequirement = policyRepo.findByPolicyKey("graduation_requirement_credits")
                .map(policy -> {
                    try {
                        int configured = Integer.parseInt(policy.getPolicyValue());
                        return configured > 0 ? configured : null;
                    } catch (NumberFormatException ignored) {
                        return null;
                    }
                })
                .orElse(null);
        Integer remainingCredits = graduationRequirement == null
                ? null
                : Math.max(0, graduationRequirement - registeredCredits);
        BigDecimal completionPct = graduationRequirement == null
                ? null
                : BigDecimal.valueOf(completedCredits)
                    .divide(BigDecimal.valueOf(graduationRequirement), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);

        String projectedGraduation = "UNAVAILABLE";
        String projectionStatus = "UNAVAILABLE";

        return new StudentIntelligenceDTO.CreditCompletionTrackerDTO(
                completedCredits,
                registeredCredits,
                currentSemCredits,
                graduationRequirement,
                remainingCredits,
                completionPct,
                projectedGraduation,
                projectionStatus
        );
    }

    /**
     * Backlog Clearance Planner (Part 7).
     * Deterministically ranks active uncleared failed subjects.
     */
    public List<StudentIntelligenceDTO.BacklogItemDTO> getBacklogPlan(UUID studentId) {
        List<ExamResult> allResults = examResultRepo.findPublishedResultsByStudentId(studentId);
        Map<UUID, List<ExamResult>> byCourse = new HashMap<>();
        for (ExamResult r : allResults) {
            Course c = r.getExam().getCourse();
            byCourse.computeIfAbsent(c.getId(), k -> new ArrayList<>()).add(r);
        }

        List<StudentIntelligenceDTO.BacklogItemDTO> backlogs = new ArrayList<>();
        for (Map.Entry<UUID, List<ExamResult>> entry : byCourse.entrySet()) {
            List<ExamResult> attempts = entry.getValue();
            boolean hasPassed = attempts.stream().anyMatch(a -> a.getResultStatus() == ResultStatus.PASS);
            if (!hasPassed && !attempts.isEmpty()) {
                Course c = attempts.get(0).getExam().getCourse();
                int credits = c.getCredits() != null ? c.getCredits() : 3;
                int count = attempts.size();

                String priority = credits >= 4 ? "HIGH" : (credits == 3 ? "MEDIUM" : "LOW");
                String rationale = "Priority: " + priority + ". Reason: " + credits + "-credit core subject with " + count + " attempt(s).";

                backlogs.add(new StudentIntelligenceDTO.BacklogItemDTO(
                        c.getCode(),
                        c.getName(),
                        credits,
                        count,
                        priority,
                        rationale
                ));
            }
        }

        // Rank deterministically: highest credit first, then highest attempts
        backlogs.sort(Comparator
                .comparingInt(StudentIntelligenceDTO.BacklogItemDTO::credits).reversed()
                .thenComparingInt(StudentIntelligenceDTO.BacklogItemDTO::attemptCount).reversed());

        return backlogs;
    }

    /**
     * Anonymous Attendance Benchmark (Part 10).
     * Compares student attendance with anonymous section average under k-anonymity (k >= 5).
     */
    public StudentIntelligenceDTO.AttendanceBenchmarkDTO getAttendanceBenchmark(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        Double studentPct = student.getAttendancePercentage();

        List<Student> allStudents = studentRepo.findAll();
        List<Student> cohort = allStudents.stream()
                .filter(s -> student.getDepartment() != null && s.getDepartment() != null && s.getDepartment().getId().equals(student.getDepartment().getId())
                        && Objects.equals(s.getSection(), student.getSection()))
                .toList();

        if (cohort.size() < 5) {
            // Expand to department semester cohort if section is small
            cohort = allStudents.stream()
                    .filter(s -> student.getDepartment() != null && s.getDepartment() != null && s.getDepartment().getId().equals(student.getDepartment().getId()))
                    .toList();
        }

        long availablePeerAttendance = cohort.stream().filter(s -> s.getAttendancePercentage() != null).count();
        if (studentPct == null || availablePeerAttendance < 5) {
            return new StudentIntelligenceDTO.AttendanceBenchmarkDTO(
                    studentPct, null, null, (int) cohort.size(), "UNAVAILABLE",
                    "Benchmark unavailable: student attendance is missing or fewer than 5 peer attendance records are available."
            );
        }

        double sum = 0.0;
        int count = 0;
        for (Student s : cohort) {
            if (s.getAttendancePercentage() != null) {
                sum += s.getAttendancePercentage();
                count++;
            }
        }

        double sectionAvg = BigDecimal.valueOf(sum / count).setScale(1, RoundingMode.HALF_UP).doubleValue();

        double diff = BigDecimal.valueOf(studentPct - sectionAvg).setScale(1, RoundingMode.HALF_UP).doubleValue();

        return new StudentIntelligenceDTO.AttendanceBenchmarkDTO(
                studentPct,
                sectionAvg,
                diff,
                cohort.size(),
                "AVAILABLE",
                "Anonymous benchmark computed from " + count + " peer attendance records. No identifiable information disclosed."
        );
    }

    /**
     * Anonymous CGPA / Peer Benchmark (Part 19).
     * Computes relative standing percentile under k-anonymity (k >= 5).
     */
    public StudentIntelligenceDTO.CgpaBenchmarkDTO getCgpaBenchmark(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        BigDecimal studentCgpa = calculationService.calculateCgpaExact(studentId);

        List<Student> cohort = studentRepo.findAll().stream()
                .filter(s -> s.getDepartment() != null && s.getDepartment().getId().equals(student.getDepartment().getId())
                        && s.getCumulativeGpa() != null && s.getCumulativeGpa() > 0)
                .toList();

        if (cohort.size() < 5) {
            return new StudentIntelligenceDTO.CgpaBenchmarkDTO(
                    studentCgpa, null, null, cohort.size(), "UNAVAILABLE", "Benchmark unavailable: Cohort size below threshold (min 5)"
            );
        }

        long countPeersAbove = cohort.stream()
                .filter(s -> BigDecimal.valueOf(s.getCumulativeGpa()).compareTo(studentCgpa) > 0)
                .count();

        int rank = (int) countPeersAbove + 1;
        double topRatio = ((double) rank / cohort.size()) * 100.0;
        int topBracket = (int) Math.max(5, Math.ceil(topRatio / 5.0) * 5.0);
        if (topBracket > 100) topBracket = 100;

        String description = "Top " + topBracket + "% of your cohort";
        BigDecimal percentile = BigDecimal.valueOf(100.0 - topRatio).setScale(1, RoundingMode.HALF_UP);

        return new StudentIntelligenceDTO.CgpaBenchmarkDTO(
                studentCgpa,
                percentile,
                description,
                cohort.size(),
                "AVAILABLE",
                "Anonymous relative standing computed across " + cohort.size() + " peer records."
        );
    }

    /**
     * Days Until Ineligible / Course Attendance Margins (Part 12).
     */
    public List<StudentIntelligenceDTO.CourseAttendanceMarginDTO> getCourseAttendanceMargins(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        double threshold = getMinimumAttendanceThreshold();
        double ratioThreshold = threshold / 100.0;

        List<Enrollment> enrollments = enrollmentRepo.findByStudentId(studentId);
        List<StudentIntelligenceDTO.CourseAttendanceMarginDTO> margins = new ArrayList<>();

        for (Enrollment e : enrollments) {
            Course c = e.getCourse();
            if (c == null) continue;

            // Compute exact sessions for this student & course
            var counts = attendanceRecordRepo.countByStudentAndCourse(studentId, c.getId());
            int conducted = 0;
            int attended = 0;
            if (counts != null && !counts.isEmpty()) {
                for (Object[] row : counts) {
                    AttendanceStatus st = (AttendanceStatus) row[0];
                    int cnt = ((Number) row[1]).intValue();
                    conducted += cnt;
                    if (st == AttendanceStatus.PRESENT || st == AttendanceStatus.EXCUSED) {
                        attended += cnt;
                    }
                }
            }

            // A summary percentage cannot support a session-count margin, so keep the margin unavailable.
            if (conducted == 0) {
                Double storedPercentage = e.getAttendancePercentage();
                Boolean belowThreshold = storedPercentage == null ? null : storedPercentage < threshold;
                margins.add(new StudentIntelligenceDTO.CourseAttendanceMarginDTO(
                        c.getCode(), c.getName(), null, null, storedPercentage, threshold,
                        null, belowThreshold, "UNAVAILABLE",
                        "Session-level attendance records are unavailable; the safety margin cannot be calculated."
                ));
                continue;
            }

            double currentPct = BigDecimal.valueOf(((double) attended / conducted) * 100.0).setScale(1, RoundingMode.HALF_UP).doubleValue();

            boolean isBelow = currentPct < threshold;
            int margin = 0;
            String msg;
            String status;

            if (isBelow) {
                margin = 0;
                status = "CRITICAL";
                msg = "Currently below required threshold (" + (int) threshold + "%) — 0 more absences allowed.";
            } else {
                // Margin formula: floor((attended - threshold * conducted) / threshold)
                double rawMargin = (attended - (ratioThreshold * conducted)) / ratioThreshold;
                margin = (int) Math.floor(Math.max(0.0, rawMargin));
                status = margin == 0 ? "BORDERLINE" : "SAFE";
                msg = "You can miss " + margin + " more class(es) before reaching the minimum threshold (" + (int) threshold + "%).";
            }

            margins.add(new StudentIntelligenceDTO.CourseAttendanceMarginDTO(
                    c.getCode(),
                    c.getName(),
                    conducted,
                    attended,
                    currentPct,
                    threshold,
                    margin,
                    isBelow,
                    status,
                    msg
            ));
        }

        return margins;
    }

    /**
     * Attendance Recovery Calculator (Part 13).
     * N = ceil((R*C - P) / (1-R))
     */
    public StudentIntelligenceDTO.AttendanceRecoveryResultDTO calculateAttendanceRecovery(UUID studentId, Double targetPercentage) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        double target = targetPercentage != null ? targetPercentage : getMinimumAttendanceThreshold();
        if (target <= 0.0 || target > 100.0) {
            throw new IllegalArgumentException("Target attendance percentage must be between 1 and 100");
        }

        // Gather overall student attendance records
        int totalConducted = 0;
        int totalAttended = 0;
        for (Object[] row : attendanceRecordRepo.countByStatusForStudent(studentId)) {
            AttendanceStatus st = (AttendanceStatus) row[0];
            int cnt = ((Number) row[1]).intValue();
            totalConducted += cnt;
            if (st == AttendanceStatus.PRESENT || st == AttendanceStatus.EXCUSED) {
                totalAttended += cnt;
            }
        }

        if (totalConducted == 0) {
            return new StudentIntelligenceDTO.AttendanceRecoveryResultDTO(
                    target, null, null, null, null,
                    "Attendance session records are unavailable; a recovery estimate cannot be calculated."
            );
        }

        double currentRatio = (double) totalAttended / totalConducted;
        double targetRatio = target / 100.0;

        if (currentRatio >= targetRatio) {
            return new StudentIntelligenceDTO.AttendanceRecoveryResultDTO(
                    target,
                    totalConducted,
                    totalAttended,
                    0,
                    true,
                    "Current attendance (" + Math.round(currentRatio * 100) + "%) already satisfies or exceeds target of " + target + "%."
            );
        }

        if (target >= 100.0) {
            return new StudentIntelligenceDTO.AttendanceRecoveryResultDTO(
                    target,
                    totalConducted,
                    totalAttended,
                    0,
                    false,
                    "100% attendance cannot be mathematically recovered because " + (totalConducted - totalAttended) + " session(s) were already missed."
            );
        }

        // Formula: N = ceil((R * C - P) / (1 - R))
        double numerator = (targetRatio * totalConducted) - totalAttended;
        double denominator = 1.0 - targetRatio;
        int needed = (int) Math.ceil(numerator / denominator);

        String explanation = "You must attend the next " + needed + " consecutive classes without absence to achieve " + target + "% attendance.";

        return new StudentIntelligenceDTO.AttendanceRecoveryResultDTO(
                target,
                totalConducted,
                totalAttended,
                needed,
                true,
                explanation
        );
    }

    /**
     * Placement Readiness Percentile (Part 15).
     */
    public StudentIntelligenceDTO.PlacementReadinessPercentileDTO getPlacementReadiness(UUID studentId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        StudentSkillProfile profile = placementReadinessService.getOrCreateProfile(studentId);
        BigDecimal compositeScore = profile.getCompositeReadiness();

        List<StudentSkillProfile> allProfiles = skillProfileRepo.findAll();
        if (allProfiles.size() < 5) {
            return new StudentIntelligenceDTO.PlacementReadinessPercentileDTO(
                    compositeScore,
                    new BigDecimal("75.0"),
                    allProfiles.size(),
                    "ESTIMATED",
                    placementReadinessService.generateCareerRecommendations(profile)
            );
        }

        long belowCount = allProfiles.stream()
                .filter(p -> p.getCompositeReadiness().compareTo(compositeScore) <= 0)
                .count();

        BigDecimal percentile = BigDecimal.valueOf(((double) belowCount / allProfiles.size()) * 100.0)
                .setScale(1, RoundingMode.HALF_UP);

        return new StudentIntelligenceDTO.PlacementReadinessPercentileDTO(
                compositeScore,
                percentile,
                allProfiles.size(),
                "AUTHORITATIVE",
                placementReadinessService.generateCareerRecommendations(profile)
        );
    }

    /**
     * Optimal Study Time Suggestor (Part 16).
     * Deterministically maps student's schedule and free periods to high-priority subjects.
     */
    public List<StudentIntelligenceDTO.StudySlotSuggestionDTO> getStudySuggestions(UUID studentId) {
        // A real study slot requires published timetable data and free-period calculation.
        // Until that calculation is implemented, do not invent weekdays or available hours.
        return List.of();
    }

    /**
     * Anonymous Intervention Outcome Statistics (Part 17).
     */
    public StudentIntelligenceDTO.InterventionOutcomeStatsDTO getInterventionOutcomeStats(UUID studentId) {
        List<AcademicIntervention> studentInterventions = interventionRepo.findByStudentIdOrderByCreatedAtDesc(studentId);
        if (studentInterventions.isEmpty()) {
            return new StudentIntelligenceDTO.InterventionOutcomeStatsDTO(
                    "UNAVAILABLE", null, null, 0, "UNAVAILABLE",
                    "No intervention outcome records are available for this student."
            );
        }

        AcademicIntervention latest = studentInterventions.get(0);
        String type = latest.getInterventionType().name();

        List<AcademicIntervention> sameType = interventionRepo.findAll().stream()
                .filter(i -> i.getInterventionType().name().equals(type) && i.getStatus() == InterventionStatus.RESOLVED)
                .toList();

        List<AcademicIntervention> measuredOutcomes = sameType.stream()
                .filter(i -> i.getOutcome() != null)
                .toList();

        if (measuredOutcomes.size() < 5) {
            return new StudentIntelligenceDTO.InterventionOutcomeStatsDTO(
                    type, null, null, measuredOutcomes.size(), "UNAVAILABLE",
                    "Historical outcome data unavailable: fewer than 5 completed cases have a recorded outcome."
            );
        }

        long improved = measuredOutcomes.stream().filter(i -> i.getOutcome() == InterventionOutcome.IMPROVED).count();
        double rate = BigDecimal.valueOf(((double) improved / measuredOutcomes.size()) * 100.0).setScale(1, RoundingMode.HALF_UP).doubleValue();

        OptionalDouble measuredAverageDelta = measuredOutcomes.stream()
                .map(AcademicIntervention::getEffectivenessPercentageChange)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average();
        Double avgDelta = measuredAverageDelta.isPresent() ? measuredAverageDelta.getAsDouble() : null;

        return new StudentIntelligenceDTO.InterventionOutcomeStatsDTO(
                type,
                rate,
                avgDelta == null ? null : BigDecimal.valueOf(avgDelta).setScale(1, RoundingMode.HALF_UP).doubleValue(),
                measuredOutcomes.size(),
                "AVAILABLE",
                "Computed across " + measuredOutcomes.size() + " completed cases of type " + type
        );
    }

    /**
     * Document Expiry Tracker (Part 18).
     */
    public List<StudentIntelligenceDTO.DocumentExpiryItemDTO> getDocumentExpiries(UUID studentId) {
        List<StudentDocument> docs = documentRepo.findByStudentId(studentId);
        List<StudentIntelligenceDTO.DocumentExpiryItemDTO> items = new ArrayList<>();

        for (StudentDocument doc : docs) {
            Long days = null;
            String status = "PERMANENT";
            if (doc.getExpiryDate() != null) {
                days = ChronoUnit.DAYS.between(LocalDate.now(), doc.getExpiryDate());
                status = days <= 0 ? "EXPIRED" : (days <= 30 ? "EXPIRING_SOON" : "VALID");
            }

            items.add(new StudentIntelligenceDTO.DocumentExpiryItemDTO(
                    doc.getTitle(),
                    doc.getDocumentType() != null ? doc.getDocumentType().name() : "OTHER",
                    doc.getIssueDate(),
                    doc.getExpiryDate(),
                    days,
                    status
            ));
        }

        return items;
    }

    /**
     * Fee Due Countdown (Part 14).
     */
    public StudentIntelligenceDTO.FeeDueCountdownDTO getFeeStatus(UUID studentId) {
        List<Invoice> invoices = invoiceRepo.findByStudentId(studentId);
        Invoice unpaid = invoices.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.PAID && i.getStatus() != InvoiceStatus.CANCELLED)
                .findFirst()
                .orElse(null);

        if (unpaid == null) {
            return new StudentIntelligenceDTO.FeeDueCountdownDTO(
                    "N/A", BigDecimal.ZERO, null, null, BigDecimal.ZERO, "CLEAR", "All college fees paid in full."
            );
        }

        BigDecimal dueAmount = unpaid.getAmount().subtract(unpaid.getPaidAmount() != null ? unpaid.getPaidAmount() : BigDecimal.ZERO);
        LocalDate dueDate = unpaid.getDueDate();
        Long days = dueDate != null ? ChronoUnit.DAYS.between(LocalDate.now(), dueDate) : null;

        BigDecimal lateFee = unpaid.getAssignment() != null && unpaid.getAssignment().getLateFee() != null ?
                unpaid.getAssignment().getLateFee() : new BigDecimal("500.00");

        String lateFeeImpact;
        if (days != null && days < 0) {
            lateFeeImpact = "Invoice overdue — late fee penalty of ₹" + lateFee + " applied.";
        } else if (days != null && days <= 15) {
            lateFeeImpact = "Late fee of ₹" + lateFee + " will be applied after " + dueDate + ".";
        } else {
            lateFeeImpact = "Standard payment window active. No penalty applicable.";
        }

        return new StudentIntelligenceDTO.FeeDueCountdownDTO(
                unpaid.getInvoiceNumber(),
                dueAmount,
                dueDate,
                days,
                lateFee,
                unpaid.getStatus().name(),
                lateFeeImpact
        );
    }

    /**
     * Aggregated Student Intelligence View.
     */
    public StudentIntelligenceDTO.StudentIntelligenceSummaryDTO getIntelligenceSummary(UUID studentId) {
        return new StudentIntelligenceDTO.StudentIntelligenceSummaryDTO(
                getCreditCompletion(studentId),
                getBacklogPlan(studentId),
                getAttendanceBenchmark(studentId),
                getCgpaBenchmark(studentId),
                getCourseAttendanceMargins(studentId),
                getPlacementReadiness(studentId),
                getStudySuggestions(studentId),
                getInterventionOutcomeStats(studentId),
                getDocumentExpiries(studentId),
                getFeeStatus(studentId)
        );
    }

    /**
     * Personal, Calm Student Dashboard Overview (Part 2).
     */
    public StudentIntelligenceDTO.StudentDashboardOverviewDTO getDashboardOverview(UUID studentId, UUID userId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        AcademicResultCalculationService.AuthoritativeTotals totals = calculationService.getAuthoritativeTotals(studentId);
        BigDecimal currentCgpa = totals.cgpa();

        List<AcademicTerm> activeTerms = termRepo.findByActive(true);
        AcademicTerm currentTerm = activeTerms.size() == 1 ? activeTerms.getFirst() : null;
        BigDecimal latestSgpa = currentTerm != null ?
                calculationService.calculateSgpaExact(studentId, currentTerm.getId()) :
                null;

        Double overallAttendance = student.getAttendancePercentage();
        double minAttendanceThreshold = getMinimumAttendanceThreshold();

        List<StudentIntelligenceDTO.CourseAttendanceMarginDTO> margins = getCourseAttendanceMargins(studentId);
        Integer lowestMargin = margins.stream()
                .filter(m -> m.absencesAllowedBeforeIneligible() != null)
                .mapToInt(StudentIntelligenceDTO.CourseAttendanceMarginDTO::absencesAllowedBeforeIneligible)
                .min()
                .stream()
                .boxed()
                .findFirst()
                .orElse(null);

        List<StudentIntelligenceDTO.BacklogItemDTO> backlogs = getBacklogPlan(studentId);
        StudentIntelligenceDTO.CreditCompletionTrackerDTO creditProgress = getCreditCompletion(studentId);
        List<StudentIntelligenceDTO.StudySlotSuggestionDTO> studySlots = getStudySuggestions(studentId);
        List<StudentIntelligenceDTO.DocumentExpiryItemDTO> docs = getDocumentExpiries(studentId).stream()
                .filter(d -> "EXPIRING_SOON".equals(d.status()) || "EXPIRED".equals(d.status()))
                .toList();

        StudentIntelligenceDTO.FeeDueCountdownDTO feeStatus = getFeeStatus(studentId);
        StudentIntelligenceDTO.PlacementReadinessPercentileDTO placement = getPlacementReadiness(studentId);

        long unreadNotifs = userId != null ? notificationRepo.countByRecipientUserIdAndIsReadFalse(userId) : 0L;

        // Generate prioritized focus items (maximum 5 items)
        List<String> focusItems = new ArrayList<>();
        if (!backlogs.isEmpty()) {
            focusItems.add("Priority Backlog: Register for upcoming exam clearance in " + backlogs.get(0).courseCode() + " (" + backlogs.get(0).credits() + " credits)");
        }
        if (lowestMargin != null && lowestMargin <= 2) {
            focusItems.add("Attendance buffer low: Only " + lowestMargin + " more absence(s) permitted in critical courses.");
        }
        if (feeStatus != null && feeStatus.daysUntilDue() != null && feeStatus.daysUntilDue() <= 15) {
            focusItems.add("Tuition Fee: Invoice " + feeStatus.invoiceNumber() + " (₹" + feeStatus.amountDue() + ") due in " + feeStatus.daysUntilDue() + " days.");
        }
        if (!docs.isEmpty()) {
            focusItems.add("Document Renewal: " + docs.get(0).documentTitle() + " expires soon.");
        }
        if (!studySlots.isEmpty()) {
            focusItems.add("Study Focus: Dedicated revision slot for " + studySlots.get(0).recommendedCourseName() + " (" + studySlots.get(0).dayOfWeek() + " " + studySlots.get(0).timeWindow() + ")");
        }
        if (focusItems.isEmpty()) {
            focusItems.add("No focus alerts can be generated from the available records.");
        }

        // Strictly cap at 5 items
        List<String> cappedFocusItems = focusItems.stream().limit(5).toList();

        return new StudentIntelligenceDTO.StudentDashboardOverviewDTO(
                StudentDTO.from(student),
                currentCgpa,
                latestSgpa,
                overallAttendance,
                minAttendanceThreshold,
                lowestMargin,
                backlogs.size(),
                creditProgress,
                margins,
                studySlots,
                docs,
                feeStatus,
                placement,
                cappedFocusItems,
                unreadNotifs
        );
    }
}
