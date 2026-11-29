package com.campus.erp.document;

import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service("studentDocumentStorageService")
public class StudentDocumentStorageService {

    private static final Logger log = LoggerFactory.getLogger(StudentDocumentStorageService.class);
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private final Path rootLocation = Paths.get("data/documents");

    public StudentDocumentStorageService() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            log.warn("Could not create root upload directory: {}", e.getMessage());
        }
    }

    public StoredFile storeUploadedFile(MultipartFile file, UUID studentId) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Uploaded file cannot be empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ValidationException("File size exceeds 10MB limit.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new ValidationException("Only PDF documents (.pdf) are accepted.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf") && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new ValidationException("Invalid MIME type. Must be application/pdf.");
        }

        byte[] pdfBytes;
        try {
            pdfBytes = file.getBytes();
        } catch (IOException e) {
            throw new ValidationException("Uploaded PDF could not be read.");
        }
        if (!hasPdfSignatureAndEof(pdfBytes)) {
            throw new ValidationException("Uploaded file content is not a valid PDF.");
        }

        // Sanitize file name and create storage path
        String safeBaseName = originalFilename.replaceAll("[^a-zA-Z0-9.-]", "_");
        String storageFileName = UUID.randomUUID() + "_" + safeBaseName;
        Path studentDir = rootLocation.resolve(studentId.toString());

        try {
            Files.createDirectories(studentDir);
            Path destinationFile = studentDir.resolve(storageFileName).normalize().toAbsolutePath();

            if (!destinationFile.startsWith(rootLocation.toAbsolutePath())) {
                throw new ValidationException("Cannot store file outside current directory (path traversal detected).");
            }

            Files.write(destinationFile, pdfBytes);
            return new StoredFile(safeBaseName, destinationFile.toString(), "application/pdf", file.getSize());
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
        }
    }

    static boolean hasPdfSignatureAndEof(byte[] bytes) {
        if (bytes == null || bytes.length < 10) return false;
        byte[] signature = "%PDF-".getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i < signature.length; i++) {
            if (bytes[i] != signature[i]) return false;
        }
        int tailStart = Math.max(0, bytes.length - 1024);
        String tail = new String(bytes, tailStart, bytes.length - tailStart, StandardCharsets.ISO_8859_1);
        return tail.contains("%%EOF");
    }

    public StoredFile storeSyntheticPdf(Student student, DocumentType type, String docNumber, String verificationCode) {
        byte[] pdfBytes = generateSyntheticPdfBytes(student, type, docNumber, verificationCode);
        String fileName = type.name().toLowerCase() + "_" + docNumber + ".pdf";
        String storageFileName = UUID.randomUUID() + "_" + fileName;
        Path studentDir = rootLocation.resolve(student.getId().toString());

        try {
            Files.createDirectories(studentDir);
            Path destinationFile = studentDir.resolve(storageFileName).normalize().toAbsolutePath();
            Files.write(destinationFile, pdfBytes);
            return new StoredFile(fileName, destinationFile.toString(), "application/pdf", (long) pdfBytes.length);
        } catch (IOException e) {
            log.warn("Falling back to in-memory PDF for {}: {}", docNumber, e.getMessage());
            return new StoredFile(fileName, "virtual://" + storageFileName, "application/pdf", (long) pdfBytes.length);
        }
    }

    public Resource loadAsResource(String filePath, Student student, DocumentType type, String docNumber, String verificationCode) {
        if (filePath != null && !filePath.startsWith("virtual://")) {
            Path file = Paths.get(filePath);
            if (Files.exists(file) && Files.isReadable(file)) {
                return new FileSystemResource(file);
            }
        }
        // Fallback: generate live synthetic PDF
        byte[] bytes = generateSyntheticPdfBytes(student, type, docNumber, verificationCode);
        return new ByteArrayResource(bytes);
    }

    public byte[] generateSyntheticPdfBytes(Student student, DocumentType type, String docNumber, String verificationCode) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            String studentName = student != null ? student.getFullName() : "Demo Student";
            String enrollmentNo = student != null ? student.getEnrollmentNo() : "STU-DEMO";
            String deptName = (student != null && student.getDepartment() != null) ? student.getDepartment().getName() : "Computer Science & Engineering";
            String semStr = (student != null && student.getSemester() != null) ? "Semester " + student.getSemester() : "Semester 1";
            String issueDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));

            // Valid PDF-1.4 generation
            StringBuilder stream = new StringBuilder();
            stream.append("BT\n");
            // Watermark
            stream.append("/F1 10 Tf\n");
            stream.append("0.7 0.2 0.2 rg\n");
            stream.append("100 780 Td\n");
            stream.append("(*** DEMO / SYNTHETIC DATA -- NOT AN OFFICIAL DOCUMENT ***) Tj\n");
            stream.append("ET\n");

            // Header Banner
            stream.append("BT\n");
            stream.append("/F1 18 Tf\n");
            stream.append("0.1 0.2 0.5 rg\n");
            stream.append("100 740 Td\n");
            stream.append("(CAMPUSOS UNIVERSITY OF TECHNOLOGY) Tj\n");
            stream.append("ET\n");

            stream.append("BT\n");
            stream.append("/F1 11 Tf\n");
            stream.append("0.3 0.3 0.3 rg\n");
            stream.append("100 720 Td\n");
            stream.append("(Office of Academic Affairs & Registrar -- Official Institutional Document) Tj\n");
            stream.append("ET\n");

            // Document Title
            stream.append("BT\n");
            stream.append("/F1 15 Tf\n");
            stream.append("0.0 0.0 0.0 rg\n");
            stream.append("100 680 Td\n");
            stream.append("(").append(escapePdf(type.getDisplayName().toUpperCase())).append(") Tj\n");
            stream.append("ET\n");

            // Key Info Rows
            int y = 640;
            String[][] fields = {
                    {"Document Number:", docNumber},
                    {"Student Name:", studentName},
                    {"Enrollment Number:", enrollmentNo},
                    {"Department:", deptName},
                    {"Academic Standing:", semStr},
                    {"Issue Date:", issueDate},
                    {"Verification Token:", verificationCode},
                    {"Digital Status:", "VERIFIED & REGISTERED ON CAMPUSOS LEDGER"}
            };

            for (String[] row : fields) {
                stream.append("BT\n/F1 11 Tf\n0.2 0.2 0.2 rg\n100 ").append(y).append(" Td\n(")
                        .append(escapePdf(row[0])).append(") Tj\nET\n");
                stream.append("BT\n/F1 11 Tf\n0.0 0.0 0.0 rg\n260 ").append(y).append(" Td\n(")
                        .append(escapePdf(row[1])).append(") Tj\nET\n");
                y -= 25;
            }

            // Verification Box Instructions
            stream.append("BT\n/F1 9 Tf\n0.4 0.4 0.4 rg\n100 380 Td\n");
            stream.append("(Verify authenticity online at: http://localhost:8088/api/v1/documents/verify/").append(verificationCode).append(") Tj\nET\n");

            stream.append("BT\n/F1 9 Tf\n0.5 0.5 0.5 rg\n100 360 Td\n");
            stream.append("(Digitally sealed by CampusOS Registrar. Tampering renders this certificate void.) Tj\nET\n");

            byte[] streamBytes = stream.toString().getBytes(StandardCharsets.US_ASCII);

            // Construct PDF Objects
            StringBuilder pdf = new StringBuilder();
            pdf.append("%PDF-1.4\n");
            pdf.append("%\u00e2\u00e3\u00cf\u00d3\n");

            int offset1 = pdf.length();
            pdf.append("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            int offset2 = pdf.length();
            pdf.append("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

            int offset3 = pdf.length();
            pdf.append("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

            int offset4 = pdf.length();
            pdf.append("4 0 obj\n<< /Length ").append(streamBytes.length).append(" >>\nstream\n");
            pdf.append(stream.toString());
            pdf.append("endstream\nendobj\n");

            int offset5 = pdf.length();
            pdf.append("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

            int xrefOffset = pdf.length();
            pdf.append("xref\n0 6\n");
            pdf.append("0000000000 65535 f \n");
            pdf.append(String.format("%010d 00000 n \n", offset1));
            pdf.append(String.format("%010d 00000 n \n", offset2));
            pdf.append(String.format("%010d 00000 n \n", offset3));
            pdf.append(String.format("%010d 00000 n \n", offset4));
            pdf.append(String.format("%010d 00000 n \n", offset5));
            pdf.append("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n");
            pdf.append(xrefOffset).append("\n%%EOF\n");

            out.write(pdf.toString().getBytes(StandardCharsets.US_ASCII));
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate PDF: {}", e.getMessage());
            return "%PDF-1.4\n1 0 obj<<>>endobj\nxref\n0 1\n0000000000 65535 f \ntrailer<<>>startxref\n9\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        }
    }

    private String escapePdf(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    public record StoredFile(String fileName, String filePath, String mimeType, Long fileSize) {}
}
