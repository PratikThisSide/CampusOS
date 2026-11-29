package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement/applications")
public class PlacementApplicationController {

    private final PlacementDriveService driveService;
    private final StudentRepository studentRepository;

    public PlacementApplicationController(PlacementDriveService driveService, StudentRepository studentRepository) {
        this.driveService = driveService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<Page<PlacementApplicationDTO>> listApplications(
            @RequestParam(required = false) UUID driveId,
            @RequestParam(required = false) ApplicationStage stage,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        return ResponseEntity.ok(driveService.listApplications(driveId, stage, pageRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<List<PlacementApplicationDTO>> getMyApplications(@AuthenticationPrincipal User actor) {
        if (actor == null || actor.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to authenticated user");
        }
        Student student = studentRepository.findById(actor.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No student profile found for user"));
        return ResponseEntity.ok(driveService.getStudentApplications(student.getId()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<List<PlacementApplicationDTO>> getStudentApplications(@PathVariable UUID studentId) {
        return ResponseEntity.ok(driveService.getStudentApplications(studentId));
    }

    @PutMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<PlacementApplicationDTO> updateStage(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateApplicationStageRequest req,
            @AuthenticationPrincipal User actor) {
        PlacementApplication updated = driveService.updateApplicationStage(id, req.getStage(), req.getReason(), actor);
        return ResponseEntity.ok(new PlacementApplicationDTO(updated));
    }
}
