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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class PlacementSecurityAndIdorTests {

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
    @DisplayName("Student cannot respond to another student's placement offer (IDOR prevention)")
    void testPreventIdorOfferResponse() {
        UUID offerId = UUID.randomUUID();
        UUID legitimateStudentId = UUID.randomUUID();
        UUID attackerStudentId = UUID.randomUUID();

        Student student1 = new Student();
        student1.setId(legitimateStudentId);

        Student student2 = new Student();
        student2.setId(attackerStudentId);

        PlacementOffer offer = new PlacementOffer();
        offer.setId(offerId);
        offer.setStudent(student1);

        RespondOfferRequest req = new RespondOfferRequest();
        req.setStatus(OfferStatus.ACCEPTED);

        User attackerUser = new User();
        attackerUser.setId(UUID.randomUUID());
        attackerUser.setRole(UserRole.STUDENT);

        when(offerRepository.findById(offerId)).thenReturn(Optional.of(offer));

        assertThrows(ValidationException.class, () -> offerService.respondToOffer(offerId, req, attackerUser, student2));
    }
}

