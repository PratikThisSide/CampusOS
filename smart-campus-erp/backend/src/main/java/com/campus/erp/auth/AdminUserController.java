package com.campus.erp.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import com.opencsv.CSVReader;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import com.campus.erp.student.StudentRepository;
import com.campus.erp.faculty.FacultyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthSessionService sessionService;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    public AdminUserController(UserService userService, UserRepository userRepository,
                               AuthSessionService sessionService, StudentRepository studentRepository,
                               FacultyRepository facultyRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.sessionService = sessionService;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('users:read')")
    public List<UserSummary> listUsers() {
        return userService.listUsers().stream().map(UserSummary::from).toList();
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('users:manage')")
    public ResponseEntity<UserSummary> setEnabled(@PathVariable UUID userId,
                                                   @Valid @RequestBody AccountStatusRequest request) {
        User target = userService.findUserById(userId);
        if (!request.enabled()) {
            ensureNotSelf(target);
            if (target.getRole() == UserRole.ADMIN && target.isEnabled()
                    && userRepository.countByRoleAndEnabledTrue(UserRole.ADMIN) <= 1) {
                throw new IllegalArgumentException("The last enabled administrator cannot be disabled");
            }
        }
        User updated = userService.setEnabled(userId, request.enabled());
        if (!request.enabled()) sessionService.revokeAll(updated);
        return ResponseEntity.ok(UserSummary.from(updated));
    }

    @PostMapping("/{userId}/reset-password")
    @PreAuthorize("hasAuthority('users:manage')")
    public ResponseEntity<ResetPasswordResponse> forcePasswordReset(@PathVariable UUID userId) {
        User target = userService.findUserById(userId);
        ensureNotSelf(target);
        String temporaryPassword = generateTemporaryPassword();
        User updated = userService.forcePasswordReset(userId, temporaryPassword);
        sessionService.revokeAll(updated);
        return ResponseEntity.ok(new ResetPasswordResponse(updated.getId(), temporaryPassword, true));
    }

    @PatchMapping("/{userId}/role")
    @PreAuthorize("hasAuthority('users:manage')")
    public ResponseEntity<UserSummary> changeRole(@PathVariable UUID userId,
                                                  @Valid @RequestBody ChangeRoleRequest request) {
        User target = userService.findUserById(userId);
        ensureNotSelf(target);
        if (target.getRole() == UserRole.ADMIN && target.isEnabled() && request.role() != UserRole.ADMIN
                && userRepository.countByRoleAndEnabledTrue(UserRole.ADMIN) <= 1) {
            throw new IllegalArgumentException("The last enabled administrator cannot be demoted");
        }
        User updated = userService.changeRole(userId, request.role());
        sessionService.revokeAll(updated);
        return ResponseEntity.ok(UserSummary.from(updated));
    }

    private static void ensureNotSelf(User target) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        UUID actorId = principal instanceof User user ? user.getId()
                : principal instanceof SecurityUser securityUser ? securityUser.getUser().getId() : null;
        if (actorId != null && actorId.equals(target.getId())) {
            throw new IllegalArgumentException("Administrators cannot disable, reset, or change their own account here");
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('users:create')")
    public ResponseEntity<CreateUserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        validateProfileLink(request);
        String temporaryPassword = generateTemporaryPassword();
        User user = userService.createUser(request.username(), request.email(), temporaryPassword,
                request.role(), request.studentId(), request.facultyId(), true);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateUserResponse(user.getId(), user.getUsername(), user.getEmail(),
                        user.getRole(), temporaryPassword, LocalDateTime.now(), true));
    }

    @GetMapping(value = "/bulk-import/template", produces = "text/csv")
    @PreAuthorize("hasAuthority('users:create')")
    public ResponseEntity<String> bulkImportTemplate() {
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=campusos-users-template.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body("username,email,role,studentId,facultyId\nexample.admin,admin@example.edu,ADMIN,,\n");
    }

    @PostMapping(value = "/bulk-import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('users:create')")
    public ResponseEntity<BulkImportResponse> bulkImport(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "true") boolean dryRun) {
        List<ImportRow> rows = validateImport(file);
        int validCount = (int) rows.stream().filter(ImportRow::valid).count();
        int invalidCount = rows.size() - validCount;
        if (dryRun || invalidCount > 0) {
            BulkImportResponse response = new BulkImportResponse(dryRun, validCount, invalidCount, 0, rows, List.of());
            return invalidCount > 0 && !dryRun
                    ? ResponseEntity.badRequest().body(response)
                    : ResponseEntity.ok(response);
        }

        List<UserService.BulkAccountCreate> accounts = rows.stream()
                .map(row -> new UserService.BulkAccountCreate(row.username(), row.email(), generateTemporaryPassword(),
                        row.role(), row.studentId(), row.facultyId()))
                .toList();
        List<User> createdUsers = userService.createUsersAtomically(accounts);
        List<CreateUserResponse> created = new ArrayList<>();
        for (int i = 0; i < createdUsers.size(); i++) {
            User user = createdUsers.get(i);
            created.add(new CreateUserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                    accounts.get(i).temporaryPassword(), user.getCreatedAt(), true));
        }
        return ResponseEntity.ok(new BulkImportResponse(false, validCount, 0, created.size(), rows, created));
    }

    private List<ImportRow> validateImport(MultipartFile file) {
        List<ImportRow> rows = new ArrayList<>();
        if (file.isEmpty() || file.getSize() > 5_242_880) {
            return List.of(new ImportRow(0, "", "", null, null, null, false,
                    List.of("Upload a non-empty CSV or XLSX file no larger than 5 MB")));
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!filename.endsWith(".csv") && !filename.endsWith(".xlsx")) {
            return List.of(new ImportRow(0, "", "", null, null, null, false,
                    List.of("Upload a .csv or .xlsx file")));
        }

        try {
            List<String[]> dataRows = filename.endsWith(".xlsx") ? readXlsx(file) : readCsv(file);
            if (dataRows.isEmpty()) return List.of(new ImportRow(0, "", "", null, null, null, false,
                    List.of("File has no header row")));
            String[] header = dataRows.get(0);
            if (header == null) return List.of(new ImportRow(0, "", "", null, null, null, false,
                    List.of("File has no header row")));
            Map<String, Integer> columns = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                String name = header[i].replace("\uFEFF", "").trim().toLowerCase();
                if (!name.isBlank()) columns.put(name, i);
            }
            for (String required : List.of("username", "email", "role")) {
                if (!columns.containsKey(required)) {
                    return List.of(new ImportRow(1, "", "", null, null, null, false,
                            List.of("Missing required column: " + required)));
                }
            }

            Set<String> usernames = new HashSet<>();
            Set<String> emails = new HashSet<>();
            int rowNumber = 1;
            String[] cells;
            for (int dataIndex = 1; dataIndex < dataRows.size(); dataIndex++) {
                cells = dataRows.get(dataIndex);
                rowNumber++;
                if (Arrays.stream(cells).allMatch(value -> value == null || value.isBlank())) continue;
                if (rows.size() == 500) {
                    rows.add(new ImportRow(rowNumber, "", "", null, null, null, false,
                            List.of("A single import is limited to 500 accounts")));
                    break;
                }

                List<String> errors = new ArrayList<>();
                String username = cell(cells, columns, "username").trim();
                String email = cell(cells, columns, "email").trim();
                String roleValue = cell(cells, columns, "role").trim().toUpperCase();
                UUID studentId = parseId(cell(cells, columns, "studentid"), "studentId", errors);
                UUID facultyId = parseId(cell(cells, columns, "facultyid"), "facultyId", errors);
                UserRole role = null;
                try { role = UserRole.valueOf(roleValue); }
                catch (IllegalArgumentException ex) { errors.add("Role must be one of " + Arrays.toString(UserRole.values())); }

                if (!username.matches("[A-Za-z0-9._-]{3,50}")) errors.add("Username must be 3–50 letters, digits, dots, underscores, or hyphens");
                if (email.length() > 255 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) errors.add("Email address is invalid");
                String usernameKey = username.toLowerCase();
                String emailKey = email.toLowerCase();
                if (!usernames.add(usernameKey) || userRepository.existsByUsername(username)) errors.add("Username is already in use or duplicated in this file");
                if (!emails.add(emailKey) || userRepository.existsByEmail(email)) errors.add("Email is already in use or duplicated in this file");

                if (role != null) {
                    boolean needsStudent = role == UserRole.STUDENT;
                    boolean needsFaculty = role == UserRole.FACULTY || role == UserRole.HOD;
                    if (needsStudent != (studentId != null) || needsFaculty != (facultyId != null)) {
                        errors.add("Student accounts require only studentId; faculty and HOD accounts require only facultyId");
                    }
                    if (studentId != null && !studentRepository.existsById(studentId)) errors.add("Student profile was not found");
                    if (facultyId != null && !facultyRepository.existsById(facultyId)) errors.add("Faculty profile was not found");
                }
                rows.add(new ImportRow(rowNumber, username, email, role, studentId, facultyId, errors.isEmpty(), List.copyOf(errors)));
            }
            if (rows.isEmpty()) rows.add(new ImportRow(0, "", "", null, null, null, false, List.of("CSV has no account rows")));
        } catch (Exception ex) {
            return List.of(new ImportRow(0, "", "", null, null, null, false,
                    List.of("Could not parse import file: " + ex.getMessage())));
        }
        return rows;
    }

    private static List<String[]> readCsv(MultipartFile file) throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.readAll();
        }
    }

    private static List<String[]> readXlsx(MultipartFile file) throws Exception {
        List<String[]> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (var input = file.getInputStream(); Workbook workbook = WorkbookFactory.create(input)) {
            if (workbook.getNumberOfSheets() == 0) return rows;
            var sheet = workbook.getSheetAt(0);
            int maxColumns = 0;
            for (Row row : sheet) maxColumns = Math.max(maxColumns, row.getLastCellNum());
            if (maxColumns == 0) return rows;
            for (Row row : sheet) {
                String[] cells = new String[maxColumns];
                for (int i = 0; i < maxColumns; i++) {
                    var cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    cells[i] = cell == null ? "" : formatter.formatCellValue(cell);
                }
                rows.add(cells);
            }
        }
        return rows;
    }

    private static String cell(String[] cells, Map<String, Integer> columns, String name) {
        Integer index = columns.get(name);
        return index == null || index >= cells.length || cells[index] == null ? "" : cells[index];
    }

    private static UUID parseId(String value, String field, List<String> errors) {
        if (value == null || value.isBlank()) return null;
        try { return UUID.fromString(value.trim()); }
        catch (IllegalArgumentException ex) { errors.add(field + " must be a UUID"); return null; }
    }

    private static String generateTemporaryPassword() {
        String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String lower = "abcdefghijkmnopqrstuvwxyz";
        String digits = "23456789";
        String symbols = "!@#$%*-_=+?";
        String all = upper + lower + digits + symbols;
        char[] password = new char[20];
        password[0] = upper.charAt(SECURE_RANDOM.nextInt(upper.length()));
        password[1] = lower.charAt(SECURE_RANDOM.nextInt(lower.length()));
        password[2] = digits.charAt(SECURE_RANDOM.nextInt(digits.length()));
        password[3] = symbols.charAt(SECURE_RANDOM.nextInt(symbols.length()));
        for (int i = 4; i < password.length; i++) password[i] = all.charAt(SECURE_RANDOM.nextInt(all.length()));
        for (int i = password.length - 1; i > 0; i--) {
            int swap = SECURE_RANDOM.nextInt(i + 1);
            char value = password[i];
            password[i] = password[swap];
            password[swap] = value;
        }
        return new String(password);
    }

    private static void validateProfileLink(CreateUserRequest request) {
        boolean requiresStudent = request.role() == UserRole.STUDENT;
        boolean requiresFaculty = request.role() == UserRole.FACULTY || request.role() == UserRole.HOD;
        if (requiresStudent != (request.studentId() != null)
                || requiresFaculty != (request.facultyId() != null)) {
            throw new IllegalArgumentException("A student account must link only a student profile; faculty and HOD accounts must link only a faculty profile");
        }
    }

    public record CreateUserRequest(
            @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "[A-Za-z0-9._-]+") String username,
            @NotBlank @Email @Size(max = 255) String email,
            @NotNull UserRole role,
            UUID studentId,
            UUID facultyId) { }

    public record CreateUserResponse(UUID id, String username, String email, UserRole role,
                                     String temporaryPassword, LocalDateTime createdAt,
                                     boolean requiresPasswordChange) { }
    public record ImportRow(int rowNumber, String username, String email, UserRole role, UUID studentId,
                            UUID facultyId, boolean valid, List<String> errors) { }
    public record BulkImportResponse(boolean dryRun, int validCount, int invalidCount, int createdCount,
                                     List<ImportRow> rows, List<CreateUserResponse> createdUsers) { }
    public record AccountStatusRequest(@NotNull Boolean enabled) { }
    public record ChangeRoleRequest(@NotNull UserRole role) { }
    public record ResetPasswordResponse(UUID userId, String temporaryPassword, boolean requiresPasswordChange) { }
    public record UserSummary(UUID id, String username, String email, UserRole role, boolean enabled,
                              boolean mustChangePassword, LocalDateTime createdAt, LocalDateTime updatedAt) {
        static UserSummary from(User user) {
            return new UserSummary(user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                    user.isEnabled(), user.mustChangePassword(), user.getCreatedAt(), user.getUpdatedAt());
        }
    }
}
