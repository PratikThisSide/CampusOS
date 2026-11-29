package com.campus.erp.ai.tool;

import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceSession;
import com.campus.erp.attendance.AttendanceSessionRepository;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetRecentAttendanceSessionsTool implements Tool {

    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRecordRepository recordRepo;
    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;

    public GetRecentAttendanceSessionsTool(AttendanceSessionRepository sessionRepo, AttendanceRecordRepository recordRepo,
                                           UserRepository userRepository, FacultyRepository facultyRepository) {
        this.sessionRepo = sessionRepo;
        this.recordRepo = recordRepo;
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
    }

    @Override public String getName() { return "getRecentAttendanceSessions"; }
    @Override public String getDescription() {
        return "Returns recent attendance sessions within the caller's authorized scope. Input: {\"limit\":5} optional (1-10, default 5, max 10). FACULTY sees own sessions, HOD sees own department, ADMIN/PRINCIPAL sees all. STUDENT not allowed.";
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
            if (!input.get("limit").isNumber() || !input.get("limit").canConvertToInt()) return "limit must be integer 1-10";
            int l = input.get("limit").asInt();
            if (l < 1 || l > 10) return "limit must be between 1 and 10";
        }
        if (input.has("sql") || input.has("query") || input.has("SELECT") || input.has("DROP") || input.has("table")) return "Invalid input.";
        if (input.size() > 1) return "Too many fields.";
        return null;
    }

    @Override
    public ToolResult execute(ToolContext ctx, JsonNode input) {
        String v = validateInput(input);
        if (v != null) return ToolResult.invalidInput(v);
        if (!isAuthorized(ctx, input)) return ToolResult.unauthorized("You are not authorized to view recent sessions.");

        int limit = 5;
        if (input != null && input.has("limit") && input.get("limit").isNumber()) limit = input.get("limit").asInt();

        var user = userRepository.findByUsername(ctx.principal().getUsername()).orElse(null);
        if (user == null) return ToolResult.unauthorized("User not found.");
        String role = user.getRole().name();
        List<AttendanceSession> sessions;
        PageRequest pr = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "sessionDate", "createdAt"));

        if ("FACULTY".equals(role)) {
            sessions = sessionRepo.findTopByFaculty(user.getFacultyId(), pr);
        } else if ("HOD".equals(role)) {
            var fac = facultyRepository.findById(user.getFacultyId()).orElse(null);
            if (fac == null || fac.getDepartment() == null) return ToolResult.error("Department not found.");
            sessions = sessionRepo.findTopByDepartment(fac.getDepartment().getId(), pr);
        } else {
            // ADMIN/PRINCIPAL
            sessions = sessionRepo.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "sessionDate", "createdAt"))).getContent();
        }

        List<Map<String, Object>> out = new ArrayList<>();
        for (AttendanceSession s : sessions) {
            long total = recordRepo.countBySessionId(s.getId());
            long present = recordRepo.countBySessionIdAndStatus(s.getId(), com.campus.erp.attendance.AttendanceStatus.PRESENT);
            long absent = recordRepo.countBySessionIdAndStatus(s.getId(), com.campus.erp.attendance.AttendanceStatus.ABSENT);
            var m = new LinkedHashMap<String, Object>();
            m.put("sessionId", s.getId().toString());
            m.put("course", s.getCourse().getCode() + " - " + s.getCourse().getName());
            m.put("section", s.getSection().getSectionName());
            m.put("date", s.getSessionDate().toString());
            m.put("faculty", s.getFaculty().getFirstName() + " " + s.getFaculty().getLastName());
            m.put("total", total);
            m.put("present", present);
            m.put("absent", absent);
            m.put("status", s.getStatus().name());
            out.add(m);
        }

        var data = new LinkedHashMap<String, Object>();
        data.put("count", out.size());
        data.put("sessions", out);
        return ToolResult.success(data);
    }
}
