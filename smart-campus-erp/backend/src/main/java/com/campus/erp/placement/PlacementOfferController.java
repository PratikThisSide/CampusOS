package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement/offers")
public class PlacementOfferController {

    private final PlacementOfferService offerService;
    private final StudentRepository studentRepository;

    public PlacementOfferController(PlacementOfferService offerService, StudentRepository studentRepository) {
        this.offerService = offerService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<Page<PlacementOfferDTO>> listOffers(
            @RequestParam(required = false) OfferStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(offerService.listOffers(status, pageRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<List<PlacementOfferDTO>> getMyOffers(@AuthenticationPrincipal User actor) {
        if (actor == null || actor.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to authenticated user");
        }
        Student student = studentRepository.findById(actor.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No student profile found for user"));
        return ResponseEntity.ok(offerService.getStudentOffers(student.getId()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<List<PlacementOfferDTO>> getStudentOffers(@PathVariable UUID studentId) {
        return ResponseEntity.ok(offerService.getStudentOffers(studentId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<PlacementOfferDTO> createOffer(
            @Valid @RequestBody CreateOfferRequest req,
            @AuthenticationPrincipal User actor) {
        PlacementOffer offer = offerService.createOffer(req, actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PlacementOfferDTO(offer));
    }

    @PutMapping("/{id}/respond")
    public ResponseEntity<PlacementOfferDTO> respondToOffer(
            @PathVariable UUID id,
            @Valid @RequestBody RespondOfferRequest req,
            @AuthenticationPrincipal User actor) {
        Student student = (actor != null && actor.getStudentId() != null)
                ? studentRepository.findById(actor.getStudentId()).orElse(null)
                : null;
        PlacementOffer offer = offerService.respondToOffer(id, req, actor, student);
        return ResponseEntity.ok(new PlacementOfferDTO(offer));
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<PlacementOfferDTO> verifyOffer(
            @PathVariable UUID id,
            @AuthenticationPrincipal User actor) {
        PlacementOffer offer = offerService.verifyOffer(id, actor);
        return ResponseEntity.ok(new PlacementOfferDTO(offer));
    }
}
