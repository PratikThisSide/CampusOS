package com.campus.erp.academic.assessment;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record BulkMarksEntryRequest(
        @NotNull UUID componentId,
        @NotNull UUID courseId,
        @NotNull UUID academicTermId,
        UUID sectionId,
        Boolean submitForReview, // if true, marks status becomes SUBMITTED; otherwise DRAFT
        List<MarkRow> rows
) {
    public record MarkRow(
            @NotNull UUID studentId,
            Double marksObtained,
            Double maxMarks,
            String remarks
    ) {}
}
