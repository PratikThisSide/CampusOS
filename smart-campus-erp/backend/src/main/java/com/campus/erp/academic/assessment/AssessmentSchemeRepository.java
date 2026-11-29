package com.campus.erp.academic.assessment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentSchemeRepository extends JpaRepository<AssessmentScheme, UUID> {

    List<AssessmentScheme> findByCourseId(UUID courseId);

    List<AssessmentScheme> findByAcademicTermId(UUID academicTermId);

    List<AssessmentScheme> findByCourseIdAndAcademicTermId(UUID courseId, UUID academicTermId);

    @Query("SELECT DISTINCT s FROM AssessmentScheme s LEFT JOIN FETCH s.components WHERE s.id = :id")
    Optional<AssessmentScheme> findByIdWithComponents(@Param("id") UUID id);

    @Query("SELECT DISTINCT s FROM AssessmentScheme s LEFT JOIN FETCH s.components " +
           "WHERE s.course.id = :courseId AND s.academicTerm.id = :termId AND s.status = 'ACTIVE' ORDER BY s.createdAt DESC")
    List<AssessmentScheme> findActiveSchemesByCourseAndTerm(@Param("courseId") UUID courseId, @Param("termId") UUID termId);

    default Optional<AssessmentScheme> findActiveSchemeByCourseAndTerm(UUID courseId, UUID termId) {
        List<AssessmentScheme> list = findActiveSchemesByCourseAndTerm(courseId, termId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
