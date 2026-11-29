package com.campus.erp.knowledge;

import com.campus.erp.attendance.InstitutionalPolicyRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@org.springframework.context.annotation.Profile("dev")
@ConditionalOnProperty(name = "campus.demo-seed-enabled", havingValue = "true")
public class KnowledgeSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeSeeder.class);

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final DocumentChunker chunker;
    private final DocumentTextExtractor extractor;
    private final InstitutionalPolicyRepository policyRepository;
    private final EmbeddingService embeddingService;
    private final EmbeddingProperties embeddingProperties;
    private final ObjectMapper objectMapper;

    public KnowledgeSeeder(KnowledgeDocumentRepository documentRepository,
                           KnowledgeChunkRepository chunkRepository,
                           DocumentChunker chunker,
                           DocumentTextExtractor extractor,
                           InstitutionalPolicyRepository policyRepository,
                           EmbeddingService embeddingService,
                           EmbeddingProperties embeddingProperties,
                           ObjectMapper objectMapper) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.chunker = chunker;
        this.extractor = extractor;
        this.policyRepository = policyRepository;
        this.embeddingService = embeddingService;
        this.embeddingProperties = embeddingProperties;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            if (documentRepository.count() > 0) return;

            log.info("KnowledgeSeeder: Initializing institutional documents for MIT-ADT University CampusOS...");

            // 1. Institutional Attendance Policy
            var policyOpt = policyRepository.findByPolicyKey("minimum_attendance_percentage");
            com.campus.erp.attendance.InstitutionalPolicy policy = policyOpt.orElseGet(() ->
                policyRepository.save(new com.campus.erp.attendance.InstitutionalPolicy("minimum_attendance_percentage", "75.0", "Minimum required attendance percentage for examination eligibility"))
            );

            String attendancePolicy = """
                MIT Art, Design and Technology University — Institutional Attendance Policy & Intervention Framework
                
                Section: Minimum Attendance Threshold
                All registered undergraduate and postgraduate students must maintain a minimum attendance of 75.0% in every theory and practical/laboratory course during each semester to remain eligible for End-Semester Examinations (ESE). Attendance percentage is computed strictly as: (Attended Sessions / Total Conducted Sessions) * 100.
                
                Section: Proactive Attendance Warnings & Intervention
                1. Tier 1 Caution (Yellow Alert): Students whose cumulative attendance drops between 75.0% and 80.0% receive an automated advisory notice encouraging regular attendance before they risk debarment.
                2. Tier 2 Attendance Intervention (Red Alert): Students with attendance falling below 75.0% enter mandatory Attendance Intervention. Mentors, HODs, and parents are notified automatically through CampusOS.
                3. Examination Debarment: Students below 75.0% attendance without sanctioned condonation are debarred and their examination hall tickets are automatically withheld.
                
                Section: Condonation of Attendance Shortage
                Condonation of up to 10% attendance shortage (down to a minimum of 65.0%) may be sanctioned by the competent university authority solely on medical grounds (with verified civil hospital documentation) or official university representation in sports, technical symposia, or cultural festivals.
                """;
            seedDocument("Institutional Attendance Policy & Intervention Norms", DocumentType.ATTENDANCE_POLICY, "attendance_policy.txt", attendancePolicy);

            // 2. Examination, Evaluation & Grading Regulations
            String examRegulations = """
                MIT Art, Design and Technology University — Examination, Grading & Academic Evaluation Regulations
                
                Section: Choice Based Credit System (CBCS) & 10-Point Relative Grading Scale
                The university follows a 10-point relative letter grading framework:
                - Grade O (Outstanding): Grade Point 10.0 (Percentage Marks >= 90%)
                - Grade A+ (Excellent): Grade Point 9.0 (Percentage Marks 80% to 89%)
                - Grade A (Very Good): Grade Point 8.0 (Percentage Marks 70% to 79%)
                - Grade B+ (Good): Grade Point 7.0 (Percentage Marks 60% to 69%)
                - Grade B (Above Average): Grade Point 6.0 (Percentage Marks 55% to 59%)
                - Grade C (Average): Grade Point 5.0 (Percentage Marks 50% to 54%)
                - Grade P (Pass): Grade Point 4.0 (Percentage Marks 40% to 49%)
                - Grade F (Fail): Grade Point 0.0 (Percentage Marks < 40% or absent)
                
                Section: Minimum Passing Criteria & SGPA/CGPA Computation
                To successfully pass a course, a student must secure at least Grade P (4.0).
                Semester Grade Point Average (SGPA) = Sum(Course Credits * Grade Points) / Sum(Course Credits).
                Cumulative Grade Point Average (CGPA) = Cumulative weighted average of all passed credits across all completed semesters.
                Students with active backlog courses (Grade F) are permitted to register for remedial supplementary examinations in subsequent terms.
                
                Section: Examination Eligibility & Hall Ticket Generation
                Students are eligible to write end-semester examinations only if they satisfy:
                1. Minimum course attendance of 75.0%.
                2. Full clearance of academic dues and outstanding semester tuition fees.
                3. Verification of all mandatory document vaults on CampusOS.
                """;
            seedDocument("Examination, Evaluation & CBCS Grading Regulations", DocumentType.EXAMINATION_POLICY, "examination_grading_policy.txt", examRegulations);

            // 3. MIT-ADT University Profile & Schools
            String universityProfile = """
                MIT Art, Design and Technology University (MIT-ADT University), Pune — Institutional Profile
                
                Section: University Overview & Heritage
                MIT Art, Design and Technology University is a premier multidisciplinary state-private university established under the Government of Maharashtra Act. Located at the historic Rajbaug Educational Campus, Loni Kalbhor, Pune - 412201, the university spans over 125 acres of state-of-the-art academic and research infrastructure.
                
                Section: Constituent Schools & Departments
                - School of Computing: Computer Science & Engineering, Artificial Intelligence & Machine Learning, Data Analytics, Cybersecurity.
                - School of Engineering & Sciences: Mechanical Engineering, Civil Engineering, Aerospace, Electronics & Communication.
                - School of Design / MIT Institute of Design: Industrial Design, UX/UI Interaction Design, Communication Design, Fashion Design.
                - School of Fine Arts and Applied Arts.
                
                Section: Active Student Population in CampusOS
                CampusOS currently maintains live ERP records for 2,645 enrolled students ingested from the active university master enrollment register.
                A representative computing student in the portal is Vaishanavee Ghadge (Enrollment: ADT23SOCB0001) in the School of Computing.
                """;
            seedDocument("MIT-ADT University Institutional Profile & Schools", DocumentType.ACADEMIC_REGULATION, "mit_university_profile.txt", universityProfile);

            // 4. CampusOS Smart Campus ERP Architecture & Modules
            String erpArchitecture = """
                CampusOS — Modern Multi-Tenant Smart Campus ERP Platform Architecture
                
                Section: System Mission & Overview
                CampusOS is an enterprise-grade digital operating system designed specifically for higher education institutions. It unifies administrative workflows, academic operations, financial intelligence, and autonomous student support into a high-performance, real-time portal.
                
                Section: Key Modules & Functional Capabilities
                1. Student Lifecycle Management: Real-time profiles, biographic information, live two-way sync between admin configurations and student portal.
                2. Real-Time Attendance Engine: Daily lecture logging, faculty session marking, biometric/RFID device integration, and live at-risk threshold alerts.
                3. Examination & Grading Engine: Automated hall ticket generation, marks entry, SGPA/CGPA computation, relative grade distribution, and official PDF transcript exports.
                4. Financial Intelligence Radar: Online fee invoicing, partial payments, scholarship concessions, category breakdowns, and revenue trajectory tracking.
                5. Career & Placement Intelligence (T&P): Campus drive scheduling, student eligibility screening (minimum 6.0 CGPA, 75% attendance, 0 active backlogs), package analytics, and student readiness metrics.
                6. Autonomous AI Copilot: LLM-powered natural language queries grounded in real database tools and institutional RAG documents, operating with a strict Zero-Mutation guarantee (AI advises without direct database write permissions).
                """;
            seedDocument("CampusOS ERP Architecture & Functional Capabilities", DocumentType.ADMINISTRATIVE_NOTICE, "campusos_architecture.txt", erpArchitecture);

            // 5. Training, Placement & Career Cell Guidelines
            String placementGuidelines = """
                MIT-ADT University Training & Placement (T&P) Cell — Student Recruitment Guidelines
                
                Section: Placement Eligibility Criteria
                Students seeking registration for on-campus recruitment drives must fulfill the following mandatory criteria:
                1. Minimum Cumulative GPA: 6.00 CGPA across all completed semesters.
                2. Active Backlogs: 0 active arrears/backlogs at the time of drive registration.
                3. Minimum Attendance: 75.0% institutional attendance.
                4. Document Verification: All mandatory academic transcripts, identity proofs, and resumes verified on CampusOS.
                
                Section: Placement Drive Tiers & Compensation Categories
                - Super Dream Category: Offers with Cost to Company (CTC) exceeding 12.0 LPA.
                - Dream Category: Offers with CTC between 7.0 LPA and 12.0 LPA.
                - Core / Regular Category: Offers with CTC between 4.0 LPA and 7.0 LPA.
                Students securing an offer in the regular category remain eligible to participate in Dream and Super Dream recruitment drives.
                """;
            seedDocument("Training & Placement Cell Recruitment Guidelines", DocumentType.SCHOLARSHIP_POLICY, "placement_recruitment_policy.txt", placementGuidelines);

            log.info("KnowledgeSeeder: Successfully seeded 5 comprehensive institutional documents.");
        } catch (Exception e) {
            log.error("KnowledgeSeeder failed to seed documents: {}", e.getMessage(), e);
        }
    }

    private void seedDocument(String title, DocumentType type, String filename, String content) {
        try {
            String normalized = extractor.normalize(content);
            var chunks = chunker.chunk(normalized, 1);
            if (chunks.isEmpty()) return;

            KnowledgeDocument doc = new KnowledgeDocument();
            doc.setTitle(title);
            doc.setDocumentType(type);
            doc.setSource("SYSTEM_SEEDED");
            doc.setVersion("1.0");
            doc.setFileName(filename);
            doc.setMimeType("text/plain");
            doc.setFileSize((long) content.getBytes(StandardCharsets.UTF_8).length);
            doc.setChecksum(KnowledgeDocumentService.sha256(content.getBytes(StandardCharsets.UTF_8)));
            doc.setStoragePath("SYSTEM_SEEDED");
            doc.setStatus(DocumentStatus.READY);
            doc.setUploadedBy(null);
            doc = documentRepository.save(doc);

            int idx = 0;
            for (var ch : chunks) {
                KnowledgeChunk kc = new KnowledgeChunk(doc, idx++, ch.getContent(), ch.getPageNumber(), ch.getSection(), ch.getTokenCount());
                
                // Attempt to embed if service is available
                if (embeddingService.isAvailable()) {
                    try {
                        var res = embeddingService.embedDocument(ch.getContent());
                        if (res.success() && res.vector() != null) {
                            kc.setEmbedding(objectMapper.writeValueAsString(res.vector()));
                            kc.setEmbeddingProvider(embeddingService.getName());
                            kc.setEmbeddingModel(embeddingProperties.getModel());
                            kc.setEmbeddingDimension(embeddingProperties.getDimension());
                        }
                    } catch (Exception ignored) {}
                }
                chunkRepository.save(kc);
            }
        } catch (Exception e) {
            log.warn("Failed to seed document '{}': {}", title, e.getMessage());
        }
    }
}
