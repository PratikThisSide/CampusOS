package com.campus.erp.ai.tool;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.timetable.ClashDetectionSummaryDTO;
import com.campus.erp.timetable.TimetableAiResolutionService;
import com.campus.erp.timetable.TimetableConflictDetector;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DetectTimetableClashesTool implements Tool {

    private final TimetableConflictDetector conflictDetector;
    private final TimetableAiResolutionService aiResolutionService;
    private final AcademicTermRepository termRepository;
    private final UserRepository userRepository;

    public DetectTimetableClashesTool(
            TimetableConflictDetector conflictDetector,
            TimetableAiResolutionService aiResolutionService,
            AcademicTermRepository termRepository,
            UserRepository userRepository
    ) {
        this.conflictDetector = conflictDetector;
        this.aiResolutionService = aiResolutionService;
        this.termRepository = termRepository;
        this.userRepository = userRepository;
    }

    @Override
    public String getName() {
        return "detectTimetableClashes";
    }

    @Override
    public String getDescription() {
        return "Detects academic timetable conflicts (faculty clashes, classroom double-bookings, section overlaps, capacity overflow) and generates resolution proposals. Input: {}.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        if (context == null || context.principal() == null) return false;
        User user = userRepository.findByUsername(context.principal().getUsername()).orElse(null);
        if (user == null) return false;
        String role = user.getRole().name();
        return "ADMIN".equals(role) || "FACULTY".equals(role) || "HOD".equals(role) || "PRINCIPAL".equals(role);
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input != null && input.has("sql")) {
            return "Invalid input.";
        }
        return null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) {
            return ToolResult.invalidInput(validation);
        }
        if (!isAuthorized(context, input)) {
            return ToolResult.unauthorized("Only administrators and faculty can detect timetable conflicts.");
        }

        AcademicTerm term = termRepository.findByActive(true).stream().findFirst().orElse(null);
        UUID termId = term != null ? term.getId() : null;

        ClashDetectionSummaryDTO summary = conflictDetector.runFullAudit(termId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("termName", term != null ? term.getTermName() : "Current Term");
        data.put("totalEntriesAudited", summary.getTotalEntriesAudited());
        data.put("conflictsDetected", summary.getConflictsDetected());
        data.put("facultyClashes", summary.getFacultyClashes());
        data.put("roomClashes", summary.getRoomClashes());
        data.put("sectionClashes", summary.getSectionClashes());
        data.put("capacityViolations", summary.getCapacityViolations());

        List<Map<String, Object>> conflictList = new ArrayList<>();
        if (summary.getConflicts() != null) {
            for (var c : summary.getConflicts()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("conflictId", c.getId());
                item.put("type", c.getConflictType());
                item.put("severity", c.getSeverity());
                item.put("description", c.getDescription());

                // Fetch AI resolution suggestions
                try {
                    Map<String, Object> suggestions = aiResolutionService.generateResolutionOptions(c.getId());
                    item.put("resolutionOptions", suggestions.get("suggestions"));
                } catch (Exception ignored) {}

                conflictList.add(item);
            }
        }
        data.put("conflicts", conflictList);

        if (summary.getConflictsDetected() == 0) {
            data.put("statusMessage", "No timetable conflicts detected across " + summary.getTotalEntriesAudited() + " scheduled classes.");
        } else {
            data.put("statusMessage", summary.getConflictsDetected() + " timetable conflicts detected requiring attention.");
        }

        return ToolResult.success(data);
    }
}
