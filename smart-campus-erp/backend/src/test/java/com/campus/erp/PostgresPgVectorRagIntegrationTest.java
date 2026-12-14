package com.campus.erp;

import com.campus.erp.ai.dto.AiChatRequest;
import com.campus.erp.ai.dto.AiChatResponse;
import com.campus.erp.ai.AiChatService;
import com.campus.erp.ai.tool.SearchKnowledgeBaseTool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.auth.*;
import com.campus.erp.knowledge.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(named = "POSTGRES_LIVE", matches = "true")
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:postgresql://localhost:5433/campus_erp",
    "spring.datasource.username=campus_admin",
    "spring.datasource.password=campus_dev_password",
    "spring.datasource.driver-class-name=org.postgresql.Driver",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
    "spring.flyway.enabled=true",
    "spring.flyway.validate-on-migrate=false",
    "embedding.dimension=768"
})
public class PostgresPgVectorRagIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private KnowledgeDocumentRepository documentRepository;
    @Autowired private KnowledgeChunkRepository chunkRepository;
    @Autowired private JwtService jwtService;
    @Autowired private KnowledgeRetrievalService retrievalService;
    @Autowired private SearchKnowledgeBaseTool searchTool;
    @Autowired private AiChatService aiChatService;
    @Autowired private EmbeddingProperties embeddingProperties;

    @MockitoBean
    private EmbeddingService embeddingService;

    @MockitoBean
    private com.campus.erp.ai.AiService aiService;

    private User adminUser;
    private float[] unitVector;
    private String jwtToken;

    @BeforeEach
    void setUp() {
        int dim = embeddingProperties.getDimension() > 0 ? embeddingProperties.getDimension() : 768;
        unitVector = new float[dim];
        float val = (float) (1.0 / Math.sqrt(dim));
        Arrays.fill(unitVector, val);

        lenient().when(embeddingService.isAvailable()).thenReturn(true);
        lenient().when(embeddingService.getName()).thenReturn("gemini");
        lenient().when(embeddingService.embedQuery(anyString())).thenAnswer(inv -> {
            String q = inv.getArgument(0);
            if (q == null || q.isBlank()) {
                return EmbeddingProvider.EmbeddingResult.failure("Empty query text");
            }
            return EmbeddingProvider.EmbeddingResult.ok(unitVector);
        });

        lenient().when(aiService.isAvailable()).thenReturn(true);
        lenient().when(aiService.getName()).thenReturn("gemini");
        lenient().when(aiService.chat(org.mockito.ArgumentMatchers.any())).thenReturn(
                com.campus.erp.ai.llm.LlmProvider.LlmResponse.ok(
                        "According to the RAG Verification Test Document [1], the verification phrase is CAMPUSOS VECTOR TEST 2026.",
                        "gemini-embedding-2",
                        40
                )
        );

        adminUser = userRepository.findByUsername("admin").orElseGet(() -> {
            User u = new User("admin", "admin@campus.edu", "password", UserRole.ADMIN);
            return userRepository.save(u);
        });

        KnowledgeDocument document = new KnowledgeDocument();
        document.setTitle("RAG Verification Test Document");
        document.setDocumentType(DocumentType.OTHER);
        document.setSource("isolated automated test fixture");
        document.setVersion("test");
        document.setFileName("rag-verification-test.txt");
        document.setMimeType("text/plain");
        document.setFileSize(64L);
        document.setChecksum("a".repeat(64));
        document.setStoragePath("test-fixture/rag-verification-test.txt");
        document.setStatus(DocumentStatus.READY);
        document.setUploadedBy(adminUser.getId());
        document = documentRepository.saveAndFlush(document);

        KnowledgeChunk chunk = new KnowledgeChunk(document, 0,
                "The verification phrase is CAMPUSOS VECTOR TEST 2026.", 1, "Verification", 12);
        try {
            chunk.setEmbedding(objectMapper.writeValueAsString(unitVector));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException("Could not encode test embedding", e);
        }
        chunk.setEmbeddingModel(embeddingProperties.getModel());
        chunk.setEmbeddingProvider("gemini");
        chunk.setEmbeddingDimension(unitVector.length);
        chunkRepository.saveAndFlush(chunk);

        jwtToken = "Bearer " + jwtService.generateAccessToken(adminUser);
    }

    @Test
    @DisplayName("Step 7 & 8: PostgreSQL pgvector cosine similarity (<=>) query returns target document")
    void testNativePgVectorRetrievalAgainstPostgres() {
        SecurityUser principal = new SecurityUser(adminUser);

        long startNs = System.nanoTime();
        List<KnowledgeRetrievalService.KnowledgeChunkMatch> matches =
                retrievalService.search("CAMPUSOS VECTOR TEST 2026", 5, 0.70, null, principal);
        long durationMs = (System.nanoTime() - startNs) / 1_000_000;

        System.out.println("=== REAL POSTGRES PGVECTOR LATENCY ===");
        System.out.println("Vector Retrieval Query Latency: " + durationMs + " ms");
        System.out.println("Returned Matches Count: " + matches.size());

        assertNotNull(matches);
        assertFalse(matches.isEmpty(), "PostgreSQL pgvector query must return the seeded test document");

        KnowledgeRetrievalService.KnowledgeChunkMatch topMatch = matches.get(0);
        System.out.println("Top Match Document: " + topMatch.documentTitle());
        System.out.println("Top Match Similarity: " + topMatch.similarity());
        System.out.println("Top Match Content: " + topMatch.content());

        assertEquals("RAG Verification Test Document", topMatch.documentTitle());
        assertTrue(topMatch.content().contains("CAMPUSOS VECTOR TEST 2026"));
        assertTrue(topMatch.similarity() >= 0.95, "Exact/Near vector similarity against pgvector must be >= 0.95");
    }

    @Test
    @DisplayName("Step 9: SearchKnowledgeBaseTool uses PostgreSQL retrieval path and returns citations")
    void testSearchKnowledgeBaseToolWithPostgres() {
        ToolContext ctx = new ToolContext(new SecurityUser(adminUser));
        ObjectNode args = objectMapper.createObjectNode()
                .put("query", "CAMPUSOS VECTOR TEST 2026")
                .put("topK", 3);

        long startNs = System.nanoTime();
        ToolResult result = searchTool.execute(ctx, args);
        long toolDurationMs = (System.nanoTime() - startNs) / 1_000_000;

        System.out.println("SearchKnowledgeBaseTool execution latency: " + toolDurationMs + " ms");
        assertEquals(ToolResult.Status.SUCCESS, result.status());
        assertNotNull(result.data());

        JsonNode resData = objectMapper.valueToTree(result.data());
        assertTrue(resData.has("results"));
        JsonNode results = resData.get("results");
        assertTrue(results.size() >= 1);

        JsonNode firstMatch = results.get(0);
        assertEquals("RAG Verification Test Document", firstMatch.get("title").asText());
        assertTrue(firstMatch.get("content").asText().contains("CAMPUSOS VECTOR TEST 2026"));
        assertTrue(firstMatch.get("similarity").asDouble() >= 0.95);
    }

    @Test
    @DisplayName("Step 10 & 11: /api/v1/ai/chat grounded response with citation sources")
    void testAiChatGroundedCitationWithPostgres() throws Exception {
        ObjectNode req = objectMapper.createObjectNode();
        req.put("message", "What is the verification phrase in the RAG verification document?");
        req.put("pageContext", "Knowledge");

        long startNs = System.nanoTime();
        MvcResult mvcResult = mockMvc.perform(post("/api/v1/ai/chat")
                        .header("Authorization", jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        long chatDurationMs = (System.nanoTime() - startNs) / 1_000_000;

        System.out.println("AI Chat Full Round-Trip Latency: " + chatDurationMs + " ms");
        JsonNode res = objectMapper.readTree(mvcResult.getResponse().getContentAsString());
        assertNotNull(res.get("answer"));
        assertTrue(res.get("answer").asText().contains("CAMPUSOS VECTOR TEST 2026"));

        JsonNode sources = res.get("sources");
        assertNotNull(sources);
        assertTrue(sources.size() >= 1, "RAG chat response must include source citations");
        assertEquals("RAG Verification Test Document", sources.get(0).get("title").asText());
    }

    @Test
    @DisplayName("Step 14: Graceful handling when embedding provider is unavailable")
    void testGracefulFallbackWhenEmbeddingUnavailable() {
        lenient().when(embeddingService.isAvailable()).thenReturn(false);

        SecurityUser principal = new SecurityUser(adminUser);
        var results = retrievalService.search("Any search query", 3, 0.60, null, principal);

        assertNotNull(results);
        assertTrue(results.isEmpty(), "When embedding is unavailable, search must return empty list safely");
    }
}

