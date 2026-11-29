package com.campus.erp.academic;

import java.time.LocalDate;
import java.util.UUID;

public record AcademicTermDTO(
    UUID id, String termName, String academicYear, Integer semesterNumber,
    LocalDate startDate, LocalDate endDate, Boolean active
) {
    public static AcademicTermDTO from(AcademicTerm t) {
        return new AcademicTermDTO(
            t.getId(), t.getTermName(), t.getAcademicYear(), t.getSemesterNumber(),
            t.getStartDate(), t.getEndDate(), t.getActive()
        );
    }
}
