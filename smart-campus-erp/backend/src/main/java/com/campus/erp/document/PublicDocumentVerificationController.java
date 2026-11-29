package com.campus.erp.document;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/documents/verify")
public class PublicDocumentVerificationController {

    private final StudentDocumentService documentService;

    public PublicDocumentVerificationController(StudentDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/{verificationCode}")
    public ResponseEntity<VerifyDocumentResponse> verifyDocument(
            @PathVariable String verificationCode) {
        VerifyDocumentResponse result = documentService.verifyDocument(verificationCode);
        return ResponseEntity.ok(result);
    }
}
