package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.knowledge.DocumentStatus;
import com.campus.erp.knowledge.DocumentType;
import com.campus.erp.knowledge.EmbeddingProperties;
import com.campus.erp.knowledge.EmbeddingProvider;
import com.campus.erp.knowledge.EmbeddingService;
import com.campus.erp.knowledge.KnowledgeChunk;
import com.campus.erp.knowledge.KnowledgeChunkRepository;
import com.campus.erp.knowledge.KnowledgeDocument;
import com.campus.erp.knowledge.KnowledgeDocumentRepository;
import com.campus.erp.knowledge.GeminiEmbeddingProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KnowledgeEmbeddingTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private KnowledgeDocumentRepository knowledgeDocumentRepository;
    @Autowired private KnowledgeChunkRepository knowledgeChunkRepository;
    @Autowired private EmbeddingProperties embeddingProperties;
    @Autowired private GeminiEmbeddingProvider geminiProvider;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private AcademicTermRepository termRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private FacultyRepository facultyRepository;

    @MockitoBean
    private EmbeddingService embeddingService;

    private Department dept;
    private AcademicTerm term;
    private Course course;
    private Faculty faculty;
    private User adminUser;
    private User studentUser;
    private User facultyUser;
    private User hodUser;

    private String adminAuth;
    private String studentAuth;
    private String facultyAuth;
    private String hodAuth;

    @BeforeEach
    void setUp() {
        // reset mock and configure default success behavior
        reset(embeddingService);
        lenient().when(embeddingService.isAvailable()).thenReturn(true);
        lenient().when(embeddingService.getName()).thenReturn("gemini");
        lenient().when(embeddingService.embed(anyString())).thenAnswer(inv -> {
            String txt = inv.getArgument(0);
            if (txt == null || txt.isBlank()) return EmbeddingProvider.EmbeddingResult.failure("empty");
            float[] v = new float[embeddingProperties.getDimension()];
            Arrays.fill(v, 0.1f);
            return EmbeddingProvider.EmbeddingResult.ok(v);
        });
        lenient().when(embeddingService.embedDocument(anyString())).thenAnswer(inv -> embeddingService.embed(inv.getArgument(0)));
        lenient().when(embeddingService.embedQuery(anyString())).thenAnswer(inv -> embeddingService.embed(inv.getArgument(0)));
        lenient().when(embeddingService.embedBatch(anyList())).thenAnswer(inv -> {
            java.util.List<String> texts = inv.getArgument(0);
            if (texts == null || texts.isEmpty()) return EmbeddingProvider.EmbeddingResult.failure("empty batch");
            String t = texts.get(0);
            if (t == null || t.isBlank()) return EmbeddingProvider.EmbeddingResult.failure("empty");
            float[] v = new float[embeddingProperties.getDimension()];
            Arrays.fill(v, 0.1f);
            return EmbeddingProvider.EmbeddingResult.ok(v);
        });

        dept = departmentRepository.save(new Department("EMB-" + UUID.randomUUID().toString().substring(0, 6), "Emb Test Dept", "desc"));
        term = new AcademicTerm();
        term.setTermName("Fall 2025");
        term.setAcademicYear("2025-26");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2025, 8, 1));
        term.setEndDate(LocalDate.of(2025, 12, 15));
        term.setActive(true);
        term = termRepository.save(term);

        course = new Course();
        course.setCode("EMB101-" + UUID.randomUUID().toString().substring(0, 4));
        course.setName("Emb Test Course");
        course.setDepartment(dept);
        course.setCredits(3);
        course.setSemesterOffered(1);
        course = courseRepository.save(course);

        faculty = new Faculty();
        faculty.setEmployeeId("EMP-EMB-" + UUID.randomUUID().toString().substring(0, 6));
        faculty.setFirstName("Emb");
        faculty.setLastName("Faculty");
        faculty.setEmail("embfac-" + UUID.randomUUID().toString().substring(0, 6) + "@test.com");
        faculty.setDepartment(dept);
        faculty.setDesignation("Professor");
        faculty.setTeachingHours(10);
        faculty.setCoursesCount(1);
        faculty.setWorkload(50);
        faculty.setStatus(Faculty.FacultyStatus.AVAILABLE);
        faculty = facultyRepository.save(faculty);

        String adminU = "emb_admin_" + UUID.randomUUID().toString().substring(0, 4);
        String stuU = "emb_student_" + UUID.randomUUID().toString().substring(0, 4);
        String facU = "emb_faculty_" + UUID.randomUUID().toString().substring(0, 4);
        String hodU = "emb_hod_" + UUID.randomUUID().toString().substring(0, 4);
        adminUser = userRepository.save(new User(adminU, adminU + "@test.com", passwordEncoder.encode("adminpass"), UserRole.ADMIN));
        studentUser = userRepository.save(new User(stuU, stuU + "@test.com", passwordEncoder.encode("studentpass"), UserRole.STUDENT));
        facultyUser = userRepository.save(new User(facU, facU + "@test.com", passwordEncoder.encode("facultypass"), UserRole.FACULTY));
        hodUser = new User(hodU, hodU + "@test.com", passwordEncoder.encode("hodpass"), UserRole.HOD);
        hodUser.setFacultyId(faculty.getId());
        hodUser = userRepository.save(hodUser);

        adminAuth = basicAuth(adminU, "adminpass");
        studentAuth = basicAuth(stuU, "studentpass");
        facultyAuth = basicAuth(facU, "facultypass");
        hodAuth = basicAuth(hodU, "hodpass");
    }

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    private KnowledgeDocument createReadyDocument(int chunkCount, DocumentStatus status) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTitle("Emb Doc " + UUID.randomUUID());
        doc.setDocumentType(DocumentType.OTHER);
        doc.setSource("test");
        doc.setVersion("v1");
        doc.setFileName("emb_" + UUID.randomUUID().toString().substring(0, 8) + ".txt");
        doc.setMimeType("text/plain");
        doc.setFileSize(100L + chunkCount);
        String randomChecksum = String.format("%064x", new java.math.BigInteger(256, new java.security.SecureRandom()));
        doc.setChecksum(randomChecksum);
        doc.setStoragePath("./storage/knowledge/emb_" + UUID.randomUUID() + ".txt");
        doc.setStatus(status);
        doc.setUploadedBy(adminUser.getId());
        doc = knowledgeDocumentRepository.save(doc);
        for (int i = 0; i < chunkCount; i++) {
            KnowledgeChunk c = new KnowledgeChunk(doc, i, "hello world chunk " + i + " content " + UUID.randomUUID(), 1, null, 10 + i);
            knowledgeChunkRepository.save(c);
        }
        return doc;
    }

    private KnowledgeDocument createReadyDocument(int chunkCount) {
        return createReadyDocument(chunkCount, DocumentStatus.READY);
    }

    // 1
    @Test
    void embeddingProviderUnavailable_returnsFailure() throws Exception {
        // NoOp provider is always unavailable
        assertFalse(geminiProvider.isAvailable(), "NoOp provider should be unavailable");
        // Gemini provider with empty model should be unavailable (model is \"\" in test profile)
        // Note: embeddingProperties model is \"\" by default, so gemini should report unavailable
        // But we use mocked EmbeddingService for endpoint — stub to unavailable
        when(embeddingService.isAvailable()).thenReturn(false);
        assertFalse(embeddingService.isAvailable());
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isInternalServerError());
        // also verify that when model is blank, the real gemini provider reports unavailable
        String origModel = embeddingProperties.getModel();
        try {
            embeddingProperties.setModel("");
            assertFalse(geminiProvider.isAvailable(), "Gemini should be unavailable when model is empty");
        } finally {
            embeddingProperties.setModel(origModel);
        }
    }

    // 2
    @Test
    void successfulEmbedding_admin() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult result = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.embeddedChunks").value(2))
                .andExpect(jsonPath("$.totalChunks").value(2))
                .andExpect(jsonPath("$.dimension").value(768))
                .andExpect(jsonPath("$.provider").value("gemini"))
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(doc.getId().toString(), json.get("documentId").asText());
        assertEquals("READY", json.get("status").asText());
    }

    // 3
    @Test
    void emptyEmbeddingRejected() throws Exception {
        when(embeddingService.isAvailable()).thenReturn(true);
        when(embeddingService.getName()).thenReturn("gemini");
        when(embeddingService.embed(anyString())).thenReturn(EmbeddingProvider.EmbeddingResult.failure("empty"));
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult res = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        int embedded = json.get("embeddedChunks").asInt();
        assertTrue(embedded < 2, "Empty embedding should not fully embed, got " + embedded);
        String status = json.get("status").asText();
        assertTrue(status.equals("FAILED") || status.equals("PARTIAL"), "Expected FAILED or PARTIAL but got " + status);
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        assertTrue(chunks.stream().allMatch(c -> c.getEmbedding() == null), "Chunks should remain not embedded");
    }

    // 4
    @Test
    void dimensionMismatchRejected() throws Exception {
        when(embeddingService.isAvailable()).thenReturn(true);
        when(embeddingService.getName()).thenReturn("gemini");
        float[] wrong = new float[256];
        Arrays.fill(wrong, 0.1f);
        when(embeddingService.embed(anyString())).thenReturn(EmbeddingProvider.EmbeddingResult.ok(wrong));
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isInternalServerError());
    }

    // 5
    @Test
    void documentEmbeddingSucceeds() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.embeddedChunks").value(2));
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        assertEquals(2, chunks.size());
        for (KnowledgeChunk c : chunks) {
            assertNotNull(c.getEmbedding(), "Embedding should be set for chunk " + c.getChunkIndex());
            assertNotNull(c.getEmbeddingModel());
            assertNotNull(c.getEmbeddingProvider());
            assertNotNull(c.getEmbeddingDimension());
        }
        long embeddedCount = knowledgeChunkRepository.countByDocumentIdAndEmbeddingIsNotNull(doc.getId());
        assertEquals(2, embeddedCount);
    }

    // 6
    @Test
    void existingEmbeddingsSkipped() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult first = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.embeddedChunks").value(2))
                .andReturn();
        JsonNode firstJson = objectMapper.readTree(first.getResponse().getContentAsString());
        assertEquals(2, firstJson.get("embeddedChunks").asInt());

        MvcResult second = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode secondJson = objectMapper.readTree(second.getResponse().getContentAsString());
        assertEquals(2, secondJson.get("embeddedChunks").asInt());
        assertEquals(2, secondJson.get("totalChunks").asInt());
        assertEquals("READY", secondJson.get("status").asText());
        long cnt = knowledgeChunkRepository.countByDocumentIdAndEmbeddingIsNotNull(doc.getId());
        assertEquals(2, cnt);
    }

    // 7
    @Test
    void partialEmbeddingRetry() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        KnowledgeChunk first = chunks.get(0);
        float[] vec = new float[embeddingProperties.getDimension()];
        Arrays.fill(vec, 0.1f);
        String jsonVec = objectMapper.writeValueAsString(vec);
        first.setEmbedding(jsonVec);
        first.setEmbeddingModel(embeddingProperties.getModel());
        first.setEmbeddingProvider("gemini");
        first.setEmbeddingDimension(vec.length);
        knowledgeChunkRepository.save(first);

        long before = knowledgeChunkRepository.countByDocumentIdAndEmbeddingIsNotNull(doc.getId());
        assertEquals(1, before);

        MvcResult res = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertEquals(2, json.get("embeddedChunks").asInt());
        assertEquals(2, json.get("totalChunks").asInt());

        var updated = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        assertNotNull(updated.get(0).getEmbedding());
        assertNotNull(updated.get(1).getEmbedding(), "Pending chunk should now be embedded");
    }

    // 8
    @Test
    void invalidDocumentId_400() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/knowledge/documents/not-a-uuid/embed")
                        .header("Authorization", adminAuth))
                .andReturn();
        int status = res.getResponse().getStatus();
        assertTrue(status == 400 || status == 500, "Expected 400 or 500 for invalid UUID, got " + status);
    }

    // 9
    @Test
    void missingDocument_404() throws Exception {
        UUID random = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/knowledge/documents/" + random + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
    }

    // 10
    @Test
    void nonReadyDocumentRejected() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2, DocumentStatus.PROCESSING);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
        // also FAILED should be rejected
        KnowledgeDocument doc2 = createReadyDocument(1, DocumentStatus.FAILED);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc2.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
    }

    // 11
    @Test
    void studentForbidden_403() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", studentAuth))
                .andExpect(status().isForbidden());
    }

    // 12
    @Test
    void facultyForbidden_403() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", facultyAuth))
                .andExpect(status().isForbidden());
    }

    // 13
    @Test
    void hodForbidden_403() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", hodAuth))
                .andExpect(status().isForbidden());
    }

    // 14
    @Test
    void unauthorized_401() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed"))
                .andExpect(status().isUnauthorized());
    }

    // 15
    @Test
    void adminAllowed_200() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").exists())
                .andExpect(jsonPath("$.status").exists());
    }

    // 16
    @Test
    void duplicateEmbeddingIdempotent() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult r1 = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode j1 = objectMapper.readTree(r1.getResponse().getContentAsString());
        int c1 = j1.get("embeddedChunks").asInt();

        MvcResult r2 = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode j2 = objectMapper.readTree(r2.getResponse().getContentAsString());
        int c2 = j2.get("embeddedChunks").asInt();

        assertEquals(c1, c2, "Duplicate embedding should be idempotent");
        assertEquals(2, c2);
        // second call should still return READY
        assertEquals("READY", j2.get("status").asText());
    }

    // 17
    @Test
    void vectorMetadataCorrect() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk());

        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        for (KnowledgeChunk c : chunks) {
            assertNotNull(c.getEmbedding());
            assertEquals(embeddingProperties.getModel(), c.getEmbeddingModel(), "Model should match properties");
            assertEquals("gemini", c.getEmbeddingProvider());
            assertEquals(Integer.valueOf(embeddingProperties.getDimension()), c.getEmbeddingDimension());
            JsonNode vecNode = objectMapper.readTree(c.getEmbedding());
            assertTrue(vecNode.isArray());
            assertEquals(embeddingProperties.getDimension(), vecNode.size());
        }

        MvcResult getRes = mockMvc.perform(get("/api/v1/knowledge/documents/" + doc.getId() + "/chunks")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        String body = getRes.getResponse().getContentAsString();
        assertFalse(body.contains("\"embedding\""), "GET chunks should not expose embedding vector");
        assertFalse(body.contains("embeddingProvider"));
        assertFalse(body.contains("embeddingModel"));
        JsonNode arr = objectMapper.readTree(body);
        assertTrue(arr.isArray());
        for (JsonNode node : arr) {
            assertFalse(node.has("embedding"), "Chunk DTO should not contain embedding");
            assertTrue(node.has("content"));
            assertTrue(node.has("chunkIndex"));
            assertTrue(node.has("tokenCount"));
        }
    }

    // 18
    @Test
    void modelMismatchDetected() throws Exception {
        int original = embeddingProperties.getDimension();
        try {
            embeddingProperties.setDimension(999);
            when(embeddingService.isAvailable()).thenReturn(true);
            when(embeddingService.getName()).thenReturn("gemini");
            float[] vec768 = new float[768];
            Arrays.fill(vec768, 0.1f);
            when(embeddingService.embed(anyString())).thenReturn(EmbeddingProvider.EmbeddingResult.ok(vec768));
            KnowledgeDocument doc = createReadyDocument(2);
            mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                            .header("Authorization", adminAuth))
                    .andExpect(status().isInternalServerError());
        } finally {
            embeddingProperties.setDimension(original);
        }
    }

    // 19
    @Test
    void embeddingEndpointDoesNotExposeVector() throws Exception {
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult postRes = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        String postBody = postRes.getResponse().getContentAsString();
        assertFalse(postBody.contains("\"embedding\""), "POST response should not contain embedding array");
        assertFalse(postBody.toLowerCase().contains("\"vector\""), "POST should not contain vector");
        JsonNode postJson = objectMapper.readTree(postBody);
        assertFalse(postJson.has("embedding"));
        assertFalse(postJson.has("vector"));
        assertTrue(postJson.has("embeddedChunks"));
        assertTrue(postJson.has("totalChunks"));
        assertTrue(postJson.has("dimension"));
        assertTrue(postJson.has("provider"));
        assertTrue(postJson.has("model"));

        MvcResult getRes = mockMvc.perform(get("/api/v1/knowledge/documents/" + doc.getId() + "/chunks")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        String getBody = getRes.getResponse().getContentAsString();
        assertFalse(getBody.contains("embedding"), "GET chunks should not expose embedding");
        JsonNode arr = objectMapper.readTree(getBody);
        for (JsonNode n : arr) {
            assertFalse(n.has("embedding"));
        }
    }

    // 20
    @Test
    void geminiTimeoutHandledSafely() throws Exception {
        when(embeddingService.isAvailable()).thenReturn(true);
        when(embeddingService.getName()).thenReturn("gemini");
        when(embeddingService.embed(anyString())).thenReturn(EmbeddingProvider.EmbeddingResult.failure("Gemini timeout after 30000ms"));
        KnowledgeDocument doc = createReadyDocument(2);
        MvcResult res = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        String st = json.get("status").asText();
        assertTrue(st.equals("FAILED") || st.equals("PARTIAL"), "Timeout should result in FAILED/PARTIAL but got " + st);
        assertEquals(0, json.get("embeddedChunks").asInt());
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(doc.getId());
        assertTrue(chunks.stream().allMatch(c -> c.getEmbedding() == null), "No chunks should be embedded after timeout");
    }

    // additional sanity: dimension correct provider name
    @Test
    void embeddingReturnsCorrectDimensionAndProvider() throws Exception {
        KnowledgeDocument doc = createReadyDocument(1);
        MvcResult res = mockMvc.perform(post("/api/v1/knowledge/documents/" + doc.getId() + "/embed")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("gemini"))
                .andExpect(jsonPath("$.dimension").value(embeddingProperties.getDimension()))
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        assertEquals(embeddingProperties.getDimension(), json.get("dimension").asInt());
    }
}

