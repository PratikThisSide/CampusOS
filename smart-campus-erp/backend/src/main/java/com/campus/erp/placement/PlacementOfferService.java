package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PlacementOfferService {

    private final PlacementOfferRepository offerRepository;
    private final PlacementApplicationRepository applicationRepository;
    private final PlacementAuditLogRepository auditLogRepository;

    public PlacementOfferService(PlacementOfferRepository offerRepository,
                                 PlacementApplicationRepository applicationRepository,
                                 PlacementAuditLogRepository auditLogRepository) {
        this.offerRepository = offerRepository;
        this.applicationRepository = applicationRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public PlacementOffer createOffer(CreateOfferRequest req, User actor) {
        PlacementApplication app = applicationRepository.findById(req.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + req.getApplicationId()));

        if (offerRepository.findByApplicationId(app.getId()).isPresent()) {
            throw new ValidationException("An offer has already been recorded for this application.");
        }

        PlacementOffer offer = new PlacementOffer(
                app,
                app.getStudent(),
                app.getDrive().getCompany(),
                app.getDrive(),
                req.getOfferLetterUrl() != null ? req.getOfferLetterUrl() : "https://storage.campusos.internal/offers/" + app.getStudent().getEnrollmentNo() + "_" + app.getDrive().getCompany().getCode() + ".pdf",
                req.getCtcLpa(),
                req.getJoiningDate(),
                OfferStatus.PENDING
        );

        app.setCurrentStage(ApplicationStage.OFFERED);
        applicationRepository.save(app);

        PlacementOffer saved = offerRepository.save(offer);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "PLACEMENT_OFFER",
                saved.getId(),
                "OFFER_ISSUED",
                null,
                saved.getCtcLpa() + " LPA @" + saved.getCompany().getName(),
                "Placement offer released for student " + saved.getStudent().getEnrollmentNo()
        ));

        return saved;
    }

    @Transactional
    public PlacementOffer respondToOffer(UUID offerId, RespondOfferRequest req, User actor, Student student) {
        PlacementOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));

        if (student != null && !offer.getStudent().getId().equals(student.getId())) {
            throw new ValidationException("Access denied: You cannot accept or decline an offer for another student.");
        }

        OfferStatus prev = offer.getStatus();
        offer.setStatus(req.getStatus());
        PlacementOffer saved = offerRepository.save(offer);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "PLACEMENT_OFFER",
                saved.getId(),
                "OFFER_" + req.getStatus().name(),
                prev.name(),
                req.getStatus().name(),
                req.getReason() != null ? req.getReason() : "Student responded to offer"
        ));

        return saved;
    }

    @Transactional
    public PlacementOffer verifyOffer(UUID offerId, User actor) {
        PlacementOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));

        offer.setVerifiedBy(actor);
        offer.setVerifiedAt(Instant.now());
        PlacementOffer saved = offerRepository.save(offer);

        auditLogRepository.save(new PlacementAuditLog(
                actor.getId(),
                actor.getUsername(),
                "PLACEMENT_OFFER",
                saved.getId(),
                "OFFER_VERIFIED",
                null,
                "Verified by " + actor.getUsername(),
                "Official TPO validation completed"
        ));

        return saved;
    }

    public List<PlacementOfferDTO> getStudentOffers(UUID studentId) {
        return offerRepository.findByStudentId(studentId).stream()
                .map(PlacementOfferDTO::new)
                .toList();
    }

    public Page<PlacementOfferDTO> listOffers(OfferStatus status, Pageable pageable) {
        Page<PlacementOffer> offers = offerRepository.findAll(pageable);
        return offers.map(PlacementOfferDTO::new);
    }
}
