package com.campus.erp.finance;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class FeeCalculationService {

    /**
     * Calculates final fee amount after scholarship, waiver, and late fee.
     * finalAmount = max(0, originalAmount - scholarshipAmount - waiverAmount + lateFee)
     */
    public BigDecimal calculateFinalAmount(BigDecimal originalAmount, BigDecimal scholarshipAmount, BigDecimal waiverAmount, BigDecimal lateFee) {
        if (originalAmount == null) originalAmount = BigDecimal.ZERO;
        if (scholarshipAmount == null) scholarshipAmount = BigDecimal.ZERO;
        if (waiverAmount == null) waiverAmount = BigDecimal.ZERO;
        if (lateFee == null) lateFee = BigDecimal.ZERO;

        BigDecimal net = originalAmount
            .subtract(scholarshipAmount)
            .subtract(waiverAmount)
            .add(lateFee);

        return (net.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : net).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates late fee based on policy and due date.
     */
    public BigDecimal calculateLateFee(BigDecimal originalAmount, LocalDate dueDate, LocalDate currentDate, LateFeePolicy policy) {
        if (policy == null || !policy.getActive() || dueDate == null || currentDate == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long daysPassed = ChronoUnit.DAYS.between(dueDate, currentDate);
        int grace = policy.getGracePeriodDays() != null ? policy.getGracePeriodDays() : 0;

        if (daysPassed <= grace) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal lateFee = BigDecimal.ZERO;
        switch (policy.getPolicyType()) {
            case FIXED_AMOUNT:
                lateFee = policy.getAmount() != null ? policy.getAmount() : BigDecimal.ZERO;
                break;
            case PERCENTAGE:
                if (originalAmount != null && policy.getPercentage() != null) {
                    lateFee = originalAmount.multiply(policy.getPercentage())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                }
                break;
            case DAILY_CHARGE:
                long chargeableDays = daysPassed - grace;
                BigDecimal perDay = policy.getAmount() != null ? policy.getAmount() : BigDecimal.ZERO;
                lateFee = perDay.multiply(BigDecimal.valueOf(chargeableDays));
                break;
        }

        if (policy.getMaxLateFee() != null && policy.getMaxLateFee().compareTo(BigDecimal.ZERO) > 0) {
            if (lateFee.compareTo(policy.getMaxLateFee()) > 0) {
                lateFee = policy.getMaxLateFee();
            }
        }

        return lateFee.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Evaluates financial risk level based on overdue balance, days overdue, and outstanding amount.
     */
    public FinancialRiskLevel evaluateRiskLevel(BigDecimal outstandingBalance, BigDecimal overdueBalance, long maxDaysOverdue) {
        if (overdueBalance != null && overdueBalance.compareTo(BigDecimal.valueOf(10000)) > 0 && maxDaysOverdue > 30) {
            return FinancialRiskLevel.HIGH;
        }
        if (overdueBalance != null && overdueBalance.compareTo(BigDecimal.ZERO) > 0) {
            return FinancialRiskLevel.MEDIUM;
        }
        if (outstandingBalance != null && outstandingBalance.compareTo(BigDecimal.valueOf(50000)) > 0) {
            return FinancialRiskLevel.MEDIUM;
        }
        return FinancialRiskLevel.LOW;
    }
}
