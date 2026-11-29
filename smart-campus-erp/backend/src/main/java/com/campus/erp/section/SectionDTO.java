package com.campus.erp.section;

import java.util.UUID;

public record SectionDTO(
    UUID id, String courseName, String sectionName, UUID facultyId, String facultyName,
    Integer maxCapacity, Integer currentEnrollment, UUID academicTermId
) {
    public static SectionDTO from(Section s) {
        return new SectionDTO(
            s.getId(),
            s.getCourse().getName(),
            s.getSectionName(),
            s.getFaculty() != null ? s.getFaculty().getId() : null,
            s.getFaculty() != null ? s.getFaculty().getFullName() : null,
            s.getMaxCapacity(),
            s.getCurrentEnrollment(),
            s.getAcademicTermId()
        );
    }
}
