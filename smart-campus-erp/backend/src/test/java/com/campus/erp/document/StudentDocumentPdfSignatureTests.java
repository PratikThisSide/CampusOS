package com.campus.erp.document;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StudentDocumentPdfSignatureTests {

    @Test
    void acceptsPdfWithHeaderAndEofMarker() {
        byte[] pdf = "%PDF-1.7\nsynthetic test fixture\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        assertTrue(StudentDocumentStorageService.hasPdfSignatureAndEof(pdf));
    }

    @Test
    void rejectsTextRenamedAsPdf() {
        byte[] fakePdf = "not a pdf\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        assertFalse(StudentDocumentStorageService.hasPdfSignatureAndEof(fakePdf));
    }

    @Test
    void rejectsTruncatedPdfWithoutEofMarker() {
        byte[] truncatedPdf = "%PDF-1.7\nbody without a final marker".getBytes(StandardCharsets.US_ASCII);
        assertFalse(StudentDocumentStorageService.hasPdfSignatureAndEof(truncatedPdf));
    }
}

