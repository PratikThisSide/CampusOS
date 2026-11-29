package com.campus.erp.attendance;

import com.campus.erp.student.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Collection;
import java.util.UUID;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {

    Optional<AttendanceRecord> findBySessionIdAndStudentId(UUID sessionId, UUID studentId);

    List<AttendanceRecord> findBySessionId(UUID sessionId);

    boolean existsBySessionIdAndStudentId(UUID sessionId, UUID studentId);

    @Query("SELECT new com.campus.erp.attendance.AttendanceRecordProjection(" +
           "r.id, s.id, st.id, st.enrollmentNo, CONCAT(st.firstName, ' ', st.lastName), CAST(r.status AS string), r.notes, " +
           "u.username, r.createdAt) " +
           "FROM AttendanceRecord r " +
           "JOIN r.session s " +
           "JOIN r.student st " +
           "LEFT JOIN r.markedBy u " +
           "WHERE s.id = :sessionId " +
           "ORDER BY st.lastName, st.firstName")
    Page<AttendanceRecordProjection> findBySessionIdProjected(@Param("sessionId") UUID sessionId, Pageable pageable);

    @Query("SELECT new com.campus.erp.attendance.AttendanceRecordProjection(" +
           "r.id, s.id, st.id, st.enrollmentNo, CONCAT(st.firstName, ' ', st.lastName), CAST(r.status AS string), r.notes, " +
           "u.username, r.createdAt) " +
           "FROM AttendanceRecord r " +
           "JOIN r.session s " +
           "JOIN r.student st " +
           "LEFT JOIN r.markedBy u " +
           "WHERE st.id = :studentId " +
           "ORDER BY s.sessionDate DESC")
    Page<AttendanceRecordProjection> findByStudentIdProjected(@Param("studentId") UUID studentId, Pageable pageable);

    @Query("SELECT new com.campus.erp.attendance.AttendanceRecordProjection(" +
           "r.id, s.id, st.id, st.enrollmentNo, CONCAT(st.firstName, ' ', st.lastName), CAST(r.status AS string), r.notes, " +
           "u.username, r.createdAt) " +
           "FROM AttendanceRecord r " +
           "JOIN r.session s " +
           "JOIN r.student st " +
           "LEFT JOIN r.markedBy u " +
           "WHERE st.id = :studentId AND s.course.id IN :courseIds " +
           "ORDER BY s.sessionDate DESC")
    Page<AttendanceRecordProjection> findByStudentIdAndCourseIdsProjected(
            @Param("studentId") UUID studentId,
            @Param("courseIds") Collection<UUID> courseIds,
            Pageable pageable);

    long countBySessionIdAndStatus(UUID sessionId, AttendanceStatus status);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r WHERE r.student.id = :studentId GROUP BY r.status")
    List<Object[]> countByStatusForStudent(@Param("studentId") UUID studentId);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r WHERE r.student.id = :studentId AND r.session.course.id = :courseId GROUP BY r.status")
    List<Object[]> countByStudentAndCourse(@Param("studentId") UUID studentId, @Param("courseId") UUID courseId);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r " +
           "WHERE r.student.id = :studentId " +
           "AND r.session.academicTerm.id = :termId " +
           "GROUP BY r.status")
    List<Object[]> countByStudentAndTerm(@Param("studentId") UUID studentId, @Param("termId") UUID termId);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r " +
           "WHERE r.student.id = :studentId AND r.session.academicTerm.id = :termId " +
           "AND r.session.course.id IN :courseIds GROUP BY r.status")
    List<Object[]> countByStudentAndTermAndCourseIds(
            @Param("studentId") UUID studentId,
            @Param("termId") UUID termId,
            @Param("courseIds") Collection<UUID> courseIds);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r " +
           "WHERE r.session.section.id = :sectionId " +
           "AND r.session.academicTerm.id = :termId " +
           "GROUP BY r.status")
    List<Object[]> countBySectionAndTerm(@Param("sectionId") UUID sectionId, @Param("termId") UUID termId);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r " +
           "JOIN r.session s " +
           "JOIN s.section sec " +
           "WHERE sec.course.department.id = :departmentId " +
           "AND (:termId IS NULL OR s.academicTerm.id = :termId) " +
           "GROUP BY r.status")
    List<Object[]> countByDepartment(@Param("departmentId") UUID departmentId, @Param("termId") UUID termId);

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r " +
           "WHERE r.session.academicTerm.id = :termId " +
           "GROUP BY r.status")
    List<Object[]> countByTerm(@Param("termId") UUID termId);

    @Query("SELECT COUNT(DISTINCT r.student.id) FROM AttendanceRecord r " +
           "WHERE r.session.section.id = :sectionId " +
           "AND r.session.academicTerm.id = :termId")
    long countDistinctStudentsInSection(@Param("sectionId") UUID sectionId, @Param("termId") UUID termId);

    @Query("SELECT COUNT(r) FROM AttendanceRecord r " +
           "WHERE r.session.id = :sessionId")
    long countBySessionId(@Param("sessionId") UUID sessionId);

    @Query("SELECT r.student.id FROM AttendanceRecord r " +
           "WHERE r.session.id = :sessionId")
    List<UUID> findStudentIdsBySessionId(@Param("sessionId") UUID sessionId);

    // ---- Dashboard queries ----

    @Query("SELECT r.status, COUNT(r) FROM AttendanceRecord r GROUP BY r.status")
    List<Object[]> countByStatusGlobal();

    @Query("SELECT r.student.id, CONCAT(r.student.firstName, ' ', r.student.lastName), r.student.enrollmentNo, COUNT(r), " +
           "SUM(CASE WHEN r.status = com.campus.erp.attendance.AttendanceStatus.PRESENT THEN 1 ELSE 0 END) " +
           "FROM AttendanceRecord r GROUP BY r.student.id, r.student.firstName, r.student.lastName, r.student.enrollmentNo")
    List<Object[]> statsPerStudent();

    @Query("SELECT d.code, d.name, COUNT(r), " +
           "SUM(CASE WHEN r.status = com.campus.erp.attendance.AttendanceStatus.PRESENT THEN 1 ELSE 0 END) " +
           "FROM AttendanceRecord r JOIN r.student s JOIN s.department d " +
           "GROUP BY d.code, d.name ORDER BY d.code")
    List<Object[]> statsPerDepartment();

    @Query("SELECT FUNCTION('TO_CHAR', s.sessionDate, 'YYYY-MM'), COUNT(r), " +
           "SUM(CASE WHEN r.status = com.campus.erp.attendance.AttendanceStatus.PRESENT THEN 1 ELSE 0 END) " +
           "FROM AttendanceRecord r JOIN r.session s " +
           "GROUP BY FUNCTION('TO_CHAR', s.sessionDate, 'YYYY-MM') " +
           "ORDER BY FUNCTION('TO_CHAR', s.sessionDate, 'YYYY-MM')")
    List<Object[]> monthlyTrendRaw();

    // ---- Scoped dashboard queries for AI tools ----

    @Query("SELECT r.student.id, CONCAT(r.student.firstName, ' ', r.student.lastName), r.student.enrollmentNo, COUNT(r), " +
           "SUM(CASE WHEN r.status = com.campus.erp.attendance.AttendanceStatus.PRESENT THEN 1 ELSE 0 END) " +
           "FROM AttendanceRecord r WHERE r.student.department.id = :deptId " +
           "GROUP BY r.student.id, r.student.firstName, r.student.lastName, r.student.enrollmentNo")
    List<Object[]> statsPerStudentByDepartment(@Param("deptId") UUID deptId);

    @Query("SELECT r.student.id, CONCAT(r.student.firstName, ' ', r.student.lastName), r.student.enrollmentNo, COUNT(r), " +
           "SUM(CASE WHEN r.status = com.campus.erp.attendance.AttendanceStatus.PRESENT THEN 1 ELSE 0 END) " +
           "FROM AttendanceRecord r WHERE r.session.faculty.id = :facultyId " +
           "GROUP BY r.student.id, r.student.firstName, r.student.lastName, r.student.enrollmentNo")
    List<Object[]> statsPerStudentByFaculty(@Param("facultyId") UUID facultyId);
}
