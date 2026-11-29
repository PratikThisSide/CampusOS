package com.campus.erp.ai.tool;

import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.faculty.FacultyRepository;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class GetCampusOverviewTool implements Tool {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final FacultyRepository facultyRepository;

    public GetCampusOverviewTool(StudentRepository studentRepository,
                                 DepartmentRepository departmentRepository,
                                 FacultyRepository facultyRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.facultyRepository = facultyRepository;
    }

    @Override
    public String getName() {
        return "getCampusOverview";
    }

    @Override
    public String getDescription() {
        return "Provides institutional metrics for MIT-ADT University CampusOS ERP: total enrolled students, faculty count, department distribution, average attendance, and academic status. Input: {}";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        long totalStudents = studentRepository.count();
        long totalFaculty = facultyRepository.count();
        long totalDepartments = departmentRepository.count();
        Double avgAttendance = studentRepository.averageAttendance();
        long atRiskStudents = studentRepository.countByAttendanceBelow(75.0);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("university", "MIT Art, Design and Technology University, Pune");
        data.put("platform", "CampusOS Smart Campus ERP");
        data.put("totalEnrolledStudents", totalStudents);
        data.put("totalFaculty", totalFaculty);
        data.put("totalDepartments", totalDepartments);
        data.put("campusAverageAttendance", avgAttendance != null ? Math.round(avgAttendance * 10.0) / 10.0 : 0.0);
        data.put("attendanceThreshold", 75.0);
        data.put("studentsBelowAttendanceThreshold", atRiskStudents);
        data.put("primaryFaculty", "School of Computing");
        data.put("featuredStudent", "Vaishanavee Ghadge (Enrollment: ADT23SOCB0001)");

        return ToolResult.success(data);
    }
}
