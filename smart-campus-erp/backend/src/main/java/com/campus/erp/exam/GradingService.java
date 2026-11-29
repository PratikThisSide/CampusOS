package com.campus.erp.exam;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class GradingService {

    private static final Logger log = LoggerFactory.getLogger(GradingService.class);

    private final GradingPolicyRepository gradingPolicyRepo;

    public GradingService(GradingPolicyRepository gradingPolicyRepo) {
        this.gradingPolicyRepo = gradingPolicyRepo;
    }

    public Double calculatePercentage(Double marksObtained, Double maxMarks) {
        if (marksObtained == null || maxMarks == null || maxMarks <= 0.0) {
            return 0.0;
        }
        double raw = (marksObtained / maxMarks) * 100.0;
        return BigDecimal.valueOf(raw).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public GradingPolicy resolveGradingPolicy(Double percentage, ResultStatus resultStatus) {
        if (resultStatus == ResultStatus.ABSENT) {
            return gradingPolicyRepo.findByGradeAndIsActiveTrue("AB")
                    .or(() -> gradingPolicyRepo.findByGrade("AB"))
                    .orElse(new GradingPolicy("AB", 0.0, 0.0, 0.0, "Absent", false));
        }

        if (percentage == null) {
            return gradingPolicyRepo.findByGradeAndIsActiveTrue("F")
                    .or(() -> gradingPolicyRepo.findByGrade("F"))
                    .orElse(new GradingPolicy("F", 0.0, 39.99, 0.0, "Fail", false));
        }

        List<GradingPolicy> policies = gradingPolicyRepo.findActiveOrderByMinPercentageDesc();
        if (policies.isEmpty()) {
            policies = gradingPolicyRepo.findAllOrderByMinPercentageDesc();
        }

        if (policies.isEmpty()) {
            // Fallback institutional scale if DB not initialized
            if (percentage >= 90.0) return new GradingPolicy("O", 90.0, 100.0, 10.0, "Outstanding", true);
            if (percentage >= 80.0) return new GradingPolicy("A+", 80.0, 89.99, 9.0, "Excellent", true);
            if (percentage >= 70.0) return new GradingPolicy("A", 70.0, 79.99, 8.0, "Very Good", true);
            if (percentage >= 60.0) return new GradingPolicy("B+", 60.0, 69.99, 7.0, "Good", true);
            if (percentage >= 50.0) return new GradingPolicy("B", 50.0, 59.99, 6.0, "Above Average", true);
            if (percentage >= 45.0) return new GradingPolicy("C", 45.0, 49.99, 5.0, "Average", true);
            if (percentage >= 40.0) return new GradingPolicy("P", 40.0, 44.99, 4.0, "Pass", true);
            return new GradingPolicy("F", 0.0, 39.99, 0.0, "Fail", false);
        }

        for (GradingPolicy policy : policies) {
            if (!"AB".equalsIgnoreCase(policy.getGrade()) && percentage >= policy.getMinPercentage()) {
                return policy;
            }
        }

        // Return lowest policy
        return policies.get(policies.size() - 1);
    }
}
