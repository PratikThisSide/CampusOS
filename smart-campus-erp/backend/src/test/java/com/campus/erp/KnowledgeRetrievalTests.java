package com.campus.erp;

import com.campus.erp.ai.dto.AiChatRequest;
import com.campus.erp.ai.dto.AiChatResponse;
import com.campus.erp.ai.AiChatService;
import com.campus.erp.ai.tool.SearchKnowledgeBaseTool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolRegistry;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.knowledge.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.reset;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KnowledgeRetrievalTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private KnowledgeDocumentRepository documentRepository;
    @Autowired private KnowledgeChunkRepository chunkRepository;
    @Autowired private KnowledgeRetrievalService retrievalService;
    @Autowired private SearchKnowledgeBaseTool searchTool;
    @Autowired private ToolRegistry toolRegistry;
    @Autowired private AiChatService aiChatService;
    @Autowired private EmbeddingProperties embeddingProperties;

    @MockitoBean
    private EmbeddingService embeddingService;

    @MockitoBean
    private com.campus.erp.ai.AiService aiService;

    private User studentUser;
    private User adminUser;
    private String studentAuth;
    private String adminAuth;

    private KnowledgeDocument policyDoc;
    private KnowledgeChunk chunkHigh;
    private KnowledgeChunk chunkMid;
    private KnowledgeChunk chunkLow;

    @BeforeEach
    void setUp() throws Exception {
        reset(embeddingService);
        reset(aiService);
        lenient().when(embeddingService.isAvailable()).thenReturn(true);
        lenient().when(embeddingService.getName()).thenReturn("gemini");
        lenient().when(aiService.isAvailable()).thenReturn(true);
        lenient().when(aiService.getName()).thenReturn("gemini");
        lenient().when(aiService.chat(org.mockito.ArgumentMatchers.any())).thenReturn(
            com.campus.erp.ai.llm.LlmProvider.LlmResponse.ok("Students must maintain minimum 75 percent attendance according to institutional regulations.", "gemini-3.5-flash-lite", 50)
        );

        // Default query vector: [1.0, 0.0, 0.0, ..., 0.0]
        lenient().when(embeddingService.embedQuery(anyString())).thenAnswer(inv -> {
            String text = inv.getArgument(0);
            if (text == null || text.isBlank()) {
                return EmbeddingProvider.EmbeddingResult.failure("Empty query text");
            }
            float[] vec = new float[embeddingProperties.getDimension()];
            vec[0] = 1.0f;
            return EmbeddingProvider.EmbeddingResult.ok(vec);
        });
        lenient().when(embeddingService.embed(anyString())).thenAnswer(inv -> {
            String text = inv.getArgument(0);
            if (text == null || text.isBlank()) return EmbeddingProvider.EmbeddingResult.failure("Empty query text");
            float[] vec = new float[embeddingProperties.getDimension()];
            vec[0] = 1.0f;
            return EmbeddingProvider.EmbeddingResult.ok(vec);
        });

        String stuName = "rag_stu_" + UUID.randomUUID().toString().substring(0, 5);
        String admName = "rag_adm_" + UUID.randomUUID().toString().substring(0, 5);
        studentUser = userRepository.save(new User(stuName, stuName + "@test.com", passwordEncoder.encode("pass"), UserRole.STUDENT));
        adminUser = userRepository.save(new User(admName, admName + "@test.com", passwordEncoder.encode("pass"), UserRole.ADMIN));
        studentAuth = basicAuth(stuName, "pass");
        adminAuth = basicAuth(admName, "pass");

        // Create Ready Document with 3 chunks of varying similarity to query vector [1, 0, 0, ...]
        policyDoc = new KnowledgeDocument();
        policyDoc.setTitle("Academic Attendance Regulations 2025-26");
        policyDoc.setDocumentType(DocumentType.ATTENDANCE_POLICY);
        policyDoc.setSource("University Senate");
        policyDoc.setVersion("v2.1");
        policyDoc.setFileName("attendance_policy_2025.pdf");
        policyDoc.setMimeType("application/pdf");
        policyDoc.setFileSize(2048L);
        policyDoc.setChecksum(String.format("%064x", new java.math.BigInteger(256, new java.security.SecureRandom())));
        policyDoc.setStoragePath("./storage/knowledge/attendance_policy.pdf");
        policyDoc.setStatus(DocumentStatus.READY);
        policyDoc.setUploadedBy(adminUser.getId());
        policyDoc = documentRepository.save(policyDoc);

        // Chunk 1: High similarity (vector = [1.0, 0.0, ...]) -> similarity ~ 1.0
        float[] vHigh = new float[embeddingProperties.getDimension()];
        vHigh[0] = 1.0f;
        chunkHigh = new KnowledgeChunk(policyDoc, 0, "Students must maintain minimum 75 percent attendance in all registered courses to appear in semester end examinations.", 1, "Section 4.1 Attendance Criteria", 24);
        chunkHigh.setEmbedding(objectMapper.writeValueAsString(vHigh));
        chunkHigh.setEmbeddingModel(embeddingProperties.getModel());
        chunkHigh.setEmbeddingProvider("gemini");
        chunkHigh.setEmbeddingDimension(vHigh.length);
        chunkHigh = chunkRepository.save(chunkHigh);

        // Chunk 2: Mid similarity (vector = [0.707, 0.707, 0, ...]) -> similarity ~ 0.707
        float[] vMid = new float[embeddingProperties.getDimension()];
        vMid[0] = 0.707f;
        vMid[1] = 0.707f;
        chunkMid = new KnowledgeChunk(policyDoc, 1, "Students with attendance between 65 and 74 percent may apply for medical condonation subject to Dean approval.", 2, "Section 4.2 Condonation", 22);
        chunkMid.setEmbedding(objectMapper.writeValueAsString(vMid));
        chunkMid.setEmbeddingModel(embeddingProperties.getModel());
        chunkMid.setEmbeddingProvider("gemini");
        chunkMid.setEmbeddingDimension(vMid.length);
        chunkMid = chunkRepository.save(chunkMid);

        // Chunk 3: Low/Zero similarity (vector = [0.0, 1.0, 0, ...]) -> similarity = 0.0
        float[] vLow = new float[embeddingProperties.getDimension()];
        vLow[1] = 1.0f;
        chunkLow = new KnowledgeChunk(policyDoc, 2, "Cafeteria timings are from 8:00 AM to 8:00 PM on all instructional days.", 5, "Section 9 Amenities", 16);
        chunkLow.setEmbedding(objectMapper.writeValueAsString(vLow));
        chunkLow.setEmbeddingModel(embeddingProperties.getModel());
        chunkLow.setEmbeddingProvider("gemini");
        chunkLow.setEmbeddingDimension(vLow.length);
        chunkLow = chunkRepository.save(chunkLow);
    }

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    // 1. Tool Registry contains searchKnowledgeBase
    @Test
    void toolRegistry_containsSearchKnowledgeBaseTool() {
        assertTrue(toolRegistry.get("searchKnowledgeBase").isPresent(), "searchKnowledgeBase tool must be registered");
        String desc = toolRegistry.describeForPrompt();
        assertTrue(desc.contains("searchKnowledgeBase"), "Tool description must include searchKnowledgeBase");
    }

    // 2. Vector Cosine Similarity Math accuracy
    @Test
    void cosineSimilarity_accurateVectorCalculations() {
        float[] a = new float[]{1.0f, 0.0f, 0.0f};
        float[] b = new float[]{1.0f, 0.0f, 0.0f};
        float[] c = new float[]{0.0f, 1.0f, 0.0f};
        float[] d = new float[]{0.7071f, 0.7071f, 0.0f};

        assertEquals(1.0, KnowledgeRetrievalService.cosineSimilarity(a, b), 0.001);
        assertEquals(0.0, KnowledgeRetrievalService.cosineSimilarity(a, c), 0.001);
        assertEquals(0.7071, KnowledgeRetrievalService.cosineSimilarity(a, d), 0.001);
        assertEquals(0.0, KnowledgeRetrievalService.cosineSimilarity(null, b), 0.001);
        assertEquals(0.0, KnowledgeRetrievalService.cosineSimilarity(a, new float[]{1.0f}), 0.001);
    }

    // 3. Retrieval returns relevant chunks with descending similarity
    @Test
    void search_returnsRelevantChunksInDescendingOrder() {
        SecurityUser principal = new SecurityUser(studentUser);
        var results = retrievalService.search("What is the minimum attendance requirement?", 5, 0.60, null, principal);

        assertNotNull(results);
        assertEquals(2, results.size(), "Should return high (1.0) and mid (~0.707) similarity chunks above 0.60 threshold");

        var first = results.get(0);
        var second = results.get(1);

        assertTrue(first.similarity() >= second.similarity(), "Results must be sorted descending by similarity");
        assertEquals("Academic Attendance Regulations 2025-26", first.documentTitle());
        assertTrue(first.content().contains("minimum 75 percent"));
        assertEquals(1, first.pageNumber());
        assertEquals("Section 4.1 Attendance Criteria", first.section());
    }

    // 4. Threshold filtering: chunks below threshold are excluded
    @Test
    void search_excludesChunksBelowMinSimilarityThreshold() {
        SecurityUser principal = new SecurityUser(studentUser);
        // Set threshold to 0.85 — chunkMid (0.707) and chunkLow (0.0) must be excluded
        var results = retrievalService.search("minimum attendance", 5, 0.85, null, principal);

        assertEquals(1, results.size());
        assertEquals(chunkHigh.getId(), results.get(0).chunkId());
        assertTrue(results.get(0).similarity() >= 0.85);
    }

    // 5. Top-K limit enforcement
    @Test
    void search_respectsTopKLimit() {
        SecurityUser principal = new SecurityUser(studentUser);
        // Request topK = 1 with threshold 0.50 (where 2 chunks qualify)
        var results = retrievalService.search("attendance policy", 1, 0.50, null, principal);

        assertEquals(1, results.size());
        assertEquals(chunkHigh.getId(), results.get(0).chunkId());
    }

    // 6. Non-ready documents are ignored
    @Test
    void search_ignoresNonReadyDocuments() throws Exception {
        KnowledgeDocument draftDoc = new KnowledgeDocument();
        draftDoc.setTitle("Draft Unapproved Policy");
        draftDoc.setDocumentType(DocumentType.OTHER);
        draftDoc.setFileName("draft.txt");
        draftDoc.setMimeType("text/plain");
        draftDoc.setFileSize(500L);
        draftDoc.setChecksum(String.format("%064x", new java.math.BigInteger(256, new java.security.SecureRandom())));
        draftDoc.setStoragePath("./storage/knowledge/draft.txt");
        draftDoc.setStatus(DocumentStatus.PROCESSING); // Not READY
        draftDoc = documentRepository.save(draftDoc);

        float[] vHigh = new float[embeddingProperties.getDimension()];
        vHigh[0] = 1.0f;
        KnowledgeChunk draftChunk = new KnowledgeChunk(draftDoc, 0, "Draft secret policy content", 1, "Draft", 10);
        draftChunk.setEmbedding(objectMapper.writeValueAsString(vHigh));
        draftChunk.setEmbeddingDimension(vHigh.length);
        chunkRepository.save(draftChunk);

        SecurityUser principal = new SecurityUser(studentUser);
        var results = retrievalService.search("Draft policy", 5, 0.50, null, principal);

        // Ensure draft chunk is not included in results
        final UUID draftDocId = draftDoc.getId();
        assertTrue(results.stream().noneMatch(r -> r.documentId().equals(draftDocId)),
                "PROCESSING or non-READY documents must never be retrieved");
    }

    // 7. Chunks without embeddings are skipped
    @Test
    void search_skipsChunksWithoutEmbeddings() {
        KnowledgeChunk unembChunk = new KnowledgeChunk(policyDoc, 99, "Unembedded chunk text", 10, "Unembedded", 10);
        unembChunk.setEmbedding(null);
        chunkRepository.save(unembChunk);

        SecurityUser principal = new SecurityUser(studentUser);
        var results = retrievalService.search("Unembedded chunk", 5, 0.10, null, principal);

        assertTrue(results.stream().noneMatch(r -> r.chunkId().equals(unembChunk.getId())),
                "Unembedded chunks must not be returned");
    }

    // 8. Empty / blank query validation
    @Test
    void search_emptyOrBlankQuery_returnsEmptyList() {
        SecurityUser principal = new SecurityUser(studentUser);
        assertTrue(retrievalService.search("", 3, 0.60, null, principal).isEmpty());
        assertTrue(retrievalService.search("   ", 3, 0.60, null, principal).isEmpty());
        assertTrue(retrievalService.search(null, 3, 0.60, null, principal).isEmpty());
    }

    // 9. SearchKnowledgeBaseTool execution succeeds for authenticated user
    @Test
    void searchKnowledgeBaseTool_executesSuccessfully() {
        ToolContext ctx = new ToolContext(new SecurityUser(studentUser));
        ObjectNode args = objectMapper.createObjectNode();
        args.put("query", "What is the minimum attendance requirement?");
        args.put("topK", 2);

        assertTrue(searchTool.isAuthorized(ctx, args));
        assertNull(searchTool.validateInput(args));

        ToolResult result = searchTool.execute(ctx, args);
        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());

        JsonNode data = objectMapper.valueToTree(result.data());
        assertTrue(data.has("results"));
        assertTrue(data.get("results").isArray());
        assertTrue(data.get("count").asInt() >= 1);

        JsonNode first = data.get("results").get(0);
        assertEquals("Academic Attendance Regulations 2025-26", first.get("title").asText());
        assertEquals(1, first.get("page").asInt());
        assertEquals("Section 4.1 Attendance Criteria", first.get("section").asText());
        assertTrue(first.get("similarity").asDouble() >= 0.60);
    }

    // 10. SearchKnowledgeBaseTool input validation
    @Test
    void searchKnowledgeBaseTool_validatesInputProperly() {
        ToolContext ctx = new ToolContext(new SecurityUser(studentUser));

        // Missing query
        ObjectNode missingQuery = objectMapper.createObjectNode();
        assertNotNull(searchTool.validateInput(missingQuery));
        assertEquals(ToolResult.Status.INVALID_INPUT, searchTool.execute(ctx, missingQuery).status());

        // Blank query
        ObjectNode blankQuery = objectMapper.createObjectNode().put("query", "   ");
        assertNotNull(searchTool.validateInput(blankQuery));

        // Invalid topK
        ObjectNode invalidTopK = objectMapper.createObjectNode().put("query", "rules").put("topK", 99);
        assertNotNull(searchTool.validateInput(invalidTopK));

        // SQL injection detection
        ObjectNode sqlInj = objectMapper.createObjectNode().put("query", "rules").put("sql", "DROP TABLE users");
        assertNotNull(searchTool.validateInput(sqlInj));
    }

    // 11. SearchKnowledgeBaseTool authorization
    @Test
    void searchKnowledgeBaseTool_authorizationRules() {
        // Unauthenticated context
        ToolContext unauthCtx = new ToolContext(null);
        ObjectNode args = objectMapper.createObjectNode().put("query", "rules");
        assertFalse(searchTool.isAuthorized(unauthCtx, args));
        assertEquals(ToolResult.Status.UNAUTHORIZED, searchTool.execute(unauthCtx, args).status());

        // Authenticated student
        assertTrue(searchTool.isAuthorized(new ToolContext(new SecurityUser(studentUser)), args));
        // Authenticated admin
        assertTrue(searchTool.isAuthorized(new ToolContext(new SecurityUser(adminUser)), args));
    }

    // 12. AI Copilot Chat integrates RAG vector retrieval & sources
    @Test
    void aiChat_queriesKnowledgeBaseAndReturnsSources() throws Exception {
        ObjectNode req = objectMapper.createObjectNode();
        req.put("message", "What is the official attendance regulation for examinations?");
        req.put("pageContext", "Knowledge");

        MvcResult result = mockMvc.perform(post("/api/v1/ai/chat")
                        .header("Authorization", studentAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").isString())
                .andExpect(jsonPath("$.sources").isArray())
                .andExpect(jsonPath("$.metadata.success").value(true))
                .andReturn();

        JsonNode res = objectMapper.readTree(result.getResponse().getContentAsString());
        JsonNode sources = res.get("sources");
        assertTrue(sources.size() >= 1, "RAG chat must include citations in sources list");

        boolean hasAttendanceDocCitation = false;
        for (JsonNode src : sources) {
            if ("Academic Attendance Regulations 2025-26".equals(src.get("title").asText())) {
                hasAttendanceDocCitation = true;
                break;
            }
        }
        assertTrue(hasAttendanceDocCitation, "Sources must include the retrieved institutional policy document");
    }

    // 13. Embedding provider failure handled gracefully
    @Test
    void search_embeddingProviderUnavailable_handledSafely() {
        lenient().when(embeddingService.isAvailable()).thenReturn(false);

        SecurityUser principal = new SecurityUser(studentUser);
        var results = retrievalService.search("Attendance rules", 3, 0.60, null, principal);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "When embedding provider is unavailable, search should return empty safely");
    }

    // 14. Embedding generation failure handled gracefully
    @Test
    void search_embeddingFailure_handledSafely() {
        lenient().when(embeddingService.embedQuery(anyString()))
                .thenReturn(EmbeddingProvider.EmbeddingResult.failure("Gemini timeout"));

        SecurityUser principal = new SecurityUser(studentUser);
        var results = retrievalService.search("Attendance rules", 3, 0.60, null, principal);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "When embedding generation fails, search should return empty safely");
    }

    // 15. No matching chunks returns empty result cleanly
    @Test
    void search_noMatchingResults_returnsEmptyCleanly() {
        SecurityUser principal = new SecurityUser(studentUser);
        // With minSimilarity=0.9999, only exact match passes
        lenient().when(embeddingService.embedQuery(anyString())).thenAnswer(inv -> {
            float[] completelyOrthogonal = new float[embeddingProperties.getDimension()];
            completelyOrthogonal[10] = 1.0f; // orthogonal to all stored chunks
            return EmbeddingProvider.EmbeddingResult.ok(completelyOrthogonal);
        });

        var results = retrievalService.search("Unrelated space exploration topic", 3, 0.60, null, principal);
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}

