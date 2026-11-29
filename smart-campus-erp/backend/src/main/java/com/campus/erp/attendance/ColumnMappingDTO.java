package com.campus.erp.attendance;

public record ColumnMappingDTO(
    Integer enrollmentNoColumn,
    Integer studentNameColumn,
    Integer courseCodeColumn,
    Integer sectionNameColumn,
    Integer dateColumn,
    Integer statusColumn
) {}
