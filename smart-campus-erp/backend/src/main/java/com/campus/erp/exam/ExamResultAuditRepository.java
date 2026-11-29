package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamResultAuditRepository extends JpaRepository<ExamResultAudit, UUID> {

    @Query("SELECT a FROM ExamResultAudit a " +
           "WHERE a.exam.id = :examId " +
           "ORDER BY a.createdAt DESC")
    List<ExamResultAudit> findByExamIdOrderByCreatedAtDesc(@Param("examId") UUID examId);

    @Query("SELECT a FROM ExamResultAudit a " +
           "WHERE a.student.id = :studentId " +
           "ORDER BY a.createdAt DESC")
    List<ExamResultAudit> findByStudentIdOrderByCreatedAtDesc(@Param("studentId") UUID studentId);
}
