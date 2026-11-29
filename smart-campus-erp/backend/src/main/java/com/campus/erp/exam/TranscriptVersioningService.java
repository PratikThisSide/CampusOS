package com.campus.erp.exam;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

@Service
@Transactional
public class TranscriptVersioningService {

    private static final Logger log = LoggerFactory.getLogger(TranscriptVersioningService.class);
    private static final String HEX_CHARS = "0123456789ABCDEF";
    private final SecureRandom secureRandom = new SecureRandom();

    private final TranscriptVersionRepository transcriptVersionRepo;
    private final StudentRepository studentRepo;
    private final ExamResultRepository examResultRepo;
    private final AcademicResultCalculationService resultCalculationService;

    public TranscriptVersioningService(
            TranscriptVersionRepository transcriptVersionRepo,
            StudentRepository studentRepo,
            ExamResultRepository examResultRepo,
            AcademicResultCalculationService resultCalculationService
    ) {
        this.transcriptVersionRepo = transcriptVersionRepo;
        this.studentRepo = studentRepo;
        this.examResultRepo = examResultRepo;
        this.resultCalculationService = resultCalculationService;
    }

    @Transactional(readOnly = true)
    public List<TranscriptVersionDTO> getStudentTranscriptVersions(UUID studentId) {
        return transcriptVersionRepo.findByStudentIdOrderByVersionNumberDesc(studentId).stream()
                .map(TranscriptVersionDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TranscriptVersionDTO> getCurrentOfficialTranscript(UUID studentId) {
        List<TranscriptVersion> list = transcriptVersionRepo.findCurrentOfficialByStudentId(studentId);
        return list.isEmpty() ? Optional.empty() : Optional.of(TranscriptVersionDTO.fromEntity(list.get(0)));
    }

    /**
     * Issues an official transcript version from approved and published results.
     */
    public TranscriptVersionDTO generateOfficialTranscript(UUID studentId, User actor, String reason) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        // Fetch published results only
        List<ExamResult> publishedResults = examResultRepo.findPublishedResultsByStudentId(studentId);
        if (publishedResults.isEmpty()) {
            throw new IllegalStateException("Cannot generate transcript: student has no published examination results.");
        }

        int totalAttempted = 0;
        int totalEarned = 0;

        for (ExamResult r : publishedResults) {
            int cr = (r.getExam().getCourse() != null && r.getExam().getCourse().getCredits() != null)
                    ? r.getExam().getCourse().getCredits() : 3;
            totalAttempted += cr;
            if (r.getResultStatus() == ResultStatus.PASS) {
                totalEarned += cr;
            }
        }

        double cgpa = resultCalculationService.calculateCgpa(studentId);
        String standing = cgpa >= 8.5 ? "DISTINCTION" : (cgpa >= 6.5 ? "FIRST_CLASS" : (cgpa >= 5.0 ? "SECOND_CLASS" : "PASS"));

        // If an official transcript already exists, invalidate previous versions and flush
        List<TranscriptVersion> existingOfficials = transcriptVersionRepo.findCurrentOfficialByStudentId(studentId);
        for (TranscriptVersion oldVersion : existingOfficials) {
            oldVersion.setIsOfficial(false);
            oldVersion.setIsInvalidated(true);
            oldVersion.setInvalidationReason(reason != null ? reason : "Superseded by newly generated official transcript version");
            transcriptVersionRepo.save(oldVersion);
        }
        transcriptVersionRepo.flush();

        int nextVersionNumber = transcriptVersionRepo.findMaxVersionNumberByStudentId(studentId) + 1;
        String verificationCode = generateSecureVerificationCode();
        String sha256Hash = calculateTranscriptSha256(student, nextVersionNumber, verificationCode, totalAttempted, totalEarned, cgpa, publishedResults);

        TranscriptVersion newVersion = new TranscriptVersion(
                student,
                nextVersionNumber,
                verificationCode,
                sha256Hash,
                totalAttempted,
                totalEarned,
                cgpa,
                standing,
                actor
        );

        TranscriptVersion saved = transcriptVersionRepo.save(newVersion);
        log.info("Generated official transcript version v{}; verification code and content hash are excluded from logs", nextVersionNumber);
        return TranscriptVersionDTO.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public boolean verifyTranscriptIntegrity(UUID transcriptVersionId) {
        TranscriptVersion tv = transcriptVersionRepo.findById(transcriptVersionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transcript version not found: " + transcriptVersionId));
        List<ExamResult> published = examResultRepo.findPublishedResultsByStudentId(tv.getStudent().getId());
        String recomputed = calculateTranscriptSha256(
                tv.getStudent(),
                tv.getVersionNumber(),
                tv.getVerificationCode(),
                tv.getTotalCreditsAttempted(),
                tv.getTotalCreditsEarned(),
                tv.getCgpa(),
                published
        );
        return recomputed.equalsIgnoreCase(tv.getSha256Hash());
    }

    public String calculateTranscriptSha256(Student student, int version, String verificationCode, int totalAttempted, int totalEarned, double cgpa, List<ExamResult> publishedResults) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            sb.append(student.getId()).append("|")
              .append(student.getEnrollmentNo()).append("|")
              .append(version).append("|")
              .append(verificationCode).append("|")
              .append(totalAttempted).append("|")
              .append(totalEarned).append("|")
              .append(String.format(java.util.Locale.US, "%.2f", cgpa)).append("|");
            for (ExamResult r : publishedResults) {
                sb.append(r.getExam().getId()).append(":")
                  .append(r.getGrade()).append(":")
                  .append(r.getGradePoint()).append(":")
                  .append(r.getMarksObtained()).append(";");
            }
            byte[] hash = md.digest(sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to calculate SHA-256 transcript hash", ex);
        }
    }

    @Transactional(readOnly = true)
    public PublicTranscriptVerificationDTO verifyTranscriptPublic(String verificationCode) {
        if (verificationCode == null || verificationCode.isBlank() || !verificationCode.trim().matches("^[A-Za-z0-9\\-_]{5,64}$")) {
            return new PublicTranscriptVerificationDTO(
                    verificationCode, null, null, null, null, null, null, null, null, null, null, false, false, null, null, "NOT_FOUND"
            );
        }

        Optional<TranscriptVersion> tvOpt = transcriptVersionRepo.findByVerificationCode(verificationCode.trim());
        if (tvOpt.isEmpty()) {
            return new PublicTranscriptVerificationDTO(
                    verificationCode, null, null, null, null, null, null, null, null, null, null, false, false, null, null, "NOT_FOUND"
            );
        }

        TranscriptVersion tv = tvOpt.get();
        Student student = tv.getStudent();

        String status = tv.getIsInvalidated() ? "REVOKED_INVALIDATED" : "VERIFIED_VALID";
        String programName = student.getDepartment() != null ? student.getDepartment().getName() : "Standard Academic Program";
        String deptName = student.getDepartment() != null ? student.getDepartment().getName() : "University Academic Division";

        return new PublicTranscriptVerificationDTO(
                tv.getVerificationCode(),
                tv.getSha256Hash(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEnrollmentNo(),
                programName,
                deptName,
                student.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(student.getCreatedAt(), java.time.ZoneId.systemDefault()).getYear() : 2024,
                tv.getTotalCreditsEarned(),
                tv.getCgpa(),
                tv.getOverallStanding(),
                tv.getVersionNumber(),
                tv.getIsOfficial(),
                tv.getIsInvalidated(),
                tv.getInvalidationReason(),
                tv.getGeneratedAt(),
                status
        );
    }

    private String generateSecureVerificationCode() {
        byte[] bytes = new byte[16];
        secureRandom.nextBytes(bytes);
        StringBuilder sb = new StringBuilder("TR-");
        for (byte b : bytes) {
            sb.append(HEX_CHARS.charAt((b >> 4) & 0x0F));
            sb.append(HEX_CHARS.charAt(b & 0x0F));
        }
        return sb.toString();
    }
}
