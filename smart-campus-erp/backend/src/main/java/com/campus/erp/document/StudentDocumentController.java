package com.campus.erp.document;

import com.campus.erp.auth.User;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class StudentDocumentController {

    private final StudentDocumentService documentService;
    private final com.campus.erp.auth.UserService userService;

    public StudentDocumentController(StudentDocumentService documentService, com.campus.erp.auth.UserService userService) {
        this.documentService = documentService;
        this.userService = userService;
    }

    private User resolveUser(Object principal) {
        if (principal instanceof User u) return u;
        if (principal instanceof com.campus.erp.auth.SecurityUser su) {
            return su.getUser() != null ? su.getUser() : userService.findUserByUsername(su.getUsername());
        }
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
            return userService.findUserByUsername(auth.getName());
        }
        return null;
    }

    @GetMapping("/me")
    public ResponseEntity<List<StudentDocumentDTO>> getMyDocuments(@AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getMyDocuments(resolveUser(principal)));
    }

    @GetMapping("/me/completeness")
    public ResponseEntity<DocumentCompletenessDTO> getMyCompleteness(@AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getMyCompleteness(resolveUser(principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDocumentDTO> getDocumentById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getDocumentById(id, resolveUser(principal)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable UUID id,
            @AuthenticationPrincipal Object principal) {
        User user = resolveUser(principal);
        StudentDocumentDTO meta = documentService.getDocumentById(id, user);
        Resource resource = documentService.downloadDocument(id, user);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getFileName() + "\"")
                .body(resource);
    }

    @PostMapping("/request")
    public ResponseEntity<StudentDocumentDTO> requestDocument(
            @Valid @RequestBody RequestDocumentRequest req,
            @AuthenticationPrincipal Object principal) {
        StudentDocumentDTO doc = documentService.requestDocument(req, resolveUser(principal));
        return ResponseEntity.status(HttpStatus.CREATED).body(doc);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<StudentDocumentDTO> uploadDocument(
            @RequestParam("studentId") UUID studentId,
            @RequestParam("documentType") DocumentType documentType,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "semester", required = false) Integer semester,
            @RequestParam(value = "academicYear", required = false) String academicYear,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal Object principal) {
        StudentDocumentDTO doc = documentService.uploadDocument(studentId, documentType, title, description, semester, academicYear, file, resolveUser(principal));
        return ResponseEntity.status(HttpStatus.CREATED).body(doc);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<StudentDocumentDTO> approveDocument(
            @PathVariable UUID id,
            @RequestBody(required = false) ApproveDocumentRequest req,
            @AuthenticationPrincipal Object principal) {
        String notes = req != null ? req.getNotes() : "Approved by Registrar desk";
        StudentDocumentDTO doc = documentService.approveDocument(id, notes, resolveUser(principal));
        return ResponseEntity.ok(doc);
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<StudentDocumentDTO> rejectDocument(
            @PathVariable UUID id,
            @Valid @RequestBody RejectDocumentRequest req,
            @AuthenticationPrincipal Object principal) {
        StudentDocumentDTO doc = documentService.rejectDocument(id, req.getRejectionReason(), resolveUser(principal));
        return ResponseEntity.ok(doc);
    }

    @PatchMapping("/{id}/revoke")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<StudentDocumentDTO> revokeDocument(
            @PathVariable UUID id,
            @Valid @RequestBody RevokeDocumentRequest req,
            @AuthenticationPrincipal Object principal) {
        StudentDocumentDTO doc = documentService.revokeDocument(id, req.getRevocationReason(), resolveUser(principal));
        return ResponseEntity.ok(doc);
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY', 'HOD')")
    public ResponseEntity<List<StudentDocumentDTO>> getStudentDocuments(@PathVariable UUID studentId,
                                                                         @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getStudentDocuments(studentId, resolveUser(principal)));
    }

    @GetMapping("/students/{studentId}/completeness")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY', 'HOD')")
    public ResponseEntity<DocumentCompletenessDTO> getStudentCompleteness(@PathVariable UUID studentId,
                                                                           @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getStudentCompleteness(studentId, resolveUser(principal)));
    }

    @GetMapping("/admin/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY')")
    public ResponseEntity<Page<StudentDocumentDTO>> getPendingRequests(Pageable pageable,
                                                                        @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getPendingRequests(pageable, resolveUser(principal)));
    }

    @GetMapping("/admin/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'FACULTY', 'HOD')")
    public ResponseEntity<Page<StudentDocumentDTO>> searchDocuments(
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) DocumentType documentType,
            @RequestParam(required = false) String query,
            Pageable pageable,
            @AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.searchDocuments(status, documentType, query, pageable, resolveUser(principal)));
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL')")
    public ResponseEntity<DocumentDashboardDTO> getDocumentDashboard(@AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(documentService.getDocumentDashboard(resolveUser(principal)));
    }
}
