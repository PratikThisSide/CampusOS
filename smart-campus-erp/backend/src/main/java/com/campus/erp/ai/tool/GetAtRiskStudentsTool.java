package com.campus.erp.ai.tool;

import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceStatus;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetAtRiskStudentsTool implements Tool {

    private final AttendanceRecordRepository recordRepo;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final com.campus.erp.attendance.InstitutionalPolicyRepository policyRepo;

    public GetAtRiskStudentsTool(AttendanceRecordRepository recordRepo, UserRepository userRepository,
                                  FacultyRepository facultyRepository,
                                  com.campus.erp.attendance.InstitutionalPolicyRepository policyRepo) {
        this.recordRepo = recordRepo;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.policyRepo = policyRepo;
    }

    @Override public String getName() { return "getAtRiskStudents"; }
    @Override public String getDescription() {
        return "Returns students below the institutional attendance threshold within the caller's authorized scope. Input: {\"limit\":10} optional (1-10, default 5). STUDENT not allowed. FACULTY sees own sections, HOD sees own department, ADMIN/PRINCIPAL sees all.";
    }
    @Override public String getInputSchema() { return "{\"limit\":5}"; }

    @Override
    public boolean isAuthorized(ToolContext ctx, JsonNode input) {
        if (ctx.principal() == null) return false;
        var user = userRepository.findByUsername(ctx.principal().getUsername()).orElse(null);
        if (user == null) return false;
        String role = user.getRole().name();
        if ("STUDENT".equals(role)) return false;
        if ("FACULTY".equals(role)) return user.getFacultyId() != null;
        if ("HOD".equals(role)) {
            if (user.getFacultyId() == null) return false;
            var fac = facultyRepository.findById(user.getFacultyId()).orElse(null);
            return fac != null && fac.getDepartment() != null;
        }
        return "ADMIN".equals(role) || "PRINCIPAL".equals(role);
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input == null || input.isNull() || input.isEmpty()) return null;
        if (input.has("limit")) {
            if (!input.get("limit").isNumber() || !input.get("limit").canConvertToInt()) return "limit must be an integer 1-10";
            int l = input.get("limit").asInt();
            if (l < 1 || l > 10) return "limit must be between 1 and 10";
        }
        if (input.has("sql") || input.has("query") || input.has("table") || input.has("departmentId") || input.has("studentId") || input.has("SELECT") || input.has("DROP")) {
            return "Invalid input fields.";
        }
        // Check for SQL-like strings in any value
        for (var it = input.fields(); it.hasNext(); ) {
            var e = it.next();
            String v = e.getValue().asText("").toLowerCase();
            if (v.contains("select ") || v.contains("drop ") || v.contains(";") || v.contains("--")) return "Invalid input.";
        }
        return null;
    }

    @Override
    public ToolResult execute(ToolContext ctx, JsonNode input) {
        String v = validateInput(input);
        if (v != null) return ToolResult.invalidInput(v);
        if (!isAuthorized(ctx, input)) return ToolResult.unauthorized("You are not authorized to view at-risk students.");

        int limit = 5;
        if (input != null && input.has("limit") && input.get("limit").isNumber()) limit = input.get("limit").asInt();

        var user = userRepository.findByUsername(ctx.principal().getUsername()).orElse(null);
        if (user == null) return ToolResult.unauthorized("User not found.");
        String role = user.getRole().name();

        double threshold = getThreshold();
        List<Object[]> raw;
        if ("ADMIN".equals(role) || "PRINCIPAL".equals(role)) {
            raw = recordRepo.statsPerStudent();
        } else if ("HOD".equals(role)) {
            var fac = facultyRepository.findById(user.getFacultyId()).orElse(null);
            if (fac == null || fac.getDepartment() == null) return ToolResult.error("HOD department not found.");
            raw = recordRepo.statsPerStudentByDepartment(fac.getDepartment().getId());
        } else if ("FACULTY".equals(role)) {
            raw = recordRepo.statsPerStudentByFaculty(user.getFacultyId());
        } else {
            return ToolResult.unauthorized("Not authorized.");
        }

        List<Map<String, Object>> atRisk = new ArrayList<>();
        for (Object[] row : raw) {
            // raw for ADMIN: [studentId, count, presentSum] — 3 cols
            // raw for dept/faculty: [studentId, name, enrollmentNo, count, presentSum] — 5 cols
            String studentId, name = null, enrollmentNo = null;
            long total, present;
            if (row.length >= 5) {
                studentId = row[0].toString();
                name = (String) row[1];
                enrollmentNo = (String) row[2];
                total = ((Number) row[3]).longValue();
                present = row[4] != null ? ((Number) row[4]).longValue() : 0;
            } else if (row.length == 3) {
                studentId = row[0].toString();
                total = ((Number) row[1]).longValue();
                present = row[2] != null ? ((Number) row[2]).longValue() : 0;
            } else continue;
            double pct = total > 0 ? (double) present / total * 100 : 0;
            if (pct < threshold) {
                var m = new LinkedHashMap<String, Object>();
                m.put("studentId", studentId);
                if (name != null) m.put("name", name);
                if (enrollmentNo != null) m.put("enrollmentNo", enrollmentNo);
                m.put("attendancePercentage", Math.round(pct * 10) / 10.0);
                m.put("totalSessions", total);
                m.put("presentCount", present);
                m.put("status", "AT_RISK");
                atRisk.add(m);
            }
        }
        atRisk.sort((a, b) -> Double.compare(((Number) a.get("attendancePercentage")).doubleValue(), ((Number) b.get("attendancePercentage")).doubleValue()));
        if (atRisk.size() > limit) atRisk = atRisk.subList(0, limit);

        var data = new LinkedHashMap<String, Object>();
        data.put("count", atRisk.size());
        data.put("threshold", threshold);
        data.put("students", atRisk);
        return ToolResult.success(data);
    }

    private double getThreshold() {
        return policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .map(p -> { try { return Double.parseDouble(p.getPolicyValue()); } catch (Exception e) { return 75.0; } }).orElse(75.0);
    }
}
