package com.campus.erp;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.exam.*;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN", "HOD"})
public class ExamImportTests {

    @Autowired private ExamImportService importService;
    @Autowired private ExamService examService;
    @Autowired private ExamResultRepository resultRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private AcademicTermRepository termRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private UserRepository userRepo;

    private ExamDTO exam;
    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        userRepo.findByUsername("admin").orElseGet(() -> userRepo.save(
                new User("admin", "admin@test.local", "test-only-hash", UserRole.ADMIN)));
        Department dept = deptRepo.findByCode("CSE").orElseGet(() -> {
            Department d = new Department("CSE", "Computer Science", "CSE Dept");
            return deptRepo.save(d);
        });

        AcademicTerm term = new AcademicTerm();
        term.setTermName("Term 1");
        term.setAcademicYear("2025-2026");
        term.setSemesterNumber(1);
        term.setStartDate(LocalDate.of(2026, 1, 1));
        term.setEndDate(LocalDate.of(2026, 6, 1));
        term.setActive(true);
        term = termRepo.save(term);

        Course course = new Course();
        course.setCode("CS601-IMP");
        course.setName("Cybersecurity");
        course.setDepartment(dept);
        course.setCredits(4);
        course = courseRepo.save(course);

        student1 = new Student();
        student1.setEnrollmentNo("STU-IMP-001");
        student1.setFirstName("Kavita");
        student1.setLastName("Rao");
        student1.setEmail("kavita.imp@campus.edu");
        student1.setDepartment(dept);
        student1.setSemester(6);
        student1.setSection("A");
        student1 = studentRepo.save(student1);

        student2 = new Student();
        student2.setEnrollmentNo("STU-IMP-002");
        student2.setFirstName("Manish");
        student2.setLastName("Gupta");
        student2.setEmail("manish.imp@campus.edu");
        student2.setDepartment(dept);
        student2.setSemester(6);
        student2.setSection("A");
        student2 = studentRepo.save(student2);

        CreateExamRequest req = new CreateExamRequest();
        req.setAcademicTermId(term.getId());
        req.setCourseId(course.getId());
        req.setExamType(ExamType.MIDTERM);
        req.setTitle("Cybersecurity Midterm");
        req.setExamDate(LocalDate.of(2026, 3, 20));
        req.setStartTime(LocalTime.of(10, 0));
        req.setEndTime(LocalTime.of(12, 0));
        req.setMaxMarks(100.0);
        req.setPassingMarks(40.0);
        exam = examService.createExam(req);
    }

    @Test
    @DisplayName("ExamImportService: Binary XLSX Excel parsing and validation with Apache POI")
    void testExcelImportWorkflow() throws Exception {
        // Create binary Excel workbook in memory
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Marks");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Enrollment No");
        header.createCell(1).setCellValue("Student Name");
        header.createCell(2).setCellValue("Marks");
        header.createCell(3).setCellValue("Max Marks");

        Row r1 = sheet.createRow(1);
        r1.createCell(0).setCellValue("STU-IMP-001");
        r1.createCell(1).setCellValue("Kavita Rao");
        r1.createCell(2).setCellValue(88.0);
        r1.createCell(3).setCellValue(100.0);

        Row r2 = sheet.createRow(2);
        r2.createCell(0).setCellValue("UNKNOWN-STU-999");
        r2.createCell(1).setCellValue("Ghost Student");
        r2.createCell(2).setCellValue(75.0);
        r2.createCell(3).setCellValue(100.0);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "exam_marks.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                bos.toByteArray()
        );

        ExamColumnDetectionDTO detection = importService.detectColumns(file);
        assertEquals("EXCEL", detection.getSource());
        assertTrue(detection.getColumns().contains("Enrollment No"));
        assertTrue(detection.getColumns().contains("Marks"));

        ExamColumnMappingDTO mapping = new ExamColumnMappingDTO();
        mapping.setExamId(exam.getId());
        mapping.setEnrollmentNoColumn("Enrollment No");
        mapping.setStudentNameColumn("Student Name");
        mapping.setMarksColumn("Marks");
        mapping.setMaxMarksColumn("Max Marks");

        ExamImportDTO imported = importService.uploadAndValidate(file, mapping);
        assertEquals(2, imported.getTotalRows());
        assertEquals(1, imported.getValidRows());
        assertEquals(1, imported.getUnknownStudents());

        // Confirm import
        ExamImportDTO confirmed = importService.confirmImport(imported.getId());
        assertEquals(com.campus.erp.attendance.ImportStatus.COMPLETED, confirmed.getStatus());

        // Verify result persisted in DB
        var resultOpt = resultRepo.findByExamIdAndStudentId(exam.getId(), student1.getId());
        assertTrue(resultOpt.isPresent());
        ExamResult res = resultOpt.get();
        assertEquals(88.0, res.getMarksObtained());
        assertEquals("A+", res.getGrade());
        assertEquals(9.0, res.getGradePoint());
        assertEquals(ResultStatus.PASS, res.getResultStatus());
    }

    @Test
    @DisplayName("ExamImportService: CSV file upload, dry-run validation, and persistence")
    void testCsvImportWorkflow() {
        String csvData = "Enrollment No,Student Name,Marks,Max Marks\n" +
                "STU-IMP-001,Kavita Rao,92.5,100\n" +
                "STU-IMP-002,Manish Gupta,32.0,100\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "marks.csv",
                "text/csv",
                csvData.getBytes(StandardCharsets.UTF_8)
        );

        ExamColumnDetectionDTO detection = importService.detectColumns(file);
        assertEquals("CSV", detection.getSource());
        assertEquals(4, detection.getColumns().size());

        ExamColumnMappingDTO mapping = new ExamColumnMappingDTO();
        mapping.setExamId(exam.getId());
        mapping.setEnrollmentNoColumn("Enrollment No");
        mapping.setMarksColumn("Marks");

        ExamImportDTO imp = importService.uploadAndValidate(file, mapping);
        assertEquals(2, imp.getTotalRows());
        assertEquals(2, imp.getValidRows());

        importService.confirmImport(imp.getId());

        List<ExamResult> results = resultRepo.findByExamIdWithStudent(exam.getId());
        assertEquals(2, results.size());
    }
}

