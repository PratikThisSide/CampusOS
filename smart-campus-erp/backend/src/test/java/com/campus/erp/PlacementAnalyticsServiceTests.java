package com.campus.erp;

import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.placement.*;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlacementAnalyticsServiceTests {

    @Test
    void emptyDatabaseReportsNoInventedPlacementMetrics() {
        PlacementAnalyticsService service = serviceWithEmptyData();

        PlacementDashboardDTO dashboard = service.getDashboardAnalytics();

        assertEquals(0, dashboard.getTotalStudents());
        assertEquals(0, dashboard.getTotalPlacedStudents());
        assertNull(dashboard.getPlacementRatePercentage());
        assertNull(dashboard.getAverageCtcLpa());
        assertNull(dashboard.getMedianCtcLpa());
        assertNull(dashboard.getHighestCtcLpa());
        assertNull(dashboard.getAverageReadinessScore());
        assertTrue(dashboard.getAiPlacementInsights().isEmpty());
        assertTrue(dashboard.getTopPlacedStudents().isEmpty());
        assertTrue(dashboard.getTierPlacements().stream().allMatch(tier -> tier.getTotalOffers() == 0));
    }

    @Test
    void placementRateAndMedianUsePersistedAcceptedOffers() {
        PlacementDriveRepository drives = mock(PlacementDriveRepository.class);
        PlacementApplicationRepository applications = mock(PlacementApplicationRepository.class);
        PlacementOfferRepository offers = mock(PlacementOfferRepository.class);
        StudentSkillProfileRepository skills = mock(StudentSkillProfileRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        DepartmentRepository departments = mock(DepartmentRepository.class);
        CompanyRepository companies = mock(CompanyRepository.class);
        PlacementEligibilityService eligibility = mock(PlacementEligibilityService.class);
        PlacementReadinessService readiness = mock(PlacementReadinessService.class);

        PlacementOffer first = offer(CompanyTier.TIER_1_DREAM, "8.00");
        PlacementOffer second = offer(CompanyTier.TIER_2_CORE, "12.00");
        when(students.count()).thenReturn(10L);
        when(offers.countDistinctPlacedStudents()).thenReturn(2L);
        when(offers.findAverageAcceptedCtc()).thenReturn(new BigDecimal("10.00"));
        when(offers.findHighestAcceptedCtc()).thenReturn(new BigDecimal("12.00"));
        when(offers.findByStatus(OfferStatus.ACCEPTED)).thenReturn(List.of(first, second));
        when(offers.findDepartmentPlacementStats()).thenReturn(List.of());
        when(students.countByDepartmentId(org.mockito.ArgumentMatchers.any())).thenReturn(0L);
        when(departments.findAll()).thenReturn(List.of());
        when(drives.findAll()).thenReturn(List.of());
        when(drives.count()).thenReturn(0L);
        when(drives.countByStatus(DriveStatus.UPCOMING)).thenReturn(0L);
        when(offers.count()).thenReturn(2L);

        PlacementDashboardDTO dashboard = new PlacementAnalyticsService(drives, applications, offers, skills,
                students, departments, companies, eligibility, readiness).getDashboardAnalytics();

        assertEquals(20.0, dashboard.getPlacementRatePercentage());
        assertEquals(new BigDecimal("10.00"), dashboard.getMedianCtcLpa());
        assertEquals(2, dashboard.getTierPlacements().stream().mapToLong(TierPlacementDTO::getTotalOffers).sum());
        assertTrue(dashboard.getTopPlacedStudents().isEmpty(), "Dashboard should not expose student identities");
    }

    private PlacementAnalyticsService serviceWithEmptyData() {
        PlacementDriveRepository drives = mock(PlacementDriveRepository.class);
        PlacementApplicationRepository applications = mock(PlacementApplicationRepository.class);
        PlacementOfferRepository offers = mock(PlacementOfferRepository.class);
        StudentSkillProfileRepository skills = mock(StudentSkillProfileRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        DepartmentRepository departments = mock(DepartmentRepository.class);
        CompanyRepository companies = mock(CompanyRepository.class);
        PlacementEligibilityService eligibility = mock(PlacementEligibilityService.class);
        PlacementReadinessService readiness = mock(PlacementReadinessService.class);
        when(drives.findAll()).thenReturn(List.of());
        when(offers.findByStatus(OfferStatus.ACCEPTED)).thenReturn(List.of());
        when(offers.findDepartmentPlacementStats()).thenReturn(List.of());
        when(departments.findAll()).thenReturn(List.of());
        when(students.countByDepartmentId(org.mockito.ArgumentMatchers.any())).thenReturn(0L);
        return new PlacementAnalyticsService(drives, applications, offers, skills, students, departments,
                companies, eligibility, readiness);
    }

    private PlacementOffer offer(CompanyTier tier, String ctc) {
        Company company = new Company();
        company.setTier(tier);
        PlacementOffer offer = new PlacementOffer();
        offer.setCompany(company);
        offer.setCtcLpa(new BigDecimal(ctc));
        return offer;
    }
}

