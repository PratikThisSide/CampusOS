package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamRegistrationRepository extends JpaRepository<ExamRegistration, UUID> {

    Optional<ExamRegistration> findByExamIdAndStudentId(UUID examId, UUID studentId);

    @Query("SELECT er FROM ExamRegistration er " +
           "JOIN FETCH er.student s " +
           "JOIN FETCH er.exam e " +
           "WHERE er.exam.id = :examId " +
           "ORDER BY s.enrollmentNo ASC")
    List<ExamRegistration> findByExamIdWithStudent(@Param("examId") UUID examId);

    @Query("SELECT er FROM ExamRegistration er " +
           "JOIN FETCH er.exam e " +
           "JOIN FETCH e.course c " +
           "LEFT JOIN FETCH e.classroom cr " +
           "WHERE er.student.id = :studentId " +
           "ORDER BY e.examDate ASC, e.startTime ASC")
    List<ExamRegistration> findByStudentIdWithExam(@Param("studentId") UUID studentId);

    long countByExamId(UUID examId);
}
