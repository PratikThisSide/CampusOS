package com.campus.erp.document;

import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "campus.demo-seed-enabled", havingValue = "true")
public class DemoDocumentSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDocumentSeeder.class);

    private final StudentRepository studentRepository;
    private final StudentDocumentRepository documentRepository;
    private final StudentDocumentStorageService storageService;

    public DemoDocumentSeeder(StudentRepository studentRepository,
                              StudentDocumentRepository documentRepository,
                              StudentDocumentStorageService storageService) {
        this.studentRepository = studentRepository;
        this.documentRepository = documentRepository;
        this.storageService = storageService;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(100)
    @Transactional
    public void seedDemoDocuments() {
        long existingCount = documentRepository.count();
        if (existingCount > 50) {
            log.info("Demo documents already present (count={}). Skipping seeder.", existingCount);
            return;
        }

        List<Student> students = studentRepository.findAll();
        if (students.isEmpty()) {
            log.info("No students found to seed documents for.");
            return;
        }

        log.info("Seeding realistic synthetic documents for {} students...", students.size());
        int createdCount = 0;

        for (Student student : students) {
            String enroll = student.getEnrollmentNo();
            int currentSem = (student.getSemester() != null && student.getSemester() >= 1)
                    ? Math.min(8, student.getSemester())
                    : 1;

            // Deterministic Distribution Profile:
            // STU-0001: 100% Complete
            // STU-0002: Missing Class 12
            // STU-0003: Missing Current Semester
            // STU-0004: Missing Class 10 & 12
            // Others: Hash-based deterministic pattern

            boolean include10th = true;
            boolean include12th = true;
            int maxSemUploaded = currentSem;

            if ("STU-0001".equalsIgnoreCase(enroll)) {
                include10th = true;
                include12th = true;
                maxSemUploaded = currentSem;
            } else if ("STU-0002".equalsIgnoreCase(enroll)) {
                include10th = true;
                include12th = false; // Missing 12th
                maxSemUploaded = currentSem;
            } else if ("STU-0003".equalsIgnoreCase(enroll)) {
                include10th = true;
                include12th = true;
                maxSemUploaded = Math.max(1, currentSem - 1); // Missing latest sem
            } else if ("STU-0004".equalsIgnoreCase(enroll)) {
                include10th = false; // Missing 10th
                include12th = false; // Missing 12th
                maxSemUploaded = currentSem;
            } else {
                int hash = Math.abs(enroll.hashCode());
                int variant = hash % 5;
                if (variant == 1) {
                    include12th = false;
                } else if (variant == 2) {
                    maxSemUploaded = Math.max(1, currentSem - 2);
                } else if (variant == 3) {
                    include10th = false;
                }
            }

            // 1. Class 10
            if (include10th) {
                createdCount += createDocIfAbsent(student, DocumentType.CLASS_10_MARKSHEET,
                        "Class 10 Secondary School Certificate & Marksheet", 0, "2019-2020", LocalDate.of(2020, 6, 15));
            }

            // 2. Class 12
            if (include12th) {
                createdCount += createDocIfAbsent(student, DocumentType.CLASS_12_MARKSHEET,
                        "Class 12 Higher Secondary Certificate & Marksheet", 0, "2021-2022", LocalDate.of(2022, 6, 20));
            }

            // 3. Semester Marksheets 1..N
            for (int s = 1; s <= maxSemUploaded; s++) {
                DocumentType semType = DocumentType.forSemester(s);
                int yearOffset = (s - 1) / 2;
                int startYear = 2022 + yearOffset;
                String acadYear = startYear + "-" + (startYear + 1);
                LocalDate issueDate = LocalDate.of(startYear + ((s % 2 == 0) ? 1 : 0), (s % 2 == 0) ? 6 : 12, 10);

                createdCount += createDocIfAbsent(student, semType,
                        "Official Grade Sheet — Semester " + s, s, acadYear, issueDate);
            }

            // 4. Institutional Bonafide / ID Card for selected students
            if ("STU-0001".equalsIgnoreCase(enroll) || enroll.endsWith("5") || enroll.endsWith("0")) {
                createdCount += createDocIfAbsent(student, DocumentType.BONAFIDE,
                        "Official Institutional Bonafide Certificate", currentSem, "2025-2026", LocalDate.now().minusMonths(2));
                createdCount += createDocIfAbsent(student, DocumentType.ID_CARD,
                        "Digital Student Identity Card (Validated)", currentSem, "2025-2026", LocalDate.now().minusMonths(6));
            }
        }

        log.info("DemoDocumentSeeder completed successfully. Created {} synthetic documents.", createdCount);
    }

    private int createDocIfAbsent(Student student, DocumentType type, String title, int semester, String acadYear, LocalDate issueDate) {
        if (documentRepository.findByStudentIdAndDocumentType(student.getId(), type).isPresent()) {
            return 0;
        }

        String docNumber = "DOC-" + type.name().replace("_MARKSHEET", "").replace("_", "-") + "-" + student.getEnrollmentNo().replace("-", "") + "-" + (1000 + (Math.abs(type.hashCode()) % 9000));
        String verCode = "VER-" + Long.toHexString(Double.doubleToLongBits(Math.random())).toUpperCase().substring(0, 12);

        StudentDocumentStorageService.StoredFile stored = storageService.storeSyntheticPdf(
                student, type, docNumber, verCode
        );

        StudentDocument doc = new StudentDocument(
                student,
                type,
                docNumber,
                title,
                "Official university record issued by Registrar desk.",
                stored.fileName(),
                stored.filePath(),
                stored.mimeType(),
                stored.fileSize(),
                acadYear,
                semester,
                issueDate,
                DocumentStatus.ISSUED,
                verCode,
                "Registrar Office"
        );
        doc.setApprovedBy("Registrar Desk");
        doc.setApprovedAt(Instant.now().minusSeconds(86400L * 30));
        doc.setVerifiedAt(Instant.now());

        documentRepository.save(doc);
        return 1;
    }
}
