package com.campus.erp.academic.risk;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.exam.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class AcademicRiskAssessmentService {

    private static final Logger log = LoggerFactory.getLogger(AcademicRiskAssessmentService.class);

    private final AcademicRiskAssessmentRepository assessmentRepo;
    private final RiskFactorEvidenceRepository evidenceRepo;
    private final RiskPolicyRepository policyRepo;
    private final StudentRepository studentRepo;
    private final AcademicTermRepository termRepo;
    private final StudentSemesterGpaRepository gpaRepo;
    private final AcademicProgressionService progressionService;
    private final AcademicScopeService scopeService;

    public AcademicRiskAssessmentService(
            AcademicRiskAssessmentRepository assessmentRepo,
            RiskFactorEvidenceRepository evidenceRepo,
            RiskPolicyRepository policyRepo,
            StudentRepository studentRepo,
            AcademicTermRepository termRepo,
            StudentSemesterGpaRepository gpaRepo,
            AcademicProgressionService progressionService,
            AcademicScopeService scopeService
    ) {
        this.assessmentRepo = assessmentRepo;
        this.evidenceRepo = evidenceRepo;
        this.policyRepo = policyRepo;
        this.studentRepo = studentRepo;
        this.termRepo = termRepo;
        this.gpaRepo = gpaRepo;
        this.progressionService = progressionService;
        this.scopeService = scopeService;
    }

    /**
     * Deterministically calculates, snapshots, and records student academic risk based on authoritative data.
     */
    public AcademicRiskAssessmentDTO calculateStudentRisk(UUID studentId, UUID academicTermId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        AcademicTerm term = null;
        if (academicTermId != null) {
            term = termRepo.findById(academicTermId).orElse(null);
        }

        RiskPolicy policy = policyRepo.findActivePolicy()
                .orElseThrow(() -> new IllegalStateException("No active academic risk policy configured"));

        // 1. Load authoritative Phase 10.4 inputs
        List<StudentSemesterGpa> semesterGpas = gpaRepo.findByStudentIdOrderByTerm(studentId);
        Optional<AcademicProgressionDTO> latestProgression = progressionService.getLatestStudentProgression(studentId);

        double cgpa = 0.0;
        int activeBacklogs = 0;
        int earnedCredits = 0;
        int requiredCredits = (student.getSemester() != null ? student.getSemester() : 1) * 20;
        String progressionStatus = "ELIGIBLE";

        if (latestProgression.isPresent()) {
            AcademicProgressionDTO p = latestProgression.get();
            cgpa = p.cumulativeCgpa() != null ? p.cumulativeCgpa() : 0.0;
            activeBacklogs = p.activeBacklogsCount() != null ? p.activeBacklogsCount() : 0;
            earnedCredits = p.totalEarnedCredits() != null ? p.totalEarnedCredits() : 0;
            if (p.requiredCredits() != null && p.requiredCredits() > 0) {
                requiredCredits = p.requiredCredits();
            }
            if (p.progressionStatus() != null) {
                progressionStatus = p.progressionStatus().name();
            }
        } else if (!semesterGpas.isEmpty()) {
            StudentSemesterGpa latestGpa = semesterGpas.get(semesterGpas.size() - 1);
            cgpa = latestGpa.getCgpa() != null ? latestGpa.getCgpa() : 0.0;
            activeBacklogs = latestGpa.getFailedCourses() != null ? latestGpa.getFailedCourses() : 0;
            earnedCredits = latestGpa.getEarnedCredits() != null ? latestGpa.getEarnedCredits() : 0;
            if (latestGpa.getStanding() == AcademicStanding.CRITICAL_RISK) {
                progressionStatus = "NOT_ELIGIBLE";
            } else if (latestGpa.getStanding() == AcademicStanding.ACADEMIC_PROBATION) {
                progressionStatus = "AT_RISK";
            }
        } else if (student.getCumulativeGpa() != null) {
            cgpa = student.getCumulativeGpa();
        }

        // 2. Evaluate all 6 factors deterministically
        List<RiskFactorEvidence> evidences = new ArrayList<>();

        // Factor A: CGPA Performance (Max weight)
        RiskFactorEvidence cgpaEvidence = evaluateCgpaFactor(cgpa, policy);
        evidences.add(cgpaEvidence);

        // Factor B: SGPA Trajectory (Max trajectory weight)
        RiskFactorEvidence sgpaEvidence = evaluateSgpaTrajectoryFactor(semesterGpas, policy);
        evidences.add(sgpaEvidence);

        // Factor C: Active Backlogs
        RiskFactorEvidence backlogEvidence = evaluateBacklogsFactor(activeBacklogs, policy);
        evidences.add(backlogEvidence);

        // Factor D: Credit Progress
        RiskFactorEvidence creditEvidence = evaluateCreditProgressFactor(earnedCredits, requiredCredits, policy);
        evidences.add(creditEvidence);

        // Factor E: Progression Status
        RiskFactorEvidence progressionEvidence = evaluateProgressionStatusFactor(progressionStatus, policy);
        evidences.add(progressionEvidence);

        // Factor F: Performance Deterioration
        RiskFactorEvidence deteriorationEvidence = evaluateDeteriorationFactor(semesterGpas, cgpa, policy);
        evidences.add(deteriorationEvidence);

        // 3. Compute deterministic total score (0.0 to 100.0)
        double rawTotal = 0.0;
        for (RiskFactorEvidence e : evidences) {
            rawTotal += e.getPointsContributed();
        }
        double finalScore = Math.min(100.0, Math.max(0.0, round(rawTotal)));

        // 4. Map score to deterministic risk level
        RiskLevel riskLevel;
        if (finalScore <= policy.getLowRiskMax()) {
            riskLevel = RiskLevel.LOW;
        } else if (finalScore <= policy.getModerateRiskMax()) {
            riskLevel = RiskLevel.MODERATE;
        } else if (finalScore <= policy.getHighRiskMax()) {
            riskLevel = RiskLevel.HIGH;
        } else {
            riskLevel = RiskLevel.CRITICAL;
        }

        // 5. Look up previous assessment for trend analysis
        Optional<AcademicRiskAssessment> previousOpt = assessmentRepo.findFirstByStudentIdOrderByAssessedAtDesc(studentId);
        Double previousScore = null;
        RiskLevel previousLevel = null;
        Double scoreDelta = null;
        RiskTrend trend = RiskTrend.NEW_ASSESSMENT;

        if (previousOpt.isPresent()) {
            AcademicRiskAssessment prev = previousOpt.get();
            previousScore = prev.getRiskScore();
            previousLevel = prev.getRiskLevel();
            scoreDelta = round(finalScore - previousScore);
            if (scoreDelta < -2.0) {
                trend = RiskTrend.IMPROVING;
            } else if (scoreDelta > 2.0) {
                trend = RiskTrend.DETERIORATING;
            } else {
                trend = RiskTrend.STABLE;
            }
        }

        // 6. Build snapshot and persist
        AcademicRiskAssessment assessment = new AcademicRiskAssessment();
        assessment.setStudent(student);
        assessment.setAcademicTerm(term);
        assessment.setRiskScore(finalScore);
        assessment.setRiskLevel(riskLevel);
        assessment.setPolicy(policy);
        assessment.setPolicyVersion(policy.getPolicyVersion());
        assessment.setEngineVersion("1.0.0");
        assessment.setAssessedAt(Instant.now());
        assessment.setPreviousScore(previousScore);
        assessment.setPreviousLevel(previousLevel);
        assessment.setScoreDelta(scoreDelta);
        assessment.setTrend(trend);

        StringBuilder summary = new StringBuilder();
        summary.append(String.format("Academic Risk Level: %s (Score: %.2f/100). ", riskLevel, finalScore));
        if (previousScore != null) {
            summary.append(String.format("Trend: %s (Δ %.2f pts from %.2f). ", trend, scoreDelta, previousScore));
        }
        assessment.setSummaryNotes(summary.toString());

        for (RiskFactorEvidence e : evidences) {
            assessment.addEvidence(e);
        }

        AcademicRiskAssessment saved = assessmentRepo.save(assessment);
        log.info("Persisted Academic Risk Assessment id={} for student={} score={} level={}",
                saved.getId(), student.getEnrollmentNo(), finalScore, riskLevel);

        return AcademicRiskAssessmentDTO.fromEntity(saved);
    }

    private RiskFactorEvidence evaluateCgpaFactor(double cgpa, RiskPolicy policy) {
        double weight = policy.getCgpaWeight();
        double criticalThresh = policy.getCgpaCriticalThreshold();
        double warningThresh = policy.getCgpaWarningThreshold();

        double points;
        RiskFactorSeverity severity;
        String reason;

        if (cgpa < criticalThresh) {
            points = weight;
            severity = RiskFactorSeverity.CRITICAL;
            reason = String.format("Cumulative GPA (%.2f) is critically below the minimum institutional threshold of %.2f.", cgpa, criticalThresh);
        } else if (cgpa < warningThresh) {
            double range = warningThresh - criticalThresh;
            double shortfall = warningThresh - cgpa;
            points = round(weight * (shortfall / (range > 0 ? range : 1.0)));
            severity = (points >= weight * 0.6) ? RiskFactorSeverity.HIGH : RiskFactorSeverity.MODERATE;
            reason = String.format("Cumulative GPA (%.2f) is below the academic warning threshold of %.2f.", cgpa, warningThresh);
        } else {
            points = 0.0;
            severity = RiskFactorSeverity.NONE;
            reason = String.format("Cumulative GPA (%.2f) satisfies good academic standing (>= %.2f).", cgpa, warningThresh);
        }

        return new RiskFactorEvidence(
                RiskFactorType.CGPA_PERFORMANCE,
                "CGPA Performance",
                String.format("%.2f", cgpa),
                points,
                weight,
                severity,
                reason,
                null
        );
    }

    private RiskFactorEvidence evaluateSgpaTrajectoryFactor(List<StudentSemesterGpa> semesterGpas, RiskPolicy policy) {
        double weight = policy.getSgpaTrajectoryWeight();
        if (semesterGpas == null || semesterGpas.size() < 2) {
            return new RiskFactorEvidence(
                    RiskFactorType.SGPA_TRAJECTORY,
                    "SGPA Trajectory",
                    "Initial Record",
                    0.0,
                    weight,
                    RiskFactorSeverity.NONE,
                    "Single semester record; baseline established with insufficient historical terms for trajectory analysis.",
                    null
            );
        }

        StudentSemesterGpa latest = semesterGpas.get(semesterGpas.size() - 1);
        StudentSemesterGpa previous = semesterGpas.get(semesterGpas.size() - 2);
        double delta = round(latest.getSgpa() - previous.getSgpa());
        String observed = String.format("%.2f -> %.2f (Δ %.2f)", previous.getSgpa(), latest.getSgpa(), delta);

        double points;
        RiskFactorSeverity severity;
        String reason;

        if (delta <= -policy.getSgpaCriticalDrop()) {
            points = weight;
            severity = RiskFactorSeverity.CRITICAL;
            reason = String.format("Severe semester-to-semester SGPA decline of %.2f points (from %.2f to %.2f).", Math.abs(delta), previous.getSgpa(), latest.getSgpa());
        } else if (delta <= -policy.getSgpaWarningDrop()) {
            points = round(weight * 0.5);
            severity = RiskFactorSeverity.HIGH;
            reason = String.format("Moderate semester-to-semester SGPA decline of %.2f points (from %.2f to %.2f).", Math.abs(delta), previous.getSgpa(), latest.getSgpa());
        } else if (delta < 0.0) {
            points = round(weight * 0.25);
            severity = RiskFactorSeverity.LOW;
            reason = String.format("Minor semester-to-semester SGPA drop of %.2f points.", Math.abs(delta));
        } else {
            points = 0.0;
            severity = RiskFactorSeverity.NONE;
            reason = String.format("SGPA trajectory is stable or improving (+%.2f points).", delta);
        }

        return new RiskFactorEvidence(
                RiskFactorType.SGPA_TRAJECTORY,
                "SGPA Trajectory",
                observed,
                points,
                weight,
                severity,
                reason,
                null
        );
    }

    private RiskFactorEvidence evaluateBacklogsFactor(int activeBacklogs, RiskPolicy policy) {
        double weight = policy.getBacklogWeight();
        double points;
        RiskFactorSeverity severity;
        String reason;

        if (activeBacklogs >= policy.getBacklogCriticalCount()) {
            points = weight;
            severity = RiskFactorSeverity.CRITICAL;
            reason = String.format("Student carries %d active backlogs (exceeds critical threshold of %d).", activeBacklogs, policy.getBacklogCriticalCount());
        } else if (activeBacklogs == 2) {
            points = round(weight * 0.7);
            severity = RiskFactorSeverity.HIGH;
            reason = "Student carries 2 active backlog courses requiring remedial clearance.";
        } else if (activeBacklogs >= policy.getBacklogWarningCount()) {
            points = round(weight * 0.4);
            severity = RiskFactorSeverity.MODERATE;
            reason = "Student has 1 active backlog course.";
        } else {
            points = 0.0;
            severity = RiskFactorSeverity.NONE;
            reason = "Student has zero active backlogs; clean course completion record.";
        }

        return new RiskFactorEvidence(
                RiskFactorType.ACTIVE_BACKLOGS,
                "Active Backlogs",
                String.valueOf(activeBacklogs),
                points,
                weight,
                severity,
                reason,
                null
        );
    }

    private RiskFactorEvidence evaluateCreditProgressFactor(int earned, int required, RiskPolicy policy) {
        double weight = policy.getCreditProgressWeight();
        double ratio = (required > 0) ? (double) earned / (double) required : 1.0;
        String observed = String.format("%d / %d credits (%.1f%%)", earned, required, ratio * 100.0);

        double points;
        RiskFactorSeverity severity;
        String reason;

        if (ratio < policy.getCreditCriticalRatio()) {
            points = weight;
            severity = RiskFactorSeverity.CRITICAL;
            reason = String.format("Earned credits (%d/%d, %.1f%%) lag critically behind required degree pace (< %.0f%%).",
                    earned, required, ratio * 100.0, policy.getCreditCriticalRatio() * 100.0);
        } else if (ratio < policy.getCreditWarningRatio()) {
            points = round(weight * 0.5);
            severity = RiskFactorSeverity.MODERATE;
            reason = String.format("Earned credits (%d/%d, %.1f%%) fall moderately below expected degree pace (< %.0f%%).",
                    earned, required, ratio * 100.0, policy.getCreditWarningRatio() * 100.0);
        } else {
            points = 0.0;
            severity = RiskFactorSeverity.NONE;
            reason = String.format("Earned credits (%d/%d, %.1f%%) satisfy standard institutional progress benchmark.",
                    earned, required, ratio * 100.0);
        }

        return new RiskFactorEvidence(
                RiskFactorType.CREDIT_PROGRESS,
                "Credit Progress",
                observed,
                points,
                weight,
                severity,
                reason,
                null
        );
    }

    private RiskFactorEvidence evaluateProgressionStatusFactor(String progressionStatus, RiskPolicy policy) {
        double weight = policy.getProgressionStatusWeight();
        double points;
        RiskFactorSeverity severity;
        String reason;

        if ("NOT_ELIGIBLE".equalsIgnoreCase(progressionStatus)) {
            points = weight;
            severity = RiskFactorSeverity.CRITICAL;
            reason = "Authoritative Phase 10.4 academic progression status is NOT_ELIGIBLE.";
        } else if ("AT_RISK".equalsIgnoreCase(progressionStatus)) {
            points = round(weight * 0.7);
            severity = RiskFactorSeverity.HIGH;
            reason = "Authoritative Phase 10.4 academic progression status is AT_RISK.";
        } else if ("CONDITIONALLY_ELIGIBLE".equalsIgnoreCase(progressionStatus)) {
            points = round(weight * 0.3);
            severity = RiskFactorSeverity.LOW;
            reason = "Authoritative Phase 10.4 academic progression status is CONDITIONALLY_ELIGIBLE.";
        } else {
            points = 0.0;
            severity = RiskFactorSeverity.NONE;
            reason = "Authoritative Phase 10.4 academic progression status is ELIGIBLE.";
        }

        return new RiskFactorEvidence(
                RiskFactorType.PROGRESSION_STATUS,
                "Progression Standing",
                progressionStatus != null ? progressionStatus : "ELIGIBLE",
                points,
                weight,
                severity,
                reason,
                null
        );
    }

    private RiskFactorEvidence evaluateDeteriorationFactor(List<StudentSemesterGpa> semesterGpas, double currentCgpa, RiskPolicy policy) {
        double weight = policy.getDeteriorationWeight();

        if (semesterGpas != null && semesterGpas.size() >= 3) {
            double s1 = semesterGpas.get(semesterGpas.size() - 3).getSgpa();
            double s2 = semesterGpas.get(semesterGpas.size() - 2).getSgpa();
            double s3 = semesterGpas.get(semesterGpas.size() - 1).getSgpa();

            if (s3 < s2 && s2 < s1) {
                return new RiskFactorEvidence(
                        RiskFactorType.PERFORMANCE_DETERIORATION,
                        "Performance Deterioration",
                        String.format("Consecutive drops: %.2f -> %.2f -> %.2f", s1, s2, s3),
                        weight,
                        weight,
                        RiskFactorSeverity.HIGH,
                        "Sustained performance decline detected across 3 consecutive academic semesters.",
                        null
                );
            }
        }

        if (semesterGpas != null && !semesterGpas.isEmpty()) {
            double baselineCgpa = semesterGpas.get(0).getCgpa();
            double cgpaDrop = baselineCgpa - currentCgpa;
            if (cgpaDrop >= 0.50) {
                return new RiskFactorEvidence(
                        RiskFactorType.PERFORMANCE_DETERIORATION,
                        "Performance Deterioration",
                        String.format("Baseline %.2f -> Current %.2f (-%.2f)", baselineCgpa, currentCgpa, cgpaDrop),
                        round(weight * 0.6),
                        weight,
                        RiskFactorSeverity.MODERATE,
                        String.format("Cumulative GPA has declined by %.2f points compared to initial semester baseline.", cgpaDrop),
                        null
                );
            }
        }

        return new RiskFactorEvidence(
                RiskFactorType.PERFORMANCE_DETERIORATION,
                "Performance Deterioration",
                "No Deterioration",
                0.0,
                weight,
                RiskFactorSeverity.NONE,
                "No multi-semester sustained academic deterioration detected.",
                null
        );
    }

    private double round(double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    @Transactional(readOnly = true)
    public Optional<AcademicRiskAssessmentDTO> getLatestStudentRisk(UUID studentId) {
        List<AcademicRiskAssessment> list = assessmentRepo.findByStudentIdOrderByAssessedAtDescWithEvidence(studentId);
        return list.isEmpty() ? Optional.empty() : Optional.of(AcademicRiskAssessmentDTO.fromEntity(list.get(0)));
    }

    @Transactional(readOnly = true)
    public Page<AcademicRiskAssessmentDTO> getStudentRiskHistory(UUID studentId, Pageable pageable) {
        return assessmentRepo.findByStudentIdOrderByAssessedAtDesc(studentId, pageable)
                .map(AcademicRiskAssessmentDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public AcademicRiskAssessmentDTO getAssessmentById(UUID assessmentId) {
        AcademicRiskAssessment a = assessmentRepo.findByIdWithEvidence(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Risk assessment not found: " + assessmentId));
        return AcademicRiskAssessmentDTO.fromEntity(a);
    }

    @Transactional(readOnly = true)
    public Page<AcademicRiskAssessmentDTO> getScopedStudentRisks(RiskLevel riskLevel, UUID departmentId, Pageable pageable) {
        boolean enforceScope = !scopeService.isInstitutionWide();
        Set<UUID> accessibleIds = scopeService.getAccessibleStudentIds();
        return assessmentRepo.findAllScoped(enforceScope, accessibleIds, riskLevel, departmentId, pageable)
                .map(AcademicRiskAssessmentDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public AcademicRiskSummaryDTO getRiskSummary() {
        boolean enforceScope = !scopeService.isInstitutionWide();
        Set<UUID> accessibleIds = scopeService.getAccessibleStudentIds();

        long total = assessmentRepo.countScoped(enforceScope, accessibleIds);
        long low = assessmentRepo.countScopedByRiskLevel(enforceScope, accessibleIds, RiskLevel.LOW);
        long moderate = assessmentRepo.countScopedByRiskLevel(enforceScope, accessibleIds, RiskLevel.MODERATE);
        long high = assessmentRepo.countScopedByRiskLevel(enforceScope, accessibleIds, RiskLevel.HIGH);
        long critical = assessmentRepo.countScopedByRiskLevel(enforceScope, accessibleIds, RiskLevel.CRITICAL);
        Double avg = assessmentRepo.averageScoreScoped(enforceScope, accessibleIds);

        String version = policyRepo.findActivePolicy().map(RiskPolicy::getPolicyVersion).orElse("v1.0");

        return new AcademicRiskSummaryDTO(
                total, low, moderate, high, critical,
                avg != null ? round(avg) : 0.0,
                version
        );
    }

    @Transactional(readOnly = true)
    public RiskPolicyDTO getActivePolicy() {
        RiskPolicy policy = policyRepo.findActivePolicy()
                .orElseThrow(() -> new IllegalStateException("No active academic risk policy configured"));
        return RiskPolicyDTO.fromEntity(policy);
    }
}
