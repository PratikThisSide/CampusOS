package com.campus.erp.academic.assessment;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.campus.erp.auth.AcademicScopeService;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assessment")
public class AssessmentController {

    private final AssessmentSchemeService schemeService;
    private final AssessmentMarksService marksService;
    private final AcademicScopeService academicScopeService;

    public AssessmentController(
            AssessmentSchemeService schemeService,
            AssessmentMarksService marksService,
            AcademicScopeService academicScopeService
    ) {
        this.schemeService = schemeService;
        this.marksService = marksService;
        this.academicScopeService = academicScopeService;
    }

    @GetMapping("/schemes")
    public ResponseEntity<List<AssessmentSchemeDTO>> getSchemesByCourse(@RequestParam UUID courseId) {
        return ResponseEntity.ok(schemeService.getSchemesForCourse(courseId));
    }

    @GetMapping("/schemes/{id}")
    public ResponseEntity<AssessmentSchemeDTO> getSchemeById(@PathVariable UUID id) {
        return ResponseEntity.ok(schemeService.getSchemeById(id));
    }

    @PostMapping("/schemes")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<AssessmentSchemeDTO> createScheme(@Valid @RequestBody AssessmentSchemeDTO dto) {
        if (!academicScopeService.isInstitutionWide()) {
            academicScopeService.checkCourseAccess(dto.courseId());
        }
        AssessmentSchemeDTO created = schemeService.createScheme(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/schemes/{id}/components")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<AssessmentSchemeDTO> addComponent(
            @PathVariable UUID id,
            @Valid @RequestBody AssessmentComponentDTO dto
    ) {
        AssessmentSchemeDTO scheme = schemeService.getSchemeById(id);
        if (!academicScopeService.isInstitutionWide()) {
            academicScopeService.checkCourseAccess(scheme.courseId());
        }
        AssessmentSchemeDTO updated = schemeService.addComponent(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/marks")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'FACULTY', 'PRINCIPAL')")
    public ResponseEntity<List<StudentAssessmentMarkDTO>> getMarksByComponent(@RequestParam UUID componentId) {
        return ResponseEntity.ok(marksService.getMarksForComponent(componentId));
    }

    @GetMapping("/marks/student")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<StudentAssessmentMarkDTO>> getStudentCourseMarks(
            @RequestParam UUID studentId,
            @RequestParam UUID courseId,
            @RequestParam UUID termId
    ) {
        academicScopeService.checkStudentAccess(studentId);
        return ResponseEntity.ok(marksService.getStudentCourseMarks(studentId, courseId, termId));
    }

    @PostMapping("/marks/bulk")
    @PreAuthorize("hasAnyRole('FACULTY', 'HOD', 'ADMIN', 'PRINCIPAL')")
    public ResponseEntity<List<StudentAssessmentMarkDTO>> recordBulkMarks(
            @Valid @RequestBody BulkMarksEntryRequest request
    ) {
        List<StudentAssessmentMarkDTO> marks = marksService.recordBulkMarks(request);
        return ResponseEntity.ok(marks);
    }
}
