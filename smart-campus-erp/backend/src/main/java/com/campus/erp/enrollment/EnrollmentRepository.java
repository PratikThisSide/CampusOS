package com.campus.erp.enrollment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    List<Enrollment> findByStudentId(UUID studentId);

    List<Enrollment> findByStudentIdAndAcademicTermIdAndStatus(
            UUID studentId,
            UUID academicTermId,
            Enrollment.EnrollmentStatus status
    );

    List<Enrollment> findByCourseIdAndAcademicTermId(UUID courseId, UUID academicTermId);

    @Query("SELECT e.student.id FROM Enrollment e " +
           "WHERE e.course.id = :courseId " +
           "AND e.academicTerm.id = :termId " +
           "AND e.status = 'ENROLLED'")
    List<UUID> findStudentIdsByCourseAndTerm(@Param("courseId") UUID courseId, @Param("termId") UUID termId);

    @Query("SELECT e.student.id FROM Enrollment e " +
           "WHERE e.course.id = :courseId " +
           "AND e.academicTerm.id = :termId " +
           "AND e.status = 'ENROLLED'")
    long countEnrolledByCourseAndTerm(@Param("courseId") UUID courseId, @Param("termId") UUID termId);
}
