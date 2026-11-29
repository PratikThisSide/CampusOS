package com.campus.erp.knowledge;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic chunker: ~512 tokens (~2048 chars) with 50 tokens overlap (~200 chars).
 * Hierarchy: section (double newline) → paragraph → sentence → token limit.
 * Approximation: 1 token ≈ 4 chars. Documented.
 */
@Service
public class DocumentChunker {

    private final KnowledgeProperties properties;

    public DocumentChunker(KnowledgeProperties properties) {
        this.properties = properties;
    }

    public static class Chunk {
        private final String content;
        private final int tokenCount;
        private final Integer pageNumber;
        private final String section;
        public Chunk(String content, int tokenCount, Integer pageNumber, String section) {
            this.content = content; this.tokenCount = tokenCount; this.pageNumber = pageNumber; this.section = section;
        }
        public String getContent() { return content; }
        public int getTokenCount() { return tokenCount; }
        public Integer getPageNumber() { return pageNumber; }
        public String getSection() { return section; }
    }

    public List<Chunk> chunk(String normalizedText, int totalPages) {
        int chunkSize = properties.getChunkSize();
        int overlap = properties.getChunkOverlap();
        if (normalizedText == null || normalizedText.isBlank()) return List.of();

        // Split by sections (double newline)
        String[] sections = normalizedText.split("\n\n");
        List<Chunk> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int currentPage = 1;
        int sectionIdx = 0;

        for (String section : sections) {
            String trimmed = section.trim();
            if (trimmed.isEmpty()) continue;
            sectionIdx++;

            // If current + section fits, append
            if (current.length() + trimmed.length() + 2 <= chunkSize) {
                if (current.length() > 0) current.append("\n\n");
                current.append(trimmed);
            } else {
                // Flush current
                if (current.length() > 0) {
                    String content = current.toString();
                    int page = estimatePage(content, normalizedText, totalPages);
                    chunks.add(new Chunk(content, estimateTokens(content), page, "Section " + (sectionIdx - 1)));
                    // Overlap: keep last `overlap` chars
                    String overlapText = content.length() > overlap ? content.substring(content.length() - overlap) : content;
                    current = new StringBuilder(overlapText);
                    if (current.length() > 0) current.append("\n\n");
                    current.append(trimmed);
                    // If still too large, split by sentences
                    while (current.length() > chunkSize) {
                        String toFlush = current.substring(0, chunkSize);
                        // Try to split at sentence boundary (last period)
                        int lastPeriod = toFlush.lastIndexOf(". ");
                        if (lastPeriod > chunkSize * 0.5) {
                            toFlush = toFlush.substring(0, lastPeriod + 1);
                            current = new StringBuilder(current.substring(toFlush.length()).trim());
                        } else {
                            current = new StringBuilder(current.substring(chunkSize).trim());
                            // Keep overlap for next
                            if (current.length() > overlap) {
                                String ov = toFlush.substring(toFlush.length() - overlap);
                                current.insert(0, ov + " ");
                            }
                        }
                        chunks.add(new Chunk(toFlush, estimateTokens(toFlush), estimatePage(toFlush, normalizedText, totalPages), "Section " + sectionIdx));
                    }
                } else {
                    // Single section larger than chunkSize — split by sentences
                    String[] sentences = trimmed.split("(?<=\\.\\s)");
                    StringBuilder sb = new StringBuilder();
                    for (String sent : sentences) {
                        if (sb.length() + sent.length() > chunkSize) {
                            if (sb.length() > 0) {
                                String content = sb.toString().trim();
                                chunks.add(new Chunk(content, estimateTokens(content), estimatePage(content, normalizedText, totalPages), "Section " + sectionIdx));
                                String ov = content.length() > overlap ? content.substring(content.length() - overlap) : content;
                                sb = new StringBuilder(ov + " " + sent);
                            } else {
                                // Single sentence larger than chunk — hard split
                                chunks.add(new Chunk(sent.substring(0, chunkSize), estimateTokens(sent.substring(0, chunkSize)), estimatePage(sent, normalizedText, totalPages), "Section " + sectionIdx));
                                sb = new StringBuilder(sent.substring(chunkSize));
                            }
                        } else {
                            sb.append(sent).append(" ");
                        }
                    }
                    if (sb.length() > 0) {
                        String content = sb.toString().trim();
                        chunks.add(new Chunk(content, estimateTokens(content), estimatePage(content, normalizedText, totalPages), "Section " + sectionIdx));
                    }
                    current = new StringBuilder();
                }
            }
        }
        if (current.length() > 0) {
            String content = current.toString().trim();
            if (!content.isEmpty()) {
                chunks.add(new Chunk(content, estimateTokens(content), estimatePage(content, normalizedText, totalPages), "Section " + sectionIdx));
            }
        }
        // Ensure at least one chunk if text not empty
        if (chunks.isEmpty() && !normalizedText.isBlank()) {
            String content = normalizedText.substring(0, Math.min(normalizedText.length(), chunkSize));
            chunks.add(new Chunk(content, estimateTokens(content), 1, "Section 1"));
        }
        return chunks;
    }

    private int estimateTokens(String text) {
        // Approximation: 1 token ≈ 4 chars (documented)
        return Math.max(1, text.length() / 4);
    }

    private int estimatePage(String chunkContent, String fullText, int totalPages) {
        if (totalPages <= 1) return 1;
        int idx = fullText.indexOf(chunkContent.substring(0, Math.min(50, chunkContent.length())));
        if (idx < 0) return 1;
        double ratio = (double) idx / fullText.length();
        return Math.min(totalPages, Math.max(1, (int) Math.ceil(ratio * totalPages) + 1));
    }
}
