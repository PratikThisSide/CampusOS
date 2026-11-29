package com.campus.erp;

import com.campus.erp.placement.Company;
import com.campus.erp.placement.CompanyTier;
import com.campus.erp.placement.PlacementDrive;
import com.campus.erp.placement.PlacementEligibilityDTO;
import com.campus.erp.placement.PlacementEligibilityService;
import com.campus.erp.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlacementEligibilityTests {

    private PlacementEligibilityService eligibilityService;

    @BeforeEach
    void setUp() {
        eligibilityService = new PlacementEligibilityService();
    }

    @Test
    @DisplayName("Student with high CGPA and attendance qualifies for Tier-1 drive")
    void testEligibleStudent() {
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("CS2026001");
        student.setFirstName("Aarav");
        student.setLastName("Sharma");
        student.setCumulativeGpa(8.50);
        student.setAttendancePercentage(90.00);

        Company company = new Company("Google", "GOOG", CompanyTier.TIER_1_DREAM, "Cloud", null, null, null, null, null);
        PlacementDrive drive = new PlacementDrive(
                company, "2026-2027", "Software Engineer", "Core SDE",
                new BigDecimal("42.50"), new BigDecimal("8.00"), new BigDecimal("75.00"),
                0, "ALL", LocalDate.now().plusDays(10), Instant.now().plusSeconds(86400), null
        );

        PlacementEligibilityDTO verdict = eligibilityService.checkEligibility(student, drive);

        assertTrue(verdict.isEligible());
        assertEquals(new BigDecimal("8.50"), verdict.getCurrentCgpa());
        assertEquals(new BigDecimal("90.00"), verdict.getCurrentAttendancePct());
        assertTrue(verdict.isDepartmentEligible());
    }

    @Test
    @DisplayName("Student with low CGPA fails eligibility check with specific diagnostic reason")
    void testIneligibleDueToCgpa() {
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setFirstName("Diya");
        student.setLastName("Patel");
        student.setCumulativeGpa(7.20); // 7.2 CGPA < 8.0
        student.setAttendancePercentage(85.00);

        Company company = new Company("Microsoft", "MSFT", CompanyTier.TIER_1_DREAM, "Enterprise", null, null, null, null, null);
        PlacementDrive drive = new PlacementDrive(
                company, "2026-2027", "SDE", null,
                new BigDecimal("36.00"), new BigDecimal("8.00"), new BigDecimal("75.00"),
                0, "ALL", LocalDate.now().plusDays(10), Instant.now().plusSeconds(86400), null
        );

        PlacementEligibilityDTO verdict = eligibilityService.checkEligibility(student, drive);

        assertFalse(verdict.isEligible());
        assertTrue(verdict.getReasons().stream().anyMatch(r -> r.contains("CGPA")));
    }
}

