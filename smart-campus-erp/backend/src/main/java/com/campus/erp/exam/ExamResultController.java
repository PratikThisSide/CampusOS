package com.campus.erp.exam;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/results")
public class ExamResultController {

    private final ResultPublicationService publicationService;
    private final ExamAnalyticsService analyticsService;
    private final AuthorizationService authService;
    private final AcademicScopeService academicScopeService;
    private final UserRepository userRepo;

    public ExamResultController(
            ResultPublicationService publicationService,
            ExamAnalyticsService analyticsService,
            AuthorizationService authService,
            UserRepository userRepo,
            AcademicScopeService academicScopeService
    ) {
        this.publicationService = publicationService;
        this.analyticsService = analyticsService;
        this.authService = authService;
        this.userRepo = userRepo;
        this.academicScopeService = academicScopeService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentTranscriptDTO> getMyTranscript() {
        UUID userId = authService.getCurrentUserId();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to this account");
        }
        StudentTranscriptDTO transcript = publicationService.getStudentTranscript(user.getStudentId());
        return ResponseEntity.ok(transcript);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'FACULTY', 'STUDENT')")
    public ResponseEntity<StudentTranscriptDTO> getStudentTranscript(@PathVariable UUID studentId) {
        academicScopeService.checkStudentAccess(studentId);
        StudentTranscriptDTO transcript = publicationService.getStudentTranscript(studentId);
        return ResponseEntity.ok(transcript);
    }

    @GetMapping(value = "/student/{studentId}/transcript-pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL', 'FACULTY', 'STUDENT')")
    public ResponseEntity<byte[]> getStudentTranscriptPdf(@PathVariable UUID studentId) {
        academicScopeService.checkStudentAccess(studentId);
        byte[] pdfBytes = publicationService.getStudentTranscriptPdf(studentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transcript-" + studentId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping(value = "/me/transcript-pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<byte[]> getMyTranscriptPdf() {
        UUID userId = authService.getCurrentUserId();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to this account");
        }
        byte[] pdfBytes = publicationService.getStudentTranscriptPdf(user.getStudentId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=my-transcript.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{examId}/process")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamDTO> processResults(@PathVariable UUID examId) {
        ExamDTO processed = publicationService.processResults(examId);
        return ResponseEntity.ok(processed);
    }

    @PostMapping("/{examId}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOD', 'PRINCIPAL')")
    public ResponseEntity<ExamDTO> publishResults(@PathVariable UUID examId) {
        ExamDTO published = publicationService.publishResults(examId);
        return ResponseEntity.ok(published);
    }

    @GetMapping("/analytics/risk-students")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<List<AcademicRiskStudentDTO>> getAcademicRiskStudents(
            @RequestParam(required = false) UUID termId,
            @RequestParam(required = false) Double threshold
    ) {
        List<AcademicRiskStudentDTO> list = analyticsService.getAcademicRiskStudents(termId, threshold);
        return ResponseEntity.ok(list);
    }
}
