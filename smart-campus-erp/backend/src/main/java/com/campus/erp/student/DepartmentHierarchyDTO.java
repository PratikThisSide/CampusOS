package com.campus.erp.student;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DepartmentHierarchyDTO {
    private UUID departmentId;
    private String departmentName;
    private String departmentCode;
    private int totalStudents;
    private List<SemesterHierarchyDTO> semesters = new ArrayList<>();

    public DepartmentHierarchyDTO() {}

    public DepartmentHierarchyDTO(UUID departmentId, String departmentName, String departmentCode) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.departmentCode = departmentCode;
    }

    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public List<SemesterHierarchyDTO> getSemesters() { return semesters; }
    public void setSemesters(List<SemesterHierarchyDTO> semesters) { this.semesters = semesters; }

    public static class SemesterHierarchyDTO {
        private int semester;
        private int totalStudents;
        private List<SectionHierarchyDTO> sections = new ArrayList<>();

        public SemesterHierarchyDTO() {}
        public SemesterHierarchyDTO(int semester) { this.semester = semester; }

        public int getSemester() { return semester; }
        public void setSemester(int semester) { this.semester = semester; }

        public int getTotalStudents() { return totalStudents; }
        public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

        public List<SectionHierarchyDTO> getSections() { return sections; }
        public void setSections(List<SectionHierarchyDTO> sections) { this.sections = sections; }
    }

    public static class SectionHierarchyDTO {
        private String section;
        private int totalStudents;
        private List<StudentDTO> students = new ArrayList<>();

        public SectionHierarchyDTO() {}
        public SectionHierarchyDTO(String section) { this.section = section; }

        public String getSection() { return section; }
        public void setSection(String section) { this.section = section; }

        public int getTotalStudents() { return totalStudents; }
        public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

        public List<StudentDTO> getStudents() { return students; }
        public void setStudents(List<StudentDTO> students) { this.students = students; }
    }
}
