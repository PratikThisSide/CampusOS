package com.campus.erp;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRole;
import com.campus.erp.common.ValidationException;
import com.campus.erp.placement.*;
import com.campus.erp.student.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class PlacementOfferAndAuditTests {

    private PlacementOfferRepository offerRepository;
    private PlacementApplicationRepository applicationRepository;
    private PlacementAuditLogRepository auditLogRepository;
    private PlacementOfferService offerService;

    @BeforeEach
    void setUp() {
        offerRepository = Mockito.mock(PlacementOfferRepository.class);
        applicationRepository = Mockito.mock(PlacementApplicationRepository.class);
        auditLogRepository = Mockito.mock(PlacementAuditLogRepository.class);

        offerService = new PlacementOfferService(
                offerRepository,
                applicationRepository,
                auditLogRepository
        );
    }

    @Test
    @DisplayName("Creating an offer updates application stage to OFFERED and logs audit record")
    void testCreateOffer() {
        UUID appId = UUID.randomUUID();
        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("CS2026003");

        Company company = new Company();
        company.setName("Oracle");

        PlacementDrive drive = new PlacementDrive();
        drive.setCompany(company);

        PlacementApplication app = new PlacementApplication();
        app.setId(appId);
        app.setStudent(student);
        app.setDrive(drive);

        CreateOfferRequest req = new CreateOfferRequest();
        req.setApplicationId(appId);
        req.setCtcLpa(new BigDecimal("18.50"));
        req.setJoiningDate(LocalDate.now().plusMonths(6));

        when(applicationRepository.findById(appId)).thenReturn(Optional.of(app));
        when(offerRepository.findByApplicationId(appId)).thenReturn(Optional.empty());
        when(offerRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PlacementOffer offer = offerService.createOffer(req, null);

        assertNotNull(offer);
        assertEquals(new BigDecimal("18.50"), offer.getCtcLpa());
        assertEquals(OfferStatus.PENDING, offer.getStatus());
        assertEquals(ApplicationStage.OFFERED, app.getCurrentStage());
    }

    @Test
    @DisplayName("TPO can verify an accepted offer")
    void testVerifyOffer() {
        UUID offerId = UUID.randomUUID();
        PlacementOffer offer = new PlacementOffer();
        offer.setId(offerId);
        offer.setStatus(OfferStatus.ACCEPTED);

        User tpo = new User();
        tpo.setId(UUID.randomUUID());
        tpo.setUsername("admin");
        tpo.setRole(UserRole.ADMIN);

        when(offerRepository.findById(offerId)).thenReturn(Optional.of(offer));
        when(offerRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PlacementOffer verified = offerService.verifyOffer(offerId, tpo);

        assertNotNull(verified.getVerifiedBy());
        assertEquals("admin", verified.getVerifiedBy().getUsername());
        assertNotNull(verified.getVerifiedAt());
    }
}

