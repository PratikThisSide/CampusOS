package com.campus.erp.knowledge;

import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/knowledge/documents")
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService service;
    private final KnowledgeEmbeddingService embeddingService;
    private final KnowledgeRetrievalService retrievalService;
    private final UserRepository userRepository;

    public KnowledgeDocumentController(KnowledgeDocumentService service,
                                       KnowledgeEmbeddingService embeddingService,
                                       KnowledgeRetrievalService retrievalService,
                                       UserRepository userRepository) {
        this.service = service;
        this.embeddingService = embeddingService;
        this.retrievalService = retrievalService;
        this.userRepository = userRepository;
    }

    private SecurityUser resolveSecurityUser(Object principal) {
        if (principal instanceof SecurityUser su) return su;
        if (principal instanceof User u) return new SecurityUser(u);
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            if (auth.getPrincipal() instanceof SecurityUser su) return su;
            if (auth.getPrincipal() instanceof User u) return new SecurityUser(u);
            if (auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
                return userRepository.findByUsername(auth.getName())
                        .map(SecurityUser::new)
                        .orElse(null);
            }
        }
        return null;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<KnowledgeDocumentDTO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "source", required = false) String source,
            @RequestParam(value = "version", required = false) String version,
            @AuthenticationPrincipal Object principal) {
        SecurityUser securityUser = resolveSecurityUser(principal);
        if (securityUser == null || securityUser.getRole() == null || !"ADMIN".equals(securityUser.getRole().name())) {
            throw new AccessDeniedException("Only ADMIN can upload documents");
        }
        var dto = service.upload(file, title, documentType, source, version, securityUser);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<KnowledgeDocumentDTO>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.list(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<KnowledgeDocumentDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/{id}/chunks")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<KnowledgeChunkDTO>> getChunks(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getChunks(id));
    }

    @PostMapping("/{id}/embed")
    public ResponseEntity<KnowledgeEmbeddingService.EmbedResult> embed(
            @PathVariable UUID id,
            @AuthenticationPrincipal Object principal) {
        SecurityUser securityUser = resolveSecurityUser(principal);
        if (securityUser == null || securityUser.getRole() == null || !"ADMIN".equals(securityUser.getRole().name())) {
            throw new AccessDeniedException("Only ADMIN can trigger embeddings");
        }
        var result = embeddingService.embedDocument(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<KnowledgeRetrievalService.KnowledgeChunkMatch>> search(
            @RequestBody KnowledgeSearchRequest request,
            @AuthenticationPrincipal Object principal) {
        SecurityUser securityUser = resolveSecurityUser(principal);
        if (securityUser == null) {
            throw new AccessDeniedException("Authentication required to search documents");
        }
        var matches = retrievalService.search(
                request != null ? request.query() : null,
                request != null ? request.topK() : 3,
                request != null ? request.minSimilarity() : 0.60,
                request != null ? request.documentId() : null,
                securityUser
        );
        return ResponseEntity.ok(matches);
    }
}
