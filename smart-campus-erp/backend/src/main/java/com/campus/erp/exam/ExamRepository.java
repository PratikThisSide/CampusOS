package com.campus.erp.exam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExamRepository extends JpaRepository<Exam, UUID> {

    @Query("SELECT e FROM Exam e " +
           "LEFT JOIN FETCH e.academicTerm " +
           "LEFT JOIN FETCH e.course " +
           "LEFT JOIN FETCH e.section " +
           "LEFT JOIN FETCH e.classroom " +
           "WHERE e.id = :id")
    Optional<Exam> findByIdWithDetails(@Param("id") UUID id);

    @Query("SELECT e FROM Exam e " +
           "JOIN FETCH e.academicTerm t " +
           "JOIN FETCH e.course c " +
           "LEFT JOIN FETCH e.section s " +
           "LEFT JOIN FETCH e.classroom cr " +
           "WHERE (:termId IS NULL OR t.id = :termId) " +
           "AND (:courseId IS NULL OR c.id = :courseId) " +
           "AND (:status IS NULL OR e.status = :status) " +
           "AND (:examType IS NULL OR e.examType = :examType) " +
           "ORDER BY e.examDate ASC, e.startTime ASC")
    List<Exam> findExamsFiltered(
            @Param("termId") UUID termId,
            @Param("courseId") UUID courseId,
            @Param("status") ExamStatus status,
            @Param("examType") ExamType examType
    );

    @Query("SELECT e FROM Exam e " +
           "JOIN e.course c " +
           "WHERE (:search IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(c.code) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) " +
           "AND (:termId IS NULL OR e.academicTerm.id = :termId) " +
           "AND (:status IS NULL OR e.status = :status) " +
           "ORDER BY e.examDate DESC, e.startTime ASC")
    Page<Exam> searchExams(
            @Param("search") String search,
            @Param("termId") UUID termId,
            @Param("status") ExamStatus status,
            Pageable pageable
    );

    @Query("SELECT e FROM Exam e " +
           "WHERE e.classroom.id = :classroomId " +
           "AND e.examDate = :examDate " +
           "AND e.status <> 'CANCELLED' " +
           "AND (:excludeId IS NULL OR e.id <> :excludeId) " +
           "AND ((e.startTime < :endTime AND e.endTime > :startTime))")
    List<Exam> findConflictingRoomExams(
            @Param("classroomId") UUID classroomId,
            @Param("examDate") LocalDate examDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeId") UUID excludeId
    );

    @Query("SELECT e FROM Exam e " +
           "WHERE e.course.id = :courseId " +
           "AND e.academicTerm.id = :termId " +
           "AND (:examType IS NULL OR e.examType = :examType) " +
           "AND e.status <> 'CANCELLED' " +
           "AND (:excludeId IS NULL OR e.id <> :excludeId)")
    List<Exam> findDuplicateExams(
            @Param("courseId") UUID courseId,
            @Param("termId") UUID termId,
            @Param("examType") ExamType examType,
            @Param("excludeId") UUID excludeId
    );

    long countByStatus(ExamStatus status);
}
