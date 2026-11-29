package com.campus.erp.attendance;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.StudentRepository;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import org.apache.poi.ss.usermodel.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttendanceImportServiceImpl implements AttendanceImportService {

    private final AttendanceImportRepository importRepo;
    private final AttendanceImportRecordRepository importRecordRepo;
    private final AttendanceConflictRepository conflictRepo;
    private final AttendanceRecordRepository recordRepo;
    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceAuditLogRepository auditRepo;
    private final StudentRepository studentRepo;
    private final CourseRepository courseRepo;
    private final SectionRepository sectionRepo;
    private final AuthorizationService authService;
    private final AcademicScopeService scopeService;

    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy")
    );
    public AttendanceImportServiceImpl(AttendanceImportRepository importRepo,
                                        AttendanceImportRecordRepository importRecordRepo,
                                        AttendanceConflictRepository conflictRepo,
                                        AttendanceRecordRepository recordRepo,
                                        AttendanceSessionRepository sessionRepo,
                                        AttendanceAuditLogRepository auditRepo,
                                        StudentRepository studentRepo,
                                        CourseRepository courseRepo,
                                        SectionRepository sectionRepo,
                                        AuthorizationService authService,
                                        AcademicScopeService scopeService) {
        this.importRepo = importRepo;
        this.importRecordRepo = importRecordRepo;
        this.conflictRepo = conflictRepo;
        this.recordRepo = recordRepo;
        this.sessionRepo = sessionRepo;
        this.auditRepo = auditRepo;
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.sectionRepo = sectionRepo;
        this.authService = authService;
        this.scopeService = scopeService;
    }

    @Override
    public ColumnDetectionDTO detectColumns(MultipartFile file) {
        authService.checkImportAttendance();

        ImportSource source = detectSource(file);
        List<String> columns = new ArrayList<>();

        try {
            if (source == ImportSource.EXCEL) {
                try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
                    Sheet sheet = wb.getSheetAt(0);
                    Row header = findFirstNonEmptyRow(sheet);
                    if (header != null) {
                        for (int i = 0; i < header.getLastCellNum(); i++) {
                            Cell cell = header.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                            columns.add(cell != null ? getCellValue(cell) : "");
                        }
                    }
                }
            } else if (source == ImportSource.CSV) {
                try (CSVReader reader = new CSVReaderBuilder(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)).build()) {
                    String[] header = reader.readNext();
                    if (header != null) {
                        for (String h : header) {
                            columns.add(h != null ? h.trim() : "");
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(source == ImportSource.EXCEL
                ? "Unable to read Excel file."
                : "Unable to read CSV file.", e);
        }

        return new ColumnDetectionDTO(source.name(), columns);
    }

    @Override
    public AttendanceImportDTO uploadImport(MultipartFile file, ColumnMappingDTO columnMapping) {
        authService.checkImportAttendance();

        var attendanceImport = new AttendanceImport();
        attendanceImport.setFilename(file.getOriginalFilename());
        attendanceImport.setSource(detectSource(file));
        attendanceImport.setUploadedBy(authService.getCurrentUserEntity());
        attendanceImport.setStatus(ImportStatus.UPLOADED);
        attendanceImport = importRepo.save(attendanceImport);

        try {
            attendanceImport.setStatus(ImportStatus.PROCESSING);
            importRepo.save(attendanceImport);

            List<String[]> rows = parseFile(file, attendanceImport.getSource());
            if (rows.isEmpty()) {
                throw new IllegalArgumentException(attendanceImport.getSource() == ImportSource.EXCEL
                    ? "Excel file contains no attendance records."
                    : "CSV file contains no attendance records.");
            }
            attendanceImport.setTotalRows(rows.size());

            int valid = 0, invalid = 0, duplicates = 0, conflicts = 0, unknownStudents = 0, unknownCourses = 0;

            for (int i = 0; i < rows.size(); i++) {
                String[] row = rows.get(i);
                var record = processRow(row, i + 1, attendanceImport, columnMapping);
                if (!scopeService.isInstitutionWide()) {
                    var rowCourse = record.getCourseCode() == null ? null
                            : courseRepo.findByCode(record.getCourseCode().trim()).orElse(null);
                    scopeService.checkCourseAccess(rowCourse == null ? null : rowCourse.getId());
                }
                importRecordRepo.save(record);

                switch (record.getValidationStatus()) {
                    case VALID -> valid++;
                    case INVALID -> invalid++;
                    case DUPLICATE -> duplicates++;
                    case CONFLICT -> conflicts++;
                    case UNKNOWN_STUDENT -> unknownStudents++;
                    case UNKNOWN_COURSE -> unknownCourses++;
                    default -> {}
                }
            }

            attendanceImport.setValidRows(valid);
            attendanceImport.setInvalidRows(invalid);
            attendanceImport.setDuplicateRows(duplicates);
            attendanceImport.setConflictRows(conflicts);
            attendanceImport.setUnknownStudents(unknownStudents);
            attendanceImport.setUnknownCourses(unknownCourses);
            attendanceImport.setStatus(ImportStatus.PREVIEW_READY);
            attendanceImport = importRepo.save(attendanceImport);

            logAudit(AuditOperation.IMPORT_CREATED, AuditResourceType.IMPORT, attendanceImport.getId(),
                null, "{\"filename\":\"" + file.getOriginalFilename() + "\",\"totalRows\":" + rows.size() + "}");

            return AttendanceImportDTO.from(attendanceImport);

        } catch (AccessDeniedException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            attendanceImport.setStatus(ImportStatus.FAILED);
            attendanceImport.setErrorMessage(e.getMessage());
            importRepo.save(attendanceImport);
            logAudit(AuditOperation.IMPORT_FAILED, AuditResourceType.IMPORT, attendanceImport.getId(),
                null, "{\"error\":\"" + e.getMessage() + "\"}");
            throw e;
        } catch (Exception e) {
            attendanceImport.setStatus(ImportStatus.FAILED);
            attendanceImport.setErrorMessage(e.getMessage());
            importRepo.save(attendanceImport);
            logAudit(AuditOperation.IMPORT_FAILED, AuditResourceType.IMPORT, attendanceImport.getId(),
                null, "{\"error\":\"" + e.getMessage() + "\"}");
            throw new RuntimeException("Import failed: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceImportDTO getImport(UUID importId) {
        var imp = importRepo.findById(importId)
            .orElseThrow(() -> new ResourceNotFoundException("Import not found"));
        checkImportOwner(imp);
        return AttendanceImportDTO.from(imp);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceImportDTO> listImports(String status, Pageable pageable) {
        ImportStatus importStatus = null;
        if (status != null) {
            importStatus = ImportStatus.valueOf(status.toUpperCase());
        }
        Page<AttendanceImport> imports = scopeService.isInstitutionWide()
                ? importRepo.findFiltered(importStatus, pageable)
                : importRepo.findFilteredByUploader(authService.getCurrentUserId(), importStatus, pageable);
        return imports.map(AttendanceImportDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceImportRecordDTO> getImportRecords(UUID importId, String validationStatus) {
        checkImportOwner(importRepo.findById(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import not found")));
        ImportRecordStatus status = null;
        if (validationStatus != null) {
            status = ImportRecordStatus.valueOf(validationStatus.toUpperCase());
        }
        List<AttendanceImportRecord> records;
        if (status != null) {
            records = importRecordRepo.findByImportIdAndStatus(importId, status);
        } else {
            records = importRecordRepo.findByAttendanceImportIdOrderByRowNumber(importId);
        }
        return records.stream().map(this::toImportRecordDTO).collect(Collectors.toList());
    }

    @Override
    public AttendanceImportDTO confirmImport(UUID importId) {
        authService.checkConfirmImport();

        var imp = importRepo.findById(importId)
            .orElseThrow(() -> new ResourceNotFoundException("Import not found"));
        checkImportOwner(imp);

        if (imp.getStatus() != ImportStatus.PREVIEW_READY) {
            throw new IllegalStateException("Import is not in PREVIEW_READY status");
        }

        var validRecords = importRecordRepo.findByImportIdAndStatus(importId, ImportRecordStatus.VALID);

        for (var record : validRecords) {
            if (record.getMatchedSession() != null && record.getMatchedStudent() != null) {
                var existing = recordRepo.findBySessionIdAndStudentId(
                    record.getMatchedSession().getId(), record.getMatchedStudent().getId());

                if (existing.isEmpty()) {
                    var attendanceRecord = new AttendanceRecord(
                        record.getMatchedSession(), record.getMatchedStudent(),
                        record.getNormalizedStatus(), authService.getCurrentUserEntity());
                    recordRepo.save(attendanceRecord);
                }
            }
        }

        imp.setStatus(ImportStatus.COMPLETED);
        imp = importRepo.save(imp);

        logAudit(AuditOperation.IMPORT_CONFIRMED, AuditResourceType.IMPORT, importId,
            null, "{\"validRows\":" + imp.getValidRows() + "}");

        return AttendanceImportDTO.from(imp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceConflictDTO> getImportConflicts(UUID importId, Pageable pageable) {
        checkImportOwner(importRepo.findById(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import not found")));
        return conflictRepo.findByImportRecord_AttendanceImport_Id(importId)
            .stream()
            .map(AttendanceConflictDTO::from)
            .collect(Collectors.toList());
    }

    @Override
    public AttendanceConflictDTO resolveConflict(UUID conflictId, ResolveConflictRequest request) {
        authService.checkResolveConflict();

        var conflict = conflictRepo.findById(conflictId)
            .orElseThrow(() -> new ResourceNotFoundException("Conflict not found"));
        checkImportOwner(conflict.getImportRecord().getAttendanceImport());

        conflict.setResolution(request.resolution());
        conflict.setResolvedBy(authService.getCurrentUserEntity());
        conflict.setResolvedAt(java.time.Instant.now());
        conflict.setReason(request.reason());
        conflict = conflictRepo.save(conflict);

        if (request.resolution() == ConflictResolution.USE_IMPORTED) {
            if (conflict.getExistingRecord() != null) {
                conflict.getExistingRecord().setStatus(conflict.getImportedStatus());
                recordRepo.save(conflict.getExistingRecord());
            }
        }

        logAudit(AuditOperation.CONFLICT_RESOLVED, AuditResourceType.CONFLICT, conflictId,
            "{\"resolution\":\"PENDING\"}", "{\"resolution\":\"" + request.resolution() + "\"}");

        return AttendanceConflictDTO.from(conflict);
    }

    private void checkImportOwner(AttendanceImport attendanceImport) {
        if (!scopeService.isInstitutionWide()
                && (attendanceImport.getUploadedBy() == null
                || !attendanceImport.getUploadedBy().getId().equals(authService.getCurrentUserId()))) {
            throw new AccessDeniedException("Attendance imports are restricted to their uploader");
        }
    }

    // ==================== PRIVATE HELPERS ====================

    private ImportSource detectSource(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename != null) {
            String lower = filename.toLowerCase();
            if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) {
                if (!hasOfficeMagic(file)) {
                    throw new IllegalArgumentException("Unable to read Excel file.");
                }
                return ImportSource.EXCEL;
            } else if (lower.endsWith(".csv")) {
                return ImportSource.CSV;
            }
        }
        throw new IllegalArgumentException("Unsupported file format.");
    }

    private boolean hasOfficeMagic(MultipartFile file) {
        byte[] magic = new byte[4];
        try (InputStream in = file.getInputStream()) {
            int read = in.read(magic);
            if (read < 4) return false;
            if ((magic[0] & 0xFF) == 0x50 && (magic[1] & 0xFF) == 0x4B) return true;
            if ((magic[0] & 0xFF) == 0xD0 && (magic[1] & 0xFF) == 0xCF
                && (magic[2] & 0xFF) == 0x11 && (magic[3] & 0xFF) == 0xE0) return true;
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    private List<String[]> parseFile(MultipartFile file, ImportSource source) throws Exception {
        List<String[]> rows = new ArrayList<>();

if (source == ImportSource.EXCEL) {
            try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
                Sheet sheet = workbook.getSheetAt(0);
                Row header = findFirstNonEmptyRow(sheet);
                if (header == null) return rows;
                int firstDataRow = header.getRowNum() + 1;
                for (int r = firstDataRow; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    int lastCell = row.getLastCellNum();
                    if (lastCell < 0) continue;
                    String[] rowData = new String[lastCell];
                    for (int i = 0; i < lastCell; i++) {
                        Cell cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                        rowData[i] = cell != null ? getCellValue(cell) : "";
                    }
                    rows.add(rowData);
                }
            } catch (Exception e) {
                throw new IllegalArgumentException("Unable to read Excel file.", e);
            }
        } else if (source == ImportSource.CSV) {
            try (CSVReader reader = new CSVReaderBuilder(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)).build()) {
                String[] record;
                boolean headerSkipped = false;
                while ((record = reader.readNext()) != null) {
                    if (record.length == 0) continue;
                    if (!headerSkipped) {
                        headerSkipped = true;
                        continue;
                    }
                    String[] trimmed = new String[record.length];
                    for (int i = 0; i < record.length; i++) {
                        trimmed[i] = record[i] != null ? record[i].trim() : "";
                    }
                    rows.add(trimmed);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Unable to read CSV file.", e);
            }
        }

        return rows;
    }

    private Row findFirstNonEmptyRow(Sheet sheet) {
        for (Row row : sheet) {
            if (row != null && hasAnyCellValue(row)) return row;
        }
        return null;
    }

    private boolean hasAnyCellValue(Row row) {
        int lastCell = row.getLastCellNum();
        if (lastCell < 0) return false;
        for (int i = 0; i < lastCell; i++) {
            Cell cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if (cell != null && !getCellValue(cell).isEmpty()) return true;
        }
        return false;
    }

    private String getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString();
                }
                double val = cell.getNumericCellValue();
                yield val == Math.floor(val) ? String.valueOf((long) val) : String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    CellType cached = cell.getCachedFormulaResultType();
                    if (cached == CellType.STRING) {
                        yield cell.getStringCellValue().trim();
                    } else if (cached == CellType.BOOLEAN) {
                        yield String.valueOf(cell.getBooleanCellValue());
                    } else {
                        yield "";
                    }
                } catch (Exception e) {
                    yield "";
                }
            }
            case BLANK -> "";
            default -> "";
        };
    }

    private AttendanceImportRecord processRow(String[] row, int rowNum, AttendanceImport importEntity, ColumnMappingDTO mapping) {
        var record = new AttendanceImportRecord();
        record.setAttendanceImport(importEntity);
        record.setRowNumber(rowNum);

        record.setEnrollmentNo(getFieldSafe(row, mapping != null ? mapping.enrollmentNoColumn() : 0));
        record.setStudentName(getFieldSafe(row, mapping != null ? mapping.studentNameColumn() : 1));
        record.setCourseCode(getFieldSafe(row, mapping != null ? mapping.courseCodeColumn() : 2));
        record.setSectionName(getFieldSafe(row, mapping != null ? mapping.sectionNameColumn() : 3));

        String dateStr = getFieldSafe(row, mapping != null ? mapping.dateColumn() : 4);
        String statusStr = getFieldSafe(row, mapping != null ? mapping.statusColumn() : 5);

        try {
            if (dateStr != null && !dateStr.isEmpty()) {
                record.setSessionDate(parseDate(dateStr));
            }
        } catch (DateTimeParseException e) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Invalid date format: " + dateStr);
            return record;
        }

        AttendanceStatus normalizedStatus = normalizeStatus(statusStr);
        if (normalizedStatus == null) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Invalid status: " + statusStr);
            return record;
        }
        record.setStatus(normalizedStatus);
        record.setNormalizedStatus(normalizedStatus);

        if (record.getEnrollmentNo() == null || record.getEnrollmentNo().isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Missing enrollment number");
            return record;
        }

        var student = studentRepo.findByEnrollmentNo(record.getEnrollmentNo());
        if (student.isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.UNKNOWN_STUDENT);
            record.setValidationErrors("Student not found: " + record.getEnrollmentNo());
            return record;
        }
        record.setMatchedStudent(student.get());

        if (record.getCourseCode() == null || record.getCourseCode().isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Missing course code");
            return record;
        }
        var course = courseRepo.findByCode(record.getCourseCode());
        if (course.isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.UNKNOWN_COURSE);
            record.setValidationErrors("Course not found: " + record.getCourseCode());
            return record;
        }

        if (record.getSectionName() == null || record.getSectionName().isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Missing section name");
            return record;
        }
        var section = sectionRepo.findByCourseCodeAndSectionNameIgnoreCase(
            record.getCourseCode(), record.getSectionName());
        if (section.isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.UNKNOWN_COURSE);
            record.setValidationErrors("Section not found for course: " + record.getCourseCode()
                + " - " + record.getSectionName());
            return record;
        }

        if (record.getSessionDate() == null) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("Missing session date");
            return record;
        }

        var sessions = sessionRepo.findBySectionIdAndSessionDate(
            section.get().getId(), record.getSessionDate());
        if (sessions.isEmpty()) {
            record.setValidationStatus(ImportRecordStatus.INVALID);
            record.setValidationErrors("No matching session found for date: " + record.getSessionDate());
            return record;
        }
        var matchedSession = sessions.get(0);
        record.setMatchedSession(matchedSession);

        boolean exists = recordRepo.existsBySessionIdAndStudentId(matchedSession.getId(), student.get().getId());
        if (exists) {
            var existing = recordRepo.findBySessionIdAndStudentId(matchedSession.getId(), student.get().getId());
            if (existing.isPresent() && existing.get().getStatus() != normalizedStatus) {
                record.setValidationStatus(ImportRecordStatus.CONFLICT);
                record.setValidationErrors("Status conflict: existing=" + existing.get().getStatus() + ", imported=" + normalizedStatus);
                createConflict(record, existing.get(), matchedSession, student.get(), normalizedStatus);
                return record;
            }
            record.setValidationStatus(ImportRecordStatus.DUPLICATE);
            record.setValidationErrors("Record already exists");
            return record;
        }

        record.setValidationStatus(ImportRecordStatus.VALID);
        return record;
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new DateTimeParseException("Empty date value", raw, 0);
        }
        String value = raw.trim();
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // try next format
            }
        }
        throw new DateTimeParseException("No supported date format for: " + value, value, 0);
    }

    private AttendanceStatus normalizeStatus(String status) {
        if (status == null) return null;
        String normalized = status.trim().toUpperCase();
        return switch (normalized) {
            case "PRESENT", "P", "YES", "Y", "1", "TRUE", "ATTENDED" -> AttendanceStatus.PRESENT;
            case "ABSENT", "A", "NO", "N", "0", "FALSE", "MISSING" -> AttendanceStatus.ABSENT;
            case "EXCUSED", "E", "LATE", "L" -> AttendanceStatus.EXCUSED;
            default -> null;
        };
    }

    private String getFieldSafe(String[] row, int index) {
        if (index < 0 || index >= row.length) return null;
        String val = row[index];
        return (val != null && !val.isEmpty()) ? val.trim() : null;
    }

    private void createConflict(AttendanceImportRecord importRecord, AttendanceRecord existingRecord,
                                 AttendanceSession session, com.campus.erp.student.Student student, AttendanceStatus importedStatus) {
        var conflict = new AttendanceConflict();
        conflict.setImportRecord(importRecord);
        conflict.setExistingRecord(existingRecord);
        conflict.setSession(session);
        conflict.setStudent(student);
        conflict.setExistingStatus(existingRecord.getStatus());
        conflict.setImportedStatus(importedStatus);
        conflict.setResolution(ConflictResolution.PENDING);
        conflictRepo.save(conflict);
    }

    private void logAudit(AuditOperation operation, AuditResourceType resourceType,
                          UUID resourceId, String before, String after) {
        var log = new AttendanceAuditLog();
        log.setOperation(operation);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setBeforeState(before);
        log.setAfterState(after);
        log.setUser(authService.getCurrentUserEntity());
        auditRepo.save(log);
    }

    private AttendanceImportRecordDTO toImportRecordDTO(AttendanceImportRecord r) {
        return new AttendanceImportRecordDTO(
            r.getId(), r.getRowNumber(), r.getEnrollmentNo(), r.getStudentName(),
            r.getCourseCode(), r.getSectionName(),
            r.getSessionDate() != null ? r.getSessionDate().toString() : null,
            r.getStatus() != null ? r.getStatus().name() : null,
            r.getNormalizedStatus() != null ? r.getNormalizedStatus().name() : null,
            r.getValidationStatus().name(), r.getValidationErrors(),
            r.getMatchedStudent() != null ? r.getMatchedStudent().getId() : null,
            r.getMatchedSession() != null ? r.getMatchedSession().getId() : null
        );
    }
}
