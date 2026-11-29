package com.campus.erp.knowledge;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class DocumentTextExtractor {

    public static class ExtractionResult {
        private final String text;
        private final int pageCount;
        public ExtractionResult(String text, int pageCount) { this.text = text; this.pageCount = pageCount; }
        public String getText() { return text; }
        public int getPageCount() { return pageCount; }
    }

    public ExtractionResult extract(String mimeType, String fileName, InputStream inputStream) throws IOException {
        if (mimeType != null && mimeType.toLowerCase().contains("pdf")) {
            return extractPdf(inputStream);
        } else if (fileName != null && fileName.toLowerCase().endsWith(".pdf")) {
            return extractPdf(inputStream);
        } else {
            return extractTxt(inputStream);
        }
    }

    private ExtractionResult extractPdf(InputStream in) throws IOException {
        byte[] bytes = in.readAllBytes();
        if (bytes.length == 0) throw new IOException("Empty PDF file");
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            if (doc.isEncrypted()) throw new IOException("Encrypted PDF not supported");
            int pages = doc.getNumberOfPages();
            if (pages == 0) throw new IOException("PDF has no pages");
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(doc);
            if (text == null || text.trim().isEmpty()) throw new IOException("PDF has no extractable text (scanned/image-only)");
            return new ExtractionResult(text, pages);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("PDF extraction failed: " + e.getMessage(), e);
        }
    }

    private ExtractionResult extractTxt(InputStream in) throws IOException {
        String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        if (text.trim().isEmpty()) throw new IOException("TXT file is empty");
        int pages = Math.max(1, text.length() / 3000 + 1);
        return new ExtractionResult(text, pages);
    }

    public String normalize(String text) {
        if (text == null) return "";
        // Collapse repeated whitespace, excessive blank lines, trim
        String normalized = text.replaceAll("\r\n", "\n");
        normalized = normalized.replaceAll("[ \\t]+", " ");
        normalized = normalized.replaceAll("\n{3,}", "\n\n");
        // Fix broken line wrapping: lines that are short and not ending with punctuation likely wrapped
        // Keep paragraphs (double newline) intact
        normalized = normalized.trim();
        return normalized;
    }
}
