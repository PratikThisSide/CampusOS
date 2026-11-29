package com.campus.erp.academic.assessment;

import java.util.UUID;

public record StudentAssessmentMarkDTO(
        UUID id,
        UUID componentId,
        String componentName,
        UUID studentId,
        String studentName,
        String enrollmentNo,
        UUID courseId,
        String courseCode,
        UUID academicTermId,
        Double marksObtained,
        Double maxMarks,
        Double percentage,
        StudentAssessmentMark.AssessmentMarkStatus status,
        String remarks
) {
    public static StudentAssessmentMarkDTO fromEntity(StudentAssessmentMark m) {
        return new StudentAssessmentMarkDTO(
                m.getId(),
                m.getComponent() != null ? m.getComponent().getId() : null,
                m.getComponent() != null ? m.getComponent().getName() : null,
                m.getStudent() != null ? m.getStudent().getId() : null,
                m.getStudent() != null ? m.getStudent().getFirstName() + " " + m.getStudent().getLastName() : null,
                m.getStudent() != null ? m.getStudent().getEnrollmentNo() : null,
                m.getCourse() != null ? m.getCourse().getId() : null,
                m.getCourse() != null ? m.getCourse().getCode() : null,
                m.getAcademicTerm() != null ? m.getAcademicTerm().getId() : null,
                m.getMarksObtained(),
                m.getMaxMarks(),
                m.getPercentage(),
                m.getStatus(),
                m.getRemarks()
        );
    }
}
