package com.campus.erp.academic.assessment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentAssessmentMarkRepository extends JpaRepository<StudentAssessmentMark, UUID> {

    List<StudentAssessmentMark> findByComponentId(UUID componentId);

    List<StudentAssessmentMark> findByStudentIdAndCourseId(UUID studentId, UUID courseId);

    List<StudentAssessmentMark> findByCourseIdAndAcademicTermId(UUID courseId, UUID academicTermId);

    Optional<StudentAssessmentMark> findByComponentIdAndStudentId(UUID componentId, UUID studentId);

    @Query("SELECT m FROM StudentAssessmentMark m " +
           "JOIN FETCH m.component c " +
           "JOIN FETCH m.student s " +
           "WHERE c.id = :componentId")
    List<StudentAssessmentMark> findByComponentIdWithDetails(@Param("componentId") UUID componentId);

    @Query("SELECT m FROM StudentAssessmentMark m " +
           "JOIN FETCH m.component c " +
           "WHERE m.student.id = :studentId AND m.course.id = :courseId AND m.academicTerm.id = :termId")
    List<StudentAssessmentMark> findByStudentAndCourseAndTerm(
            @Param("studentId") UUID studentId,
            @Param("courseId") UUID courseId,
            @Param("termId") UUID termId
    );
}
