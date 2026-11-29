package com.campus.erp.exam;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/verification/transcript")
public class PublicTranscriptVerificationController {

    private final TranscriptVersioningService transcriptService;

    public PublicTranscriptVerificationController(TranscriptVersioningService transcriptService) {
        this.transcriptService = transcriptService;
    }

    @GetMapping("/{verificationCode}")
    public ResponseEntity<PublicTranscriptVerificationDTO> verifyTranscript(@PathVariable String verificationCode) {
        PublicTranscriptVerificationDTO result = transcriptService.verifyTranscriptPublic(verificationCode);
        return ResponseEntity.ok(result);
    }
}
