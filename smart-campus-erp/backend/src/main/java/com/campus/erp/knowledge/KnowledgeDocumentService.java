package com.campus.erp.knowledge;

import com.campus.erp.auth.SecurityUser;
import com.campus.erp.common.DuplicateResourceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class KnowledgeDocumentService {

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final DocumentStorageService storageService;
    private final DocumentTextExtractor extractor;
    private final DocumentChunker chunker;
    private final KnowledgeProperties properties;

    public KnowledgeDocumentService(KnowledgeDocumentRepository documentRepository,
                                    KnowledgeChunkRepository chunkRepository,
                                    DocumentStorageService storageService,
                                    DocumentTextExtractor extractor,
                                    DocumentChunker chunker,
                                    KnowledgeProperties properties) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.storageService = storageService;
        this.extractor = extractor;
        this.chunker = chunker;
        this.properties = properties;
    }

    @Transactional
    public KnowledgeDocumentDTO upload(MultipartFile file, String title, String documentType, String source, String version, SecurityUser principal) {
        // Validation
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is empty");
        if (file.getSize() > properties.getMaxFileSize()) throw new IllegalArgumentException("File exceeds 10 MB limit");
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) throw new IllegalArgumentException("File name is required");
        // Path traversal check
        if (originalName.contains("..") || originalName.contains("/") || originalName.contains("\\")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        String ext = getExtension(originalName).toLowerCase();
        if (!ext.equals("pdf") && !ext.equals("txt")) {
            throw new IllegalArgumentException("Only PDF and TXT files are supported");
        }
        String mime = file.getContentType();
        if (mime != null && !mime.isEmpty()) {
            String lowerMime = mime.toLowerCase();
            boolean ok = lowerMime.contains("pdf") || lowerMime.contains("text/plain") || lowerMime.contains("octet-stream");
            if (!ok) throw new IllegalArgumentException("Unsupported MIME type: " + mime);
        }
        if (title == null || title.isBlank() || title.length() > 255) throw new IllegalArgumentException("Title is required and must be ≤255 chars");
        if (documentType == null || documentType.isBlank()) throw new IllegalArgumentException("documentType is required");
        DocumentType type;
        try {
            type = DocumentType.valueOf(documentType.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid documentType. Allowed: " + java.util.Arrays.toString(DocumentType.values()));
        }
        if (source != null && source.length() > 255) throw new IllegalArgumentException("source must be ≤255 chars");
        if (version != null && version.length() > 50) throw new IllegalArgumentException("version must be ≤50 chars");

        // Checksum
        String checksum;
        byte[] bytes;
        try {
            bytes = file.getBytes();
            checksum = sha256(bytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to read file");
        }

        // Duplicate detection
        var existing = documentRepository.findByChecksum(checksum);
        if (existing.isPresent()) {
            throw new DuplicateResourceException("Document with same content already exists: " + existing.get().getId());
        }

        // Create document PROCESSING
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTitle(title.trim());
        doc.setDocumentType(type);
        doc.setSource(source != null ? source.trim() : null);
        doc.setVersion(version != null ? version.trim() : null);
        doc.setFileName(sanitizeFileName(originalName));
        doc.setMimeType(mime != null ? mime : (ext.equals("pdf") ? "application/pdf" : "text/plain"));
        doc.setFileSize(file.getSize());
        doc.setChecksum(checksum);
        doc.setStatus(DocumentStatus.PROCESSING);
        doc.setUploadedBy(principal != null ? principal.getId() : null);

        // Store file first (generate storage path)
        try (InputStream in = new ByteArrayInputStream(bytes)) {
            String storagePath = storageService.store(in, originalName, checksum);
            doc.setStoragePath(storagePath);
        } catch (Exception e) {
            doc.setStatus(DocumentStatus.FAILED);
            doc.setErrorMessage("Storage failed: " + e.getMessage());
            documentRepository.save(doc);
            throw new RuntimeException("Storage failed: " + e.getMessage(), e);
        }

        doc = documentRepository.save(doc);

        // Extract + normalize + chunk
        long start = System.currentTimeMillis();
        try {
            DocumentTextExtractor.ExtractionResult extraction;
            try (InputStream in = new ByteArrayInputStream(bytes)) {
                extraction = extractor.extract(doc.getMimeType(), doc.getFileName(), in);
            }
            String normalized = extractor.normalize(extraction.getText());
            if (normalized.isBlank()) throw new IllegalArgumentException("No extractable text");

            List<DocumentChunker.Chunk> chunks = chunker.chunk(normalized, extraction.getPageCount());
            if (chunks.isEmpty()) throw new IllegalArgumentException("Chunking produced no chunks");

            int idx = 0;
            for (var ch : chunks) {
                KnowledgeChunk kc = new KnowledgeChunk(doc, idx++, ch.getContent(), ch.getPageNumber(), ch.getSection(), ch.getTokenCount());
                chunkRepository.save(kc);
            }

            doc.setStatus(DocumentStatus.READY);
            doc.setErrorMessage(null);
            documentRepository.save(doc);
        } catch (Exception e) {
            doc.setStatus(DocumentStatus.FAILED);
            doc.setErrorMessage(e.getMessage() != null ? e.getMessage().substring(0, Math.min(e.getMessage().length(), 500)) : "Processing failed");
            documentRepository.save(doc);
            if (e instanceof IllegalArgumentException iae) throw iae;
            if (e instanceof RuntimeException re) throw re;
            throw new RuntimeException(e);
        }

        long chunkCount = chunkRepository.countByDocumentId(doc.getId());
        return KnowledgeDocumentDTO.from(doc, chunkCount);
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeDocumentDTO> list(Pageable pageable) {
        return documentRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map(d -> KnowledgeDocumentDTO.from(d, chunkRepository.countByDocumentId(d.getId()), chunkRepository.countByDocumentIdAndEmbeddingIsNotNull(d.getId())));
    }

    @Transactional(readOnly = true)
    public KnowledgeDocumentDTO getById(UUID id) {
        var doc = documentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found"));
        return KnowledgeDocumentDTO.from(doc, chunkRepository.countByDocumentId(id), chunkRepository.countByDocumentIdAndEmbeddingIsNotNull(id));
    }

    @Transactional(readOnly = true)
    public List<KnowledgeChunkDTO> getChunks(UUID id) {
        var doc = documentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found"));
        return chunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId()).stream().map(KnowledgeChunkDTO::from).toList();
    }

    public static String sha256(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(bytes);
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "";
    }

    private String sanitizeFileName(String filename) {
        // Remove path, keep only base name, strip dangerous chars
        String base = filename.replaceAll("[\\\\/]", "_");
        base = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (base.length() > 255) base = base.substring(0, 255);
        return base;
    }
}
