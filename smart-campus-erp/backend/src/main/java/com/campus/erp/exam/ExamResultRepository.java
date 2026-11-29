package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, UUID> {

    Optional<ExamResult> findByExamIdAndStudentId(UUID examId, UUID studentId);

    long countByExamId(UUID examId);

    @Query("SELECT r FROM ExamResult r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH r.exam e " +
           "WHERE r.exam.id = :examId " +
           "ORDER BY s.enrollmentNo ASC")
    List<ExamResult> findByExamIdWithStudent(@Param("examId") UUID examId);

    @Query("SELECT r FROM ExamResult r " +
           "JOIN FETCH r.exam e " +
           "JOIN FETCH e.course c " +
           "JOIN FETCH e.academicTerm t " +
           "WHERE r.student.id = :studentId " +
           "AND r.publishedAt IS NOT NULL " +
           "ORDER BY t.startDate DESC, c.code ASC")
    List<ExamResult> findPublishedResultsByStudentId(@Param("studentId") UUID studentId);

    @Query("SELECT r FROM ExamResult r " +
           "JOIN FETCH r.exam e " +
           "JOIN FETCH e.course c " +
           "WHERE r.student.id = :studentId " +
           "AND e.academicTerm.id = :termId " +
           "AND r.publishedAt IS NOT NULL " +
           "ORDER BY c.code ASC")
    List<ExamResult> findPublishedResultsByStudentAndTerm(@Param("studentId") UUID studentId, @Param("termId") UUID termId);

    @Query("SELECT r.grade AS grade, COUNT(r) AS count " +
           "FROM ExamResult r " +
           "WHERE r.exam.id = :examId " +
           "GROUP BY r.grade " +
           "ORDER BY r.grade ASC")
    List<Object[]> getGradeDistributionByExam(@Param("examId") UUID examId);

    @Query("SELECT r.grade AS grade, COUNT(r) AS count " +
           "FROM ExamResult r " +
           "WHERE r.exam.course.id = :courseId " +
           "AND r.publishedAt IS NOT NULL " +
           "GROUP BY r.grade " +
           "ORDER BY r.grade ASC")
    List<Object[]> getGradeDistributionByCourse(@Param("courseId") UUID courseId);

    @Query("SELECT " +
           "AVG(r.marksObtained), " +
           "MAX(r.marksObtained), " +
           "MIN(r.marksObtained), " +
           "COUNT(r), " +
           "SUM(CASE WHEN r.resultStatus = 'PASS' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN r.resultStatus = 'FAIL' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN r.resultStatus = 'ABSENT' THEN 1 ELSE 0 END) " +
           "FROM ExamResult r " +
           "WHERE r.exam.id = :examId")
    Object[] getExamAggregates(@Param("examId") UUID examId);

    @Query("SELECT " +
           "AVG(r.percentage), " +
           "COUNT(r), " +
           "SUM(CASE WHEN r.resultStatus = 'PASS' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN r.resultStatus = 'FAIL' THEN 1 ELSE 0 END) " +
           "FROM ExamResult r " +
           "WHERE r.exam.course.id = :courseId " +
           "AND r.publishedAt IS NOT NULL")
    Object[] getCourseAggregates(@Param("courseId") UUID courseId);
}
