package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentSemesterGpaRepository extends JpaRepository<StudentSemesterGpa, UUID> {

    Optional<StudentSemesterGpa> findByStudentIdAndAcademicTermId(UUID studentId, UUID academicTermId);

    @Query("SELECT g FROM StudentSemesterGpa g " +
           "JOIN FETCH g.academicTerm t " +
           "WHERE g.student.id = :studentId " +
           "ORDER BY t.startDate ASC")
    List<StudentSemesterGpa> findByStudentIdOrderByTerm(@Param("studentId") UUID studentId);

    @Query("SELECT g FROM StudentSemesterGpa g " +
           "JOIN FETCH g.student s " +
           "JOIN FETCH s.department d " +
           "WHERE g.academicTerm.id = :termId " +
           "AND (g.cgpa < :threshold OR g.failedCourses > 0 OR g.standing = 'CRITICAL_RISK' OR g.standing = 'ACADEMIC_PROBATION') " +
           "ORDER BY g.cgpa ASC")
    List<StudentSemesterGpa> findAtRiskStudentsInTerm(
            @Param("termId") UUID termId,
            @Param("threshold") Double threshold
    );

    @Query("SELECT g FROM StudentSemesterGpa g " +
           "JOIN FETCH g.student s " +
           "JOIN FETCH s.department d " +
           "WHERE (g.cgpa < :threshold OR g.failedCourses > 0 OR g.standing = 'CRITICAL_RISK' OR g.standing = 'ACADEMIC_PROBATION') " +
           "ORDER BY g.cgpa ASC")
    List<StudentSemesterGpa> findAllAtRiskStudents(@Param("threshold") Double threshold);
}
