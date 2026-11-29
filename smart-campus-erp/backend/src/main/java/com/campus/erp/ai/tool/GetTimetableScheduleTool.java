package com.campus.erp.ai.tool;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.campus.erp.timetable.TimetableEntry;
import com.campus.erp.timetable.TimetableEntryRepository;
import com.campus.erp.timetable.TimetableEntryStatus;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetTimetableScheduleTool implements Tool {

    private final TimetableEntryRepository entryRepository;
    private final SectionRepository sectionRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final AcademicTermRepository termRepository;

    public GetTimetableScheduleTool(
            TimetableEntryRepository entryRepository,
            SectionRepository sectionRepository,
            FacultyRepository facultyRepository,
            StudentRepository studentRepository,
            UserRepository userRepository,
            AcademicTermRepository termRepository
    ) {
        this.entryRepository = entryRepository;
        this.sectionRepository = sectionRepository;
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.termRepository = termRepository;
    }

    @Override
    public String getName() {
        return "getTimetableSchedule";
    }

    @Override
    public String getDescription() {
        return "Retrieves the academic timetable schedule for a section, student, or faculty member. Input: {\"sectionName\":\"5A\", \"dayOfWeek\":\"MONDAY\"} or {\"facultyName\":\"Dr. Rajesh Kumar\"}.";
    }

    @Override
    public String getInputSchema() {
        return "{\"sectionName\":\"5A\", \"dayOfWeek\":\"MONDAY\"}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input != null && input.has("sql")) {
            return "Invalid input fields.";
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
            return ToolResult.unauthorized("Authentication required to view timetable schedule.");
        }

        User user = userRepository.findByUsername(context.principal().getUsername()).orElse(null);
        if (user == null) {
            return ToolResult.unauthorized("User not found.");
        }

        AcademicTerm term = termRepository.findByActive(true).stream().findFirst().orElse(null);
        UUID termId = term != null ? term.getId() : null;

        String requestedDay = (input != null && input.has("dayOfWeek")) ?
                input.get("dayOfWeek").asText("").trim().toUpperCase() : null;

        List<TimetableEntry> entries = new ArrayList<>();
        String scopeTitle = "Timetable Schedule";

        if (input != null && input.has("facultyName")) {
            String fName = input.get("facultyName").asText("").trim();
            Faculty faculty = facultyRepository.findAll().stream()
                    .filter(f -> (f.getFirstName() + " " + f.getLastName()).toLowerCase().contains(fName.toLowerCase()) ||
                                 fName.toLowerCase().contains(f.getLastName().toLowerCase()))
                    .findFirst().orElse(null);
            if (faculty != null) {
                scopeTitle = "Faculty " + faculty.getFirstName() + " " + faculty.getLastName() + " Schedule";
                entries = entryRepository.findByFacultyAndTermWithDetails(faculty.getId(), termId, TimetableEntryStatus.ACTIVE);
            }
        } else if (input != null && input.has("sectionName")) {
            String sName = input.get("sectionName").asText("").trim();
            Section section = sectionRepository.findAll().stream()
                    .filter(s -> s.getSectionName().equalsIgnoreCase(sName))
                    .findFirst().orElse(null);
            if (section != null) {
                scopeTitle = "Section " + section.getSectionName() + " Timetable";
                entries = entryRepository.findBySectionAndTermWithDetails(section.getId(), termId, TimetableEntryStatus.ACTIVE);
            }
        } else if ("STUDENT".equals(user.getRole().name()) && user.getStudentId() != null) {
            Student student = studentRepository.findById(user.getStudentId()).orElse(null);
            if (student != null && student.getSection() != null) {
                Section section = sectionRepository.findAll().stream()
                        .filter(s -> s.getSectionName().equalsIgnoreCase(student.getSection()))
                        .findFirst().orElse(null);
                if (section != null) {
                    scopeTitle = "My Section (" + section.getSectionName() + ") Timetable";
                    entries = entryRepository.findBySectionAndTermWithDetails(section.getId(), termId, TimetableEntryStatus.ACTIVE);
                }
            }
        } else if ("FACULTY".equals(user.getRole().name()) && user.getFacultyId() != null) {
            entries = entryRepository.findByFacultyAndTermWithDetails(user.getFacultyId(), termId, TimetableEntryStatus.ACTIVE);
            scopeTitle = "My Faculty Teaching Schedule";
        } else {
            // Default first active section
            Section firstSection = sectionRepository.findAll().stream().findFirst().orElse(null);
            if (firstSection != null) {
                scopeTitle = "Section " + firstSection.getSectionName() + " Timetable";
                entries = entryRepository.findBySectionAndTermWithDetails(firstSection.getId(), termId, TimetableEntryStatus.ACTIVE);
            }
        }

        if (requestedDay != null && !requestedDay.isBlank()) {
            entries = entries.stream()
                    .filter(e -> e.getTimeSlot() != null && e.getTimeSlot().getDayOfWeek().name().equalsIgnoreCase(requestedDay))
                    .toList();
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", scopeTitle);
        data.put("term", term != null ? term.getTermName() : "Current Term");
        data.put("totalClasses", entries.size());

        List<Map<String, Object>> scheduleList = new ArrayList<>();
        for (TimetableEntry e : entries) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("dayOfWeek", e.getTimeSlot().getDayOfWeek().name());
            item.put("time", e.getTimeSlot().getSlotLabel());
            item.put("courseCode", e.getCourse().getCode());
            item.put("courseName", e.getCourse().getName());
            item.put("faculty", e.getFaculty().getFirstName() + " " + e.getFaculty().getLastName());
            item.put("classroom", e.getClassroom().getRoomNumber() + " (" + e.getClassroom().getBuilding() + ")");
            item.put("section", e.getSection().getSectionName());
            scheduleList.add(item);
        }
        data.put("schedule", scheduleList);

        return ToolResult.success(data);
    }
}
