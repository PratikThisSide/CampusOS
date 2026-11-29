package com.campus.erp.exam;

import com.campus.erp.attendance.ImportRecordStatus;
import com.campus.erp.attendance.ImportSource;
import com.campus.erp.attendance.ImportStatus;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ExamImportService {

    private static final Logger log = LoggerFactory.getLogger(ExamImportService.class);

    private final ExamImportRepository importRepo;
    private final ExamImportRecordRepository recordRepo;
    private final ExamRepository examRepo;
    private final ExamResultRepository resultRepo;
    private final StudentRepository studentRepo;
    private final GradingService gradingService;
    private final UserRepository userRepo;
    private final AuthorizationService authService;

    public ExamImportService(
            ExamImportRepository importRepo,
            ExamImportRecordRepository recordRepo,
            ExamRepository examRepo,
            ExamResultRepository resultRepo,
            StudentRepository studentRepo,
            GradingService gradingService,
            UserRepository userRepo,
            AuthorizationService authService
    ) {
        this.importRepo = importRepo;
        this.recordRepo = recordRepo;
        this.examRepo = examRepo;
        this.resultRepo = resultRepo;
        this.studentRepo = studentRepo;
        this.gradingService = gradingService;
        this.userRepo = userRepo;
        this.authService = authService;
    }

    public ExamColumnDetectionDTO detectColumns(MultipartFile file) {
        if (!authService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can import marks");
        }

        ImportSource source = detectSource(file);
        List<String> columns = new ArrayList<>();
        List<List<String>> sampleRows = new ArrayList<>();

        try {
            if (source == ImportSource.EXCEL) {
                try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
                    Sheet sheet = wb.getSheetAt(0);
                    Row header = sheet.getRow(0);
                    if (header != null) {
                        for (int i = 0; i < header.getLastCellNum(); i++) {
                            Cell c = header.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                            columns.add(c != null ? getCellValue(c) : "Column " + (i + 1));
                        }
                    }
                    int rowCount = Math.min(sheet.getLastRowNum(), 5);
                    for (int r = 1; r <= rowCount; r++) {
                        Row row = sheet.getRow(r);
                        if (row == null) continue;
                        List<String> rData = new ArrayList<>();
                        for (int c = 0; c < columns.size(); c++) {
                            Cell cell = row.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                            rData.add(cell != null ? getCellValue(cell) : "");
                        }
                        sampleRows.add(rData);
                    }
                }
            } else {
                try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)).build()) {
                    String[] header = reader.readNext();
                    if (header != null) {
                        for (String h : header) {
                            columns.add(h != null ? h.trim() : "");
                        }
                    }
                    String[] row;
                    int count = 0;
                    while ((row = reader.readNext()) != null && count < 5) {
                        sampleRows.add(Arrays.asList(row));
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse file: {}", e.getMessage());
            throw new IllegalArgumentException("Failed to read file: " + e.getMessage(), e);
        }

        return new ExamColumnDetectionDTO(source.name(), columns, sampleRows);
    }

    @Transactional
    public ExamImportDTO uploadAndValidate(MultipartFile file, ExamColumnMappingDTO mapping) {
        if (!authService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can import marks");
        }

        Exam exam = null;
        if (mapping.getExamId() != null) {
            exam = examRepo.findByIdWithDetails(mapping.getExamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + mapping.getExamId()));
        }

        User uploader = userRepo.findById(authService.getCurrentUserId()).orElse(null);

        ExamImport imp = new ExamImport();
        imp.setFilename(file.getOriginalFilename());
        imp.setSource(detectSource(file));
        imp.setUploadedBy(uploader);
        imp.setExam(exam);
        imp.setStatus(ImportStatus.PROCESSING);
        ExamImport savedImp = importRepo.save(imp);

        List<String[]> rawRows = parseFile(file, imp.getSource());
        if (rawRows.isEmpty()) {
            throw new IllegalArgumentException("File contains no records");
        }

        String[] header = rawRows.get(0);
        int enrollIdx = findColIdx(header, mapping.getEnrollmentNoColumn(), "enrollment");
        int nameIdx = findColIdx(header, mapping.getStudentNameColumn(), "name");
        int marksIdx = findColIdx(header, mapping.getMarksColumn(), "marks");
        int maxMarksIdx = findColIdx(header, mapping.getMaxMarksColumn(), "max");

        int valid = 0, invalid = 0, unknown = 0, dup = 0;
        Set<String> seenEnrollments = new HashSet<>();
        List<ExamImportRecord> recordEntities = new ArrayList<>();

        for (int r = 1; r < rawRows.size(); r++) {
            String[] row = rawRows.get(r);
            if (row.length == 0 || isBlankRow(row)) continue;

            String enroll = enrollIdx >= 0 && enrollIdx < row.length ? row[enrollIdx].trim() : "";
            String name = nameIdx >= 0 && nameIdx < row.length ? row[nameIdx].trim() : "";
            String marksStr = marksIdx >= 0 && marksIdx < row.length ? row[marksIdx].trim() : "";
            String maxMarksStr = maxMarksIdx >= 0 && maxMarksIdx < row.length ? row[maxMarksIdx].trim() : "";

            ExamImportRecord rec = new ExamImportRecord();
            rec.setExamImport(savedImp);
            rec.setRowNumber(r);
            rec.setEnrollmentNo(enroll);
            rec.setStudentName(name);
            rec.setMatchedExam(exam);

            Double marks = parseDouble(marksStr);
            Double maxMarks = parseDouble(maxMarksStr);
            if (maxMarks == null && exam != null) {
                maxMarks = exam.getMaxMarks();
            }
            rec.setMarksObtained(marks);
            rec.setMaxMarks(maxMarks);

            if (enroll.isEmpty()) {
                rec.setValidationStatus(ImportRecordStatus.INVALID);
                rec.setValidationError("Missing enrollment number");
                invalid++;
            } else if (seenEnrollments.contains(enroll)) {
                rec.setValidationStatus(ImportRecordStatus.DUPLICATE);
                rec.setValidationError("Duplicate enrollment number in file");
                dup++;
            } else {
                seenEnrollments.add(enroll);
                Optional<Student> studentOpt = studentRepo.findByEnrollmentNo(enroll);
                if (studentOpt.isEmpty()) {
                    rec.setValidationStatus(ImportRecordStatus.UNKNOWN_STUDENT);
                    rec.setValidationError("Student enrollment not found in system");
                    unknown++;
                } else {
                    Student student = studentOpt.get();
                    rec.setMatchedStudent(student);
                    if (marks == null) {
                        rec.setValidationStatus(ImportRecordStatus.INVALID);
                        rec.setValidationError("Invalid marks value");
                        invalid++;
                    } else if (marks < 0.0) {
                        rec.setValidationStatus(ImportRecordStatus.INVALID);
                        rec.setValidationError("Marks cannot be negative");
                        invalid++;
                    } else if (maxMarks != null && marks > maxMarks) {
                        rec.setValidationStatus(ImportRecordStatus.INVALID);
                        rec.setValidationError("Marks cannot exceed max marks (" + maxMarks + ")");
                        invalid++;
                    } else {
                        rec.setValidationStatus(ImportRecordStatus.VALID);
                        valid++;
                    }
                }
            }

            recordEntities.add(rec);
        }

        recordRepo.saveAll(recordEntities);

        savedImp.setTotalRows(recordEntities.size());
        savedImp.setValidRows(valid);
        savedImp.setInvalidRows(invalid);
        savedImp.setDuplicateRows(dup);
        savedImp.setUnknownStudents(unknown);
        savedImp.setStatus(ImportStatus.PREVIEW_READY);

        ExamImport updated = importRepo.save(savedImp);
        return ExamImportDTO.fromEntity(updated);
    }

    @Transactional
    public ExamImportDTO confirmImport(UUID importId) {
        ExamImport imp = importRepo.findById(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import not found: " + importId));

        if (imp.getStatus() != ImportStatus.PREVIEW_READY) {
            throw new IllegalStateException("Only PREVIEW_READY imports can be confirmed");
        }

        List<ExamImportRecord> records = recordRepo.findByImportIdOrderByRowNumberAsc(importId);
        Exam exam = imp.getExam();
        if (exam == null) {
            throw new IllegalStateException("No examination linked to this import session");
        }

        for (ExamImportRecord rec : records) {
            if (rec.getValidationStatus() == ImportRecordStatus.VALID && rec.getMatchedStudent() != null) {
                Student student = rec.getMatchedStudent();
                Double marks = rec.getMarksObtained();
                Double maxMarks = rec.getMaxMarks() != null ? rec.getMaxMarks() : exam.getMaxMarks();
                Double pct = gradingService.calculatePercentage(marks, maxMarks);
                ResultStatus status = (marks != null && marks >= exam.getPassingMarks()) ? ResultStatus.PASS : ResultStatus.FAIL;
                GradingPolicy policy = gradingService.resolveGradingPolicy(pct, status);

                ExamResult result = resultRepo.findByExamIdAndStudentId(exam.getId(), student.getId())
                        .orElse(new ExamResult());

                result.setExam(exam);
                result.setStudent(student);
                result.setMarksObtained(marks);
                result.setMaxMarks(maxMarks);
                result.setPercentage(pct);
                result.setGrade(policy.getGrade());
                result.setGradePoint(policy.getGradePoint());
                result.setResultStatus(status);
                result.setEnteredBy(imp.getUploadedBy());
                resultRepo.save(result);
            }
        }

        imp.setStatus(ImportStatus.COMPLETED);
        ExamImport saved = importRepo.save(imp);

        if (exam.getStatus() == ExamStatus.ONGOING || exam.getStatus() == ExamStatus.COMPLETED) {
            exam.setStatus(ExamStatus.RESULT_PROCESSING);
            examRepo.save(exam);
        }

        log.info("Exam import {} successfully completed with {} valid records persisted", importId, imp.getValidRows());
        return ExamImportDTO.fromEntity(saved);
    }

    public List<ExamImportRecordDTO> getImportRecords(UUID importId) {
        List<ExamImportRecord> list = recordRepo.findByImportIdOrderByRowNumberAsc(importId);
        List<ExamImportRecordDTO> dtos = new ArrayList<>();
        for (ExamImportRecord r : list) {
            dtos.add(ExamImportRecordDTO.fromEntity(r));
        }
        return dtos;
    }

    private ImportSource detectSource(MultipartFile file) {
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (name.endsWith(".xlsx") || name.endsWith(".xls")) return ImportSource.EXCEL;
        return ImportSource.CSV;
    }

    private List<String[]> parseFile(MultipartFile file, ImportSource source) {
        List<String[]> rows = new ArrayList<>();
        try {
            if (source == ImportSource.EXCEL) {
                try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
                    Sheet sheet = wb.getSheetAt(0);
                    for (Row row : sheet) {
                        List<String> r = new ArrayList<>();
                        for (int i = 0; i < row.getLastCellNum(); i++) {
                            Cell cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                            r.add(cell != null ? getCellValue(cell) : "");
                        }
                        rows.add(r.toArray(new String[0]));
                    }
                }
            } else {
                try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)).build()) {
                    String[] line;
                    while ((line = reader.readNext()) != null) {
                        rows.add(line);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error parsing file", e);
        }
        return rows;
    }

    private String getCellValue(Cell cell) {
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC:
                double d = cell.getNumericCellValue();
                if (d == (long) d) return String.format("%d", (long) d);
                return String.valueOf(d);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }

    private int findColIdx(String[] header, String specified, String fallbackKeyword) {
        if (specified != null && !specified.isBlank()) {
            for (int i = 0; i < header.length; i++) {
                if (header[i].trim().equalsIgnoreCase(specified.trim())) return i;
            }
        }
        for (int i = 0; i < header.length; i++) {
            if (header[i].toLowerCase().contains(fallbackKeyword.toLowerCase())) return i;
        }
        return -1;
    }

    private boolean isBlankRow(String[] row) {
        for (String s : row) {
            if (s != null && !s.trim().isEmpty()) return false;
        }
        return true;
    }

    private Double parseDouble(String str) {
        if (str == null || str.isBlank()) return null;
        try {
            return Double.parseDouble(str.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
