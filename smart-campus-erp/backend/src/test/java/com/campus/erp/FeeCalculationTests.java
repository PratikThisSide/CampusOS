package com.campus.erp;

import com.campus.erp.finance.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculationTests {

    private FeeCalculationService calculationService;

    @BeforeEach
    void setUp() {
        calculationService = new FeeCalculationService();
    }

    @Test
    void calculateFinalAmount_withScholarshipAndWaiver() {
        BigDecimal original = new BigDecimal("65000.00");
        BigDecimal scholarship = new BigDecimal("15000.00");
        BigDecimal waiver = new BigDecimal("5000.00");
        BigDecimal lateFee = new BigDecimal("500.00");

        BigDecimal finalAmount = calculationService.calculateFinalAmount(original, scholarship, waiver, lateFee);
        assertEquals(new BigDecimal("45500.00"), finalAmount);
    }

    @Test
    void calculateFinalAmount_neverNegative() {
        BigDecimal original = new BigDecimal("10000.00");
        BigDecimal scholarship = new BigDecimal("15000.00");
        BigDecimal waiver = BigDecimal.ZERO;
        BigDecimal lateFee = BigDecimal.ZERO;

        BigDecimal finalAmount = calculationService.calculateFinalAmount(original, scholarship, waiver, lateFee);
        assertEquals(new BigDecimal("0.00"), finalAmount);
    }

    @Test
    void calculateLateFee_withinGracePeriod_returnsZero() {
        LateFeePolicy policy = new LateFeePolicy("Fixed", LateFeePolicyType.FIXED_AMOUNT, new BigDecimal("500.00"), BigDecimal.ZERO, 7, null, true);
        LocalDate dueDate = LocalDate.of(2026, 9, 1);
        LocalDate currentDate = LocalDate.of(2026, 9, 5); // 4 days past, within 7 day grace

        BigDecimal lateFee = calculationService.calculateLateFee(new BigDecimal("50000.00"), dueDate, currentDate, policy);
        assertEquals(new BigDecimal("0.00"), lateFee);
    }

    @Test
    void calculateLateFee_pastGracePeriod_appliesFixedPenalty() {
        LateFeePolicy policy = new LateFeePolicy("Fixed", LateFeePolicyType.FIXED_AMOUNT, new BigDecimal("500.00"), BigDecimal.ZERO, 7, null, true);
        LocalDate dueDate = LocalDate.of(2026, 9, 1);
        LocalDate currentDate = LocalDate.of(2026, 9, 15); // 14 days past

        BigDecimal lateFee = calculationService.calculateLateFee(new BigDecimal("50000.00"), dueDate, currentDate, policy);
        assertEquals(new BigDecimal("500.00"), lateFee);
    }

    @Test
    void calculateLateFee_percentageWithCap() {
        LateFeePolicy policy = new LateFeePolicy("Percentage", LateFeePolicyType.PERCENTAGE, BigDecimal.ZERO, new BigDecimal("5.00"), 0, new BigDecimal("1500.00"), true);
        LocalDate dueDate = LocalDate.of(2026, 9, 1);
        LocalDate currentDate = LocalDate.of(2026, 9, 5); // 5% of 50,000 = 2500, capped at 1500

        BigDecimal lateFee = calculationService.calculateLateFee(new BigDecimal("50000.00"), dueDate, currentDate, policy);
        assertEquals(new BigDecimal("1500.00"), lateFee);
    }

    @Test
    void evaluateRiskLevel_rules() {
        assertEquals(FinancialRiskLevel.LOW, calculationService.evaluateRiskLevel(BigDecimal.ZERO, BigDecimal.ZERO, 0));
        assertEquals(FinancialRiskLevel.MEDIUM, calculationService.evaluateRiskLevel(new BigDecimal("5000.00"), new BigDecimal("5000.00"), 10));
        assertEquals(FinancialRiskLevel.HIGH, calculationService.evaluateRiskLevel(new BigDecimal("25000.00"), new BigDecimal("25000.00"), 45));
    }
}

