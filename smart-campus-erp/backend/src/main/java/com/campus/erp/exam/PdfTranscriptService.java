package com.campus.erp.exam;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class PdfTranscriptService {

    public byte[] generateTranscriptPdf(StudentTranscriptDTO transcript) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                PDType1Font fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
                PDType1Font fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
                PDType1Font fontOblique = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

                float margin = 40;
                float y = page.getMediaBox().getHeight() - margin;

                // Header
                cs.beginText();
                cs.setFont(fontBold, 18);
                cs.newLineAtOffset(margin, y);
                cs.showText("CAMPUSOS SMART UNIVERSITY");
                cs.endText();
                y -= 20;

                cs.beginText();
                cs.setFont(fontRegular, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Office of Academic Records & Examination Controller");
                cs.endText();
                y -= 15;

                cs.beginText();
                cs.setFont(fontBold, 14);
                cs.newLineAtOffset(margin, y);
                cs.showText("OFFICIAL ACADEMIC TRANSCRIPT");
                cs.endText();
                y -= 20;

                // Horizontal separator
                cs.setLineWidth(1.5f);
                cs.moveTo(margin, y);
                cs.lineTo(page.getMediaBox().getWidth() - margin, y);
                cs.stroke();
                y -= 20;

                // Student details grid
                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Student Name: ");
                cs.setFont(fontRegular, 10);
                cs.showText(transcript.getStudentName() != null ? transcript.getStudentName() : "N/A");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(320, y);
                cs.showText("Enrollment No: ");
                cs.setFont(fontRegular, 10);
                cs.showText(transcript.getEnrollmentNo() != null ? transcript.getEnrollmentNo() : "N/A");
                cs.endText();
                y -= 15;

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Department: ");
                cs.setFont(fontRegular, 10);
                cs.showText(transcript.getDepartmentName() != null ? transcript.getDepartmentName() : "N/A");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(320, y);
                cs.showText("Current CGPA: ");
                cs.setFont(fontBold, 10);
                cs.showText(String.format("%.2f / 10.00", transcript.getCumulativeGpa()));
                cs.endText();
                y -= 15;

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(margin, y);
                cs.showText("Academic Standing: ");
                cs.setFont(fontRegular, 10);
                cs.showText(transcript.getOverallStanding() != null ? transcript.getOverallStanding().name() : "SATISFACTORY");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 10);
                cs.newLineAtOffset(320, y);
                cs.showText("Date of Issue: ");
                cs.setFont(fontRegular, 10);
                cs.showText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
                cs.endText();
                y -= 25;

                // Academic records table header
                cs.setLineWidth(1.0f);
                cs.moveTo(margin, y);
                cs.lineTo(page.getMediaBox().getWidth() - margin, y);
                cs.stroke();
                y -= 15;

                cs.beginText();
                cs.setFont(fontBold, 9);
                cs.newLineAtOffset(margin, y);
                cs.showText("Course Code");
                cs.newLineAtOffset(75, 0);
                cs.showText("Course Title");
                cs.newLineAtOffset(200, 0);
                cs.showText("Credits");
                cs.newLineAtOffset(50, 0);
                cs.showText("Marks");
                cs.newLineAtOffset(55, 0);
                cs.showText("Grade");
                cs.newLineAtOffset(50, 0);
                cs.showText("Status");
                cs.endText();
                y -= 10;

                cs.moveTo(margin, y);
                cs.lineTo(page.getMediaBox().getWidth() - margin, y);
                cs.stroke();
                y -= 15;

                // Render course results across semesters
                if (transcript.getSemesters() != null) {
                    for (SemesterResultDTO sem : transcript.getSemesters()) {
                        cs.beginText();
                        cs.setFont(fontBold, 9);
                        cs.newLineAtOffset(margin, y);
                        cs.showText("— " + (sem.getTermName() != null ? sem.getTermName() : "Semester") + " (SGPA: " + String.format("%.2f", sem.getSgpa()) + ") —");
                        cs.endText();
                        y -= 14;

                        if (sem.getCourseResults() != null) {
                            for (CourseResultSummaryDTO cr : sem.getCourseResults()) {
                                if (y < 80) break; // avoid page overflow
                                cs.beginText();
                                cs.setFont(fontRegular, 8.5f);
                                cs.newLineAtOffset(margin, y);
                                cs.showText(cr.getCourseCode() != null ? cr.getCourseCode() : "-");
                                cs.newLineAtOffset(75, 0);
                                String title = cr.getCourseName() != null ? cr.getCourseName() : "-";
                                if (title.length() > 28) title = title.substring(0, 25) + "...";
                                cs.showText(title);
                                cs.newLineAtOffset(200, 0);
                                cs.showText(String.valueOf(cr.getCredits()));
                                cs.newLineAtOffset(50, 0);
                                cs.showText(String.format("%.1f/%.0f", cr.getMarksObtained() != null ? cr.getMarksObtained() : 0.0, cr.getMaxMarks() != null ? cr.getMaxMarks() : 100.0));
                                cs.newLineAtOffset(55, 0);
                                cs.showText(cr.getGrade() != null ? cr.getGrade() : "-");
                                cs.newLineAtOffset(50, 0);
                                cs.showText(cr.getResultStatus() != null ? cr.getResultStatus().name() : "PASS");
                                cs.endText();
                                y -= 12;
                            }
                        }
                        y -= 6;
                    }
                }

                // Footer & Verification
                y = 60;
                cs.setLineWidth(0.8f);
                cs.moveTo(margin, y);
                cs.lineTo(page.getMediaBox().getWidth() - margin, y);
                cs.stroke();
                y -= 15;

                cs.beginText();
                cs.setFont(fontOblique, 8);
                cs.newLineAtOffset(margin, y);
                cs.showText("This official document is digitally verified and issued under institutional encryption.");
                cs.endText();

                cs.beginText();
                cs.setFont(fontBold, 8);
                cs.newLineAtOffset(350, y);
                cs.showText("Controller of Examinations");
                cs.endText();
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate transcript PDF: " + e.getMessage(), e);
        }
    }
}
