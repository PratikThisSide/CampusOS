package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement/skills")
public class StudentSkillProfileController {

    private final PlacementReadinessService readinessService;
    private final StudentRepository studentRepository;

    public StudentSkillProfileController(PlacementReadinessService readinessService, StudentRepository studentRepository) {
        this.readinessService = readinessService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<StudentSkillProfileDTO> getMyProfile(@AuthenticationPrincipal User actor) {
        if (actor == null || actor.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to authenticated user");
        }
        Student student = studentRepository.findById(actor.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No student profile found for user"));
        StudentSkillProfile profile = readinessService.getOrCreateProfile(student.getId());
        return ResponseEntity.ok(new StudentSkillProfileDTO(profile));
    }

    @PutMapping("/me")
    public ResponseEntity<StudentSkillProfileDTO> updateMyProfile(
            @RequestBody UpdateSkillProfileRequest req,
            @AuthenticationPrincipal User actor) {
        if (actor == null || actor.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to authenticated user");
        }
        Student student = studentRepository.findById(actor.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No student profile found for user"));
        StudentSkillProfile updated = readinessService.updateProfile(student.getId(), req);
        return ResponseEntity.ok(new StudentSkillProfileDTO(updated));
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY')")
    public ResponseEntity<StudentSkillProfileDTO> getStudentProfile(@PathVariable UUID studentId) {
        StudentSkillProfile profile = readinessService.getOrCreateProfile(studentId);
        return ResponseEntity.ok(new StudentSkillProfileDTO(profile));
    }

    @PutMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<StudentSkillProfileDTO> updateStudentProfile(
            @PathVariable UUID studentId,
            @RequestBody UpdateSkillProfileRequest req) {
        StudentSkillProfile updated = readinessService.updateProfile(studentId, req);
        return ResponseEntity.ok(new StudentSkillProfileDTO(updated));
    }
}
