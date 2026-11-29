package com.campus.erp.ai.tool;

import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetDepartmentAttendanceTool implements Tool {

    private final AttendanceRecordRepository recordRepo;
    private final DepartmentRepository departmentRepo;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final com.campus.erp.attendance.InstitutionalPolicyRepository policyRepo;

    public GetDepartmentAttendanceTool(AttendanceRecordRepository recordRepo, DepartmentRepository departmentRepo,
                                       UserRepository userRepository, FacultyRepository facultyRepository,
                                       com.campus.erp.attendance.InstitutionalPolicyRepository policyRepo) {
        this.recordRepo = recordRepo;
        this.departmentRepo = departmentRepo;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.policyRepo = policyRepo;
    }

    @Override public String getName() { return "getDepartmentAttendance"; }
    @Override public String getDescription() {
        return "Returns attendance statistics for a department. Input: {\"department\":\"CSE\"} optional (code, e.g., CSE, IT, ECE). HOD sees only own department; ADMIN/PRINCIPAL can query any or all. STUDENT not allowed; FACULTY only own department.";
    }
    @Override public String getInputSchema() { return "{\"department\":\"CSE\"}"; }

    @Override
    public boolean isAuthorized(ToolContext ctx, JsonNode input) {
        if (ctx.principal() == null) return false;
        var user = userRepository.findByUsername(ctx.principal().getUsername()).orElse(null);
        if (user == null) return false;
        String role = user.getRole().name();
        if ("STUDENT".equals(role)) return false;
        if ("FACULTY".equals(role)) {
            if (user.getFacultyId() == null) return false;
            var fac = facultyRepository.findById(user.getFacultyId()).orElse(null);
            return fac != null && fac.getDepartment() != null;
        }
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
        if (input.has("department")) {
            String dep = input.get("department").asText("").trim();
            if (dep.length() > 10) return "department code too long";
            if (!dep.matches("[a-zA-Z0-9]+")) return "Invalid department code";
        }
        if (input.has("sql") || input.has("query") || input.has("SELECT") || input.has("DROP") || input.has("table")) return "Invalid input.";
        if (input.has("departmentId") || input.has("id")) {
            // Do not allow raw ID override for HOD
            // We'll handle via code check, but reject id field to prevent bypass
            return "Use department code, not ID.";
        }
        if (input.size() > 1) return "Too many fields.";
        return null;
    }

    @Override
    public ToolResult execute(ToolContext ctx, JsonNode input) {
        String v = validateInput(input);
        if (v != null) return ToolResult.invalidInput(v);
        if (!isAuthorized(ctx, input)) return ToolResult.unauthorized("You are not authorized to view department attendance.");

        var user = userRepository.findByUsername(ctx.principal().getUsername()).orElse(null);
        if (user == null) return ToolResult.unauthorized("User not found.");
        String role = user.getRole().name();
        String requestedDept = input != null && input.has("department") ? input.get("department").asText("").trim().toUpperCase() : null;
        double threshold = getThreshold();

        List<Map<String, Object>> resultDepts = new ArrayList<>();

        if ("HOD".equals(role) || "FACULTY".equals(role)) {
            var fac = facultyRepository.findById(user.getFacultyId()).orElse(null);
            if (fac == null || fac.getDepartment() == null) return ToolResult.error("Department not found.");
            String ownCode = fac.getDepartment().getCode();
            if (requestedDept != null && !requestedDept.equalsIgnoreCase(ownCode)) {
                return ToolResult.unauthorized("You are not authorized to view another department.");
            }
            // Return own department stats
            var stats = getDeptStats(ownCode, threshold);
            if (stats != null) resultDepts.add(stats);
        } else if ("ADMIN".equals(role) || "PRINCIPAL".equals(role)) {
            if (requestedDept != null) {
                var stats = getDeptStats(requestedDept, threshold);
                if (stats == null) return ToolResult.notFound("Department not found: " + requestedDept);
                resultDepts.add(stats);
            } else {
                // All departments
                for (Object[] row : recordRepo.statsPerDepartment()) {
                    String code = (String) row[0];
                    String name = (String) row[1];
                    long total = ((Number) row[2]).longValue();
                    long present = row[3] != null ? ((Number) row[3]).longValue() : 0;
                    double avg = total > 0 ? (double) present / total * 100 : 0;
                    var m = new LinkedHashMap<String, Object>();
                    m.put("department", code);
                    m.put("departmentName", name);
                    m.put("averageAttendance", Math.round(avg * 10) / 10.0);
                    m.put("threshold", threshold);
                    m.put("totalRecords", total);
                    m.put("presentCount", present);
                    long atRisk = countAtRiskForDept(code, threshold);
                    m.put("atRiskCount", atRisk);
                    resultDepts.add(m);
                }
                if (resultDepts.isEmpty()) {
                    // No attendance yet — still return empty but success
                }
            }
        }

        var data = new LinkedHashMap<String, Object>();
        data.put("threshold", threshold);
        data.put("departments", resultDepts);
        if (resultDepts.size() == 1) {
            data.putAll(resultDepts.get(0));
        }
        return ToolResult.success(data);
    }

    private Map<String, Object> getDeptStats(String code, double threshold) {
        var deptOpt = departmentRepo.findByCode(code);
        if (deptOpt.isEmpty()) return null;
        Department dept = deptOpt.get();
        // Find stats for this dept via statsPerDepartment
        for (Object[] row : recordRepo.statsPerDepartment()) {
            if (code.equalsIgnoreCase((String) row[0])) {
                long total = ((Number) row[2]).longValue();
                long present = row[3] != null ? ((Number) row[3]).longValue() : 0;
                double avg = total > 0 ? (double) present / total * 100 : 0;
                var m = new LinkedHashMap<String, Object>();
                m.put("department", code);
                m.put("departmentName", (String) row[1]);
                m.put("averageAttendance", Math.round(avg * 10) / 10.0);
                m.put("threshold", threshold);
                m.put("totalRecords", total);
                m.put("presentCount", present);
                m.put("atRiskCount", countAtRiskForDept(code, threshold));
                return m;
            }
        }
        var m = new LinkedHashMap<String, Object>();
        m.put("department", code);
        m.put("departmentName", dept.getName());
        m.put("averageAttendance", 0.0);
        m.put("threshold", threshold);
        m.put("totalRecords", 0L);
        m.put("presentCount", 0L);
        m.put("atRiskCount", 0L);
        return m;
    }

    private long countAtRiskForDept(String code, double threshold) {
        var deptOpt = departmentRepo.findByCode(code);
        if (deptOpt.isEmpty()) return 0;
        long atRisk = 0;
        for (Object[] row : recordRepo.statsPerStudentByDepartment(deptOpt.get().getId())) {
            long total = ((Number) row[3]).longValue();
            long present = row[4] != null ? ((Number) row[4]).longValue() : 0;
            double pct = total > 0 ? (double) present / total * 100 : 0;
            if (pct < threshold) atRisk++;
        }
        return atRisk;
    }

    private double getThreshold() {
        return policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .map(p -> { try { return Double.parseDouble(p.getPolicyValue()); } catch (Exception e) { return 75.0; } }).orElse(75.0);
    }
}
