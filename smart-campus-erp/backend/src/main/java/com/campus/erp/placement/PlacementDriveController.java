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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement/drives")
public class PlacementDriveController {

    private final PlacementDriveService driveService;
    private final PlacementEligibilityService eligibilityService;
    private final StudentRepository studentRepository;

    public PlacementDriveController(PlacementDriveService driveService,
                                    PlacementEligibilityService eligibilityService,
                                    StudentRepository studentRepository) {
        this.driveService = driveService;
        this.eligibilityService = eligibilityService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<Page<PlacementDriveDTO>> listDrives(
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "driveDate"));
        return ResponseEntity.ok(driveService.listDrives(status, pageRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlacementDriveDTO> getDrive(@PathVariable UUID id) {
        PlacementDrive drive = driveService.getDrive(id);
        return ResponseEntity.ok(new PlacementDriveDTO(drive));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<PlacementDriveDTO> createDrive(
            @Valid @RequestBody CreateDriveRequest req,
            @AuthenticationPrincipal User actor) {
        PlacementDrive saved = driveService.createDrive(req, actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PlacementDriveDTO(saved));
    }

    @GetMapping("/{id}/eligibility")
    public ResponseEntity<PlacementEligibilityDTO> checkEligibility(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID studentId,
            @AuthenticationPrincipal User actor) {
        PlacementDrive drive = driveService.getDrive(id);
        Student student;
        if (studentId != null) {
            student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        } else if (actor != null && actor.getStudentId() != null) {
            student = studentRepository.findById(actor.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("No student profile linked to authenticated user"));
        } else {
            throw new ResourceNotFoundException("No student profile found");
        }
        return ResponseEntity.ok(eligibilityService.checkEligibility(student, drive));
    }

    @PostMapping("/{id}/apply")
    public ResponseEntity<PlacementApplicationDTO> applyForDrive(
            @PathVariable UUID id,
            @RequestBody(required = false) ApplyDriveRequest req,
            @AuthenticationPrincipal User actor) {
        final ApplyDriveRequest request = req != null ? req : new ApplyDriveRequest();
        request.setDriveId(id);

        Student student;
        if (request.getStudentId() != null) {
            UUID sid = request.getStudentId();
            student = studentRepository.findById(sid)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + sid));
        } else if (actor != null && actor.getStudentId() != null) {
            student = studentRepository.findById(actor.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("No student profile linked to authenticated user"));
        } else {
            throw new ResourceNotFoundException("No student profile found");
        }

        PlacementApplication app = driveService.applyForDrive(request, actor, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PlacementApplicationDTO(app));
    }
}
