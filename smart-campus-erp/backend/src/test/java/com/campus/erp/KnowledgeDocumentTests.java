package com.campus.erp;

import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.knowledge.KnowledgeChunkRepository;
import com.campus.erp.knowledge.KnowledgeDocumentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KnowledgeDocumentTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private KnowledgeDocumentRepository knowledgeDocumentRepository;
    @Autowired private KnowledgeChunkRepository knowledgeChunkRepository;

    private User adminUser;
    private User facultyUser;
    private User studentUser;

    private String adminAuth;
    private String facultyAuth;
    private String studentAuth;

    @BeforeEach
    void setUp() {
        adminUser = userRepository.save(new User("kdadmin", "kdadmin@test.com", passwordEncoder.encode("adminpass"), UserRole.ADMIN));
        facultyUser = userRepository.save(new User("kdfaculty", "kdfaculty@test.com", passwordEncoder.encode("facultypass"), UserRole.FACULTY));
        studentUser = userRepository.save(new User("kdstudent", "kdstudent@test.com", passwordEncoder.encode("studentpass"), UserRole.STUDENT));

        adminAuth = basicAuth("kdadmin", "adminpass");
        facultyAuth = basicAuth("kdfaculty", "facultypass");
        studentAuth = basicAuth("kdstudent", "studentpass");
    }

    private String basicAuth(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
    }

    private byte[] createPdfWithText(String text) throws Exception {
        PDDocument doc = new PDDocument();
        PDPage page = new PDPage();
        doc.addPage(page);
        PDPageContentStream cs = new PDPageContentStream(doc, page);
        cs.beginText();
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
        cs.newLineAtOffset(100, 700);
        cs.showText(text);
        cs.endText();
        cs.close();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        doc.save(baos);
        doc.close();
        return baos.toByteArray();
    }

    private byte[] createEmptyPdf() throws Exception {
        PDDocument doc = new PDDocument();
        PDPage page = new PDPage();
        doc.addPage(page);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        doc.save(baos);
        doc.close();
        return baos.toByteArray();
    }

    // 1
    @Test
    void adminUploadPdf_success() throws Exception {
        byte[] pdfBytes = createPdfWithText("Hello Attendance Policy");
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", pdfBytes);

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Attendance Policy Doc")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.title").value("Attendance Policy Doc"))
                .andExpect(jsonPath("$.chunkCount").isNumber())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("READY", json.get("status").asText());
        assertTrue(json.get("chunkCount").asLong() > 0);
    }

    // 2
    @Test
    void studentUpload_denied_403() throws Exception {
        byte[] pdfBytes = createPdfWithText("Hello Attendance Policy");
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", pdfBytes);

        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Student Attempt")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .header("Authorization", studentAuth))
                .andExpect(status().isForbidden());
    }

    // 3
    @Test
    void facultyUpload_denied_403() throws Exception {
        byte[] pdfBytes = createPdfWithText("Hello Attendance Policy");
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", pdfBytes);

        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Faculty Attempt")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .header("Authorization", facultyAuth))
                .andExpect(status().isForbidden());
    }

    // 4
    @Test
    void unsupportedFile_rejected_400() throws Exception {
        MockMultipartFile exeFile = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "MZ fake exe".getBytes());
        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(exeFile)
                        .param("title", "Bad Exe")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());

        MockMultipartFile jpgFile = new MockMultipartFile("file", "image.jpg", "image/jpeg", new byte[]{ (byte)0xFF, (byte)0xD8, 0x00, 0x01 });
        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(jpgFile)
                        .param("title", "Bad Jpg")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
    }

    // 5
    @Test
    void oversizedFile_rejected_400() throws Exception {
        byte[] large = new byte[11 * 1024 * 1024];
        for (int i = 0; i < large.length; i++) large[i] = (byte) 'a';
        MockMultipartFile file = new MockMultipartFile("file", "large.pdf", "application/pdf", large);

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Large File")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andReturn();
        int status = result.getResponse().getStatus();
        assertTrue(status == 400 || status == 413, "Expected 400 or 413 for oversized, got " + status);
    }

    // 6
    @Test
    void emptyFile_rejected_400() throws Exception {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);
        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(empty)
                        .param("title", "Empty")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
    }

    // 7
    @Test
    void txtIngestion_success() throws Exception {
        String content = "This is a small txt file for attendance policy testing. It contains important rules.";
        MockMultipartFile file = new MockMultipartFile("file", "policy.txt", "text/plain", content.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Txt Policy")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.chunkCount").isNumber())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("READY", json.get("status").asText());
        long chunkCount = json.get("chunkCount").asLong();
        assertTrue(chunkCount > 0);
        // verify chunks persisted via repository
        String id = json.get("id").asText();
        java.util.UUID docId = java.util.UUID.fromString(id);
        long count = knowledgeChunkRepository.countByDocumentId(docId);
        assertTrue(count > 0);
    }

    // 8
    @Test
    void pdfTextExtraction_success() throws Exception {
        byte[] pdfBytes = createPdfWithText("Hello Attendance Policy");
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", pdfBytes);

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "PDF Extraction")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        java.util.UUID docId = java.util.UUID.fromString(json.get("id").asText());
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(docId);
        assertFalse(chunks.isEmpty());
        boolean contains = chunks.stream().anyMatch(c -> c.getContent().contains("Hello Attendance Policy"));
        assertTrue(contains, "Extracted chunk should contain PDF text");
    }

    // 9
    @Test
    void chunkCreation_chunksPersisted() throws Exception {
        String content = "Chunk test content. ".repeat(200); // ~3800 chars should give >1 chunk
        MockMultipartFile file = new MockMultipartFile("file", "chunk.txt", "text/plain", content.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Chunk Persist")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        java.util.UUID docId = java.util.UUID.fromString(json.get("id").asText());
        long count = knowledgeChunkRepository.countByDocumentId(docId);
        assertTrue(count > 0, "Chunks should be persisted");
        List<?> list = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(docId);
        assertEquals(count, list.size());
    }

    // 10
    @Test
    void chunkOverlap_behavior() throws Exception {
        // Build long txt >5000 chars with sections to force overlap
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append("Section ").append(i).append(" content: Lorem ipsum dolor sit amet consectetur adipiscing elit. ");
            sb.append("Chunk overlap testing ensures suffix of previous chunk appears in next chunk prefix. ");
            if (i % 5 == 0) sb.append("\n\n");
        }
        String longText = sb.toString();
        assertTrue(longText.length() > 5000, "Need >5000 chars, got " + longText.length());
        MockMultipartFile file = new MockMultipartFile("file", "long.txt", "text/plain", longText.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Overlap Test")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        java.util.UUID docId = java.util.UUID.fromString(json.get("id").asText());
        var chunks = knowledgeChunkRepository.findByDocumentIdOrderByChunkIndex(docId);
        assertTrue(chunks.size() > 1, "Need at least 2 chunks to test overlap, got " + chunks.size());
        String c0 = chunks.get(0).getContent();
        String c1 = chunks.get(1).getContent();
        // Take suffix of c0 (last 100 chars) and verify substring appears in c1 prefix (first 500 chars)
        String suffix = c0.length() > 100 ? c0.substring(c0.length() - 100) : c0;
        String prefix = c1.length() > 500 ? c1.substring(0, 500) : c1;
        // Use trimmed overlap portion of 50 chars from center of suffix
        String probe = suffix.trim();
        if (probe.length() > 50) probe = probe.substring(probe.length() - 50).trim();
        // Search for at least 20 char substring overlap
        boolean overlapFound = false;
        if (probe.length() >= 20) {
            String sub = probe.substring(0, 20);
            if (prefix.contains(sub) || c1.contains(sub)) overlapFound = true;
            if (!overlapFound) {
                String sub2 = probe.substring(probe.length() - 20);
                if (prefix.contains(sub2) || c1.contains(sub2)) overlapFound = true;
            }
        } else {
            overlapFound = c1.contains(probe);
        }
        // Alternative robust check: any 15-char slice from suffix appears in c1
        if (!overlapFound && suffix.length() >= 15) {
            for (int i = 0; i <= suffix.length() - 15; i += 15) {
                String slice = suffix.substring(i, Math.min(i + 15, suffix.length())).trim();
                if (slice.length() >= 10 && c1.contains(slice)) { overlapFound = true; break; }
            }
        }
        assertTrue(overlapFound, "Chunk overlap not found: c0 suffix not in c1. c0 tail: [" + suffix + "] c1 prefix: [" + prefix.substring(0, Math.min(200, prefix.length())) + "]");
    }

    // 11
    @Test
    void metadataPersisted() throws Exception {
        String content = "Metadata test content for verification.";
        byte[] bytes = content.getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "meta.txt", "text/plain", bytes);

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Meta Title")
                        .param("documentType", "ATTENDANCE_POLICY")
                        .param("source", "TestSource")
                        .param("version", "v1.0")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        java.util.UUID docId = java.util.UUID.fromString(json.get("id").asText());
        var docOpt = knowledgeDocumentRepository.findById(docId);
        assertTrue(docOpt.isPresent());
        var doc = docOpt.get();
        assertEquals("Meta Title", doc.getTitle());
        assertEquals("ATTENDANCE_POLICY", doc.getDocumentType().name());
        assertEquals("TestSource", doc.getSource());
        assertEquals("v1.0", doc.getVersion());
        assertEquals("meta.txt", doc.getFileName());
        assertEquals("text/plain", doc.getMimeType());
        assertEquals((Long) (long) bytes.length, doc.getFileSize());
        assertNotNull(doc.getChecksum());
        assertFalse(doc.getChecksum().isBlank());
        assertEquals("READY", doc.getStatus().name());
        // also verify JSON fields match
        assertEquals("Meta Title", json.get("title").asText());
        assertEquals("ATTENDANCE_POLICY", json.get("documentType").asText());
        assertEquals("TestSource", json.get("source").asText());
        assertEquals("v1.0", json.get("version").asText());
        assertEquals("meta.txt", json.get("fileName").asText());
        assertEquals("text/plain", json.get("mimeType").asText());
        assertEquals(bytes.length, json.get("fileSize").asLong());
        assertEquals(doc.getChecksum(), json.get("checksum").asText());
        assertEquals("READY", json.get("status").asText());
    }

    // 12
    @Test
    void duplicateChecksum_rejected_409() throws Exception {
        String content = "Duplicate content test " + System.nanoTime();
        MockMultipartFile file1 = new MockMultipartFile("file", "dup.txt", "text/plain", content.getBytes());
        MockMultipartFile file2 = new MockMultipartFile("file", "dup.txt", "text/plain", content.getBytes());

        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file1)
                        .param("title", "Dup1")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk());

        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file2)
                        .param("title", "Dup2")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isConflict());
    }

    // 13
    @Test
    void pathTraversalFilename_rejected_400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../../etc/passwd.txt", "text/plain", "evil".getBytes());
        mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Traversal")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isBadRequest());
    }

    // 14
    @Test
    void extractionFailure_failed() throws Exception {
        byte[] emptyPdf = createEmptyPdf();
        MockMultipartFile file = new MockMultipartFile("file", "empty.pdf", "application/pdf", emptyPdf);

        MvcResult result = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "Empty PDF")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andReturn();
        int status = result.getResponse().getStatus();
        // Expect 400 or 500, but not 200; alternatively if 200 then status FAILED
        if (status == 200) {
            JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
            String docStatus = json.has("status") ? json.get("status").asText() : "";
            assertEquals("FAILED", docStatus, "Empty PDF should result in FAILED status if returns 200");
        } else {
            assertTrue(status == 400 || status == 500, "Expected 400 or 500 for empty PDF, got " + status);
            // Try to verify FAILED document persisted if transaction not rolled back
            // Look for document with checksum of emptyPdf
            String checksum = com.campus.erp.knowledge.KnowledgeDocumentService.sha256(emptyPdf);
            var opt = knowledgeDocumentRepository.findByChecksum(checksum);
            if (opt.isPresent()) {
                assertEquals("FAILED", opt.get().getStatus().name());
            }
        }
    }

    // 15
    @Test
    void documentListPagination_success() throws Exception {
        // upload 3 docs with unique content
        for (int i = 0; i < 3; i++) {
            String content = "Pagination doc " + i + " unique " + System.nanoTime() + " " + "x".repeat(100);
            MockMultipartFile f = new MockMultipartFile("file", "page" + i + "_" + System.nanoTime() + ".txt", "text/plain", content.getBytes());
            mockMvc.perform(multipart("/api/v1/knowledge/documents")
                            .file(f)
                            .param("title", "PageDoc " + i)
                            .param("documentType", "OTHER")
                            .header("Authorization", adminAuth))
                    .andExpect(status().isOk());
        }

        MvcResult result = mockMvc.perform(get("/api/v1/knowledge/documents")
                        .param("page", "0")
                        .param("size", "2")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        int totalElements = json.get("totalElements").asInt();
        assertTrue(totalElements >= 3, "totalElements should be >=3, got " + totalElements);
        int totalPages = json.get("totalPages").asInt();
        assertTrue(totalPages >= 2);
    }

    // 16
    @Test
    void unauthorizedAccess_401() throws Exception {
        mockMvc.perform(get("/api/v1/knowledge/documents")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCannotListKnowledgeDocumentsWithoutAnAudiencePolicy() throws Exception {
        mockMvc.perform(get("/api/v1/knowledge/documents")
                        .header("Authorization", studentAuth))
                .andExpect(status().isForbidden());
    }

    // 17
    @Test
    void getDocumentById_success() throws Exception {
        String content = "Get by id content " + System.nanoTime();
        MockMultipartFile file = new MockMultipartFile("file", "getbyid.txt", "text/plain", content.getBytes());
        MvcResult upload = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "GetById Title")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(upload.getResponse().getContentAsString());
        String id = json.get("id").asText();

        mockMvc.perform(get("/api/v1/knowledge/documents/" + id)
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("GetById Title"))
                .andExpect(jsonPath("$.status").value("READY"));
    }

    // 18
    @Test
    void getChunks_success() throws Exception {
        String content = "Chunk retrieval test content ".repeat(50);
        MockMultipartFile file = new MockMultipartFile("file", "getchunks.txt", "text/plain", content.getBytes());
        MvcResult upload = mockMvc.perform(multipart("/api/v1/knowledge/documents")
                        .file(file)
                        .param("title", "GetChunks Title")
                        .param("documentType", "OTHER")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(upload.getResponse().getContentAsString());
        String id = json.get("id").asText();

        MvcResult chunksResult = mockMvc.perform(get("/api/v1/knowledge/documents/" + id + "/chunks")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        JsonNode chunksJson = objectMapper.readTree(chunksResult.getResponse().getContentAsString());
        assertTrue(chunksJson.isArray());
        assertTrue(chunksJson.size() > 0);
        // verify chunk fields
        JsonNode first = chunksJson.get(0);
        assertTrue(first.has("content"));
        assertTrue(first.has("chunkIndex"));
        assertTrue(first.has("tokenCount"));
    }
}

