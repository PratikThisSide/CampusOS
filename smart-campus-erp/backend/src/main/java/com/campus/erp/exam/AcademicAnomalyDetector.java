package com.campus.erp.exam;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class AcademicAnomalyDetector {

    private static final Logger log = LoggerFactory.getLogger(AcademicAnomalyDetector.class);

    private final AcademicAnomalyRepository anomalyRepo;
    private final ExamResultRepository examResultRepo;

    public AcademicAnomalyDetector(
            AcademicAnomalyRepository anomalyRepo,
            ExamResultRepository examResultRepo
    ) {
        this.anomalyRepo = anomalyRepo;
        this.examResultRepo = examResultRepo;
    }

    /**
     * Runs deterministic statistical anomaly detection across exam results for a given exam.
     */
    public List<AcademicAnomaly> detectAnomalies(Exam exam) {
        List<ExamResult> results = examResultRepo.findByExamIdWithStudent(exam.getId());
        List<AcademicAnomaly> detected = new ArrayList<>();

        if (results.isEmpty()) {
            return detected;
        }

        int totalCount = results.size();
        int absentCount = 0;
        int failCount = 0;
        int passCount = 0;
        double sumMarks = 0.0;
        int validMarksCount = 0;

        Map<Double, Integer> scoreFrequency = new HashMap<>();

        for (ExamResult r : results) {
            if (r.getResultStatus() == ResultStatus.ABSENT) {
                absentCount++;
                continue;
            }
            if (r.getResultStatus() == ResultStatus.FAIL) {
                failCount++;
            } else if (r.getResultStatus() == ResultStatus.PASS) {
                passCount++;
            }

            if (r.getMarksObtained() != null) {
                sumMarks += r.getMarksObtained();
                validMarksCount++;
                scoreFrequency.put(r.getMarksObtained(), scoreFrequency.getOrDefault(r.getMarksObtained(), 0) + 1);
            }
        }

        // Check 1: High Failure Rate (> 40%)
        if (validMarksCount >= 2 && (failCount + passCount) >= 2) {
            double failureRate = (double) failCount / (failCount + passCount);
            if (failureRate > 0.40) {
                int failPct = (int) Math.round(failureRate * 100);
                String signals = "{\"failureRate\":" + failPct + ",\"failedStudents\":" + failCount + ",\"totalAppeared\":" + (failCount + passCount) + "}";
                detected.add(new AcademicAnomaly(
                        exam,
                        exam.getCourse(),
                        exam.getAcademicTerm(),
                        "HIGH_FAILURE_RATE",
                        AcademicAnomaly.AnomalySeverity.HIGH,
                        "Unusually high course failure rate (" + failPct + "%). Pattern requires administrative review.",
                        signals,
                        "ADMINISTRATIVE_REVIEW",
                        0.92,
                        "Failure percentage significantly exceeds standard faculty benchmark (15-20%)."
                ));
            }
        }

        // Check 2: Abnormal High Class Average (> 85%)
        if (validMarksCount >= 3 && exam.getMaxMarks() > 0) {
            double classAvg = sumMarks / validMarksCount;
            double avgPercentage = (classAvg / exam.getMaxMarks()) * 100.0;
            if (avgPercentage > 85.0) {
                int avgPct = (int) Math.round(avgPercentage);
                String signals = "{\"averagePercentage\":" + avgPct + ",\"classAverage\":" + classAvg + ",\"maxMarks\":" + exam.getMaxMarks() + "}";
                detected.add(new AcademicAnomaly(
                        exam,
                        exam.getCourse(),
                        exam.getAcademicTerm(),
                        "ABNORMAL_AVERAGE",
                        AcademicAnomaly.AnomalySeverity.MEDIUM,
                        "Class average (" + avgPct + "%) is unusually high. Pattern requires syllabus coverage and assessment rigour review.",
                        signals,
                        "FACULTY_RECHECK",
                        0.85,
                        "Marks distribution is heavily skewed towards top bracket (>85% average)."
                ));
            }
        }

        // Check 3: Score Concentration (Same score across > 40% of cohort)
        if (validMarksCount >= 8) {
            for (Map.Entry<Double, Integer> entry : scoreFrequency.entrySet()) {
                double concentrationRatio = (double) entry.getValue() / validMarksCount;
                if (concentrationRatio >= 0.40) {
                    int concPct = (int) Math.round(concentrationRatio * 100);
                    String signals = "{\"concentratedScore\":" + entry.getKey() + ",\"studentCount\":" + entry.getValue() + ",\"cohortPercentage\":" + concPct + "}";
                    detected.add(new AcademicAnomaly(
                            exam,
                            exam.getCourse(),
                            exam.getAcademicTerm(),
                            "SCORE_CONCENTRATION",
                            AcademicAnomaly.AnomalySeverity.MEDIUM,
                            "Unusual concentration of identical scores: " + entry.getValue() + " students (" + concPct + "%) scored exactly " + entry.getKey() + " marks.",
                            signals,
                            "ADMINISTRATIVE_REVIEW",
                            0.88,
                            "Statistically anomalous score clustering observed across cohort."
                    ));
                    break;
                }
            }
        }

        // Ensure idempotency: delete prior DETECTED anomalies for this exam before storing fresh findings
        anomalyRepo.deleteByExamIdAndStatus(exam.getId(), AcademicAnomaly.AnomalyStatus.DETECTED);
        anomalyRepo.flush();

        // Save all detected anomalies
        List<AcademicAnomaly> saved = anomalyRepo.saveAll(detected);
        log.info("Detected {} deterministic academic anomalies for exam {}", saved.size(), exam.getId());
        return saved;
    }
}
