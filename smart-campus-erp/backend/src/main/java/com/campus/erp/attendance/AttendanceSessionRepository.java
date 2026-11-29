package com.campus.erp.attendance;

import com.campus.erp.section.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, UUID> {

    @Query("SELECT new com.campus.erp.attendance.AttendanceSessionListProjection(" +
           "s.id, c.id, c.code, c.name, sec.id, sec.sectionName, f.id, " +
           "CONCAT(f.firstName, ' ', f.lastName), " +
           "at.id, at.termName, s.sessionDate, s.startTime, s.endTime, s.topic, CAST(s.status AS string), " +
           "s.createdAt) " +
           "FROM AttendanceSession s " +
           "JOIN s.course c " +
           "JOIN s.section sec " +
           "JOIN s.faculty f " +
           "JOIN s.academicTerm at " +
           "WHERE (:enforceCourseScope = false OR c.id IN :accessibleCourseIds) " +
           "AND (:courseId IS NULL OR c.id = :courseId) " +
           "AND (:sectionId IS NULL OR sec.id = :sectionId) " +
           "AND (:facultyId IS NULL OR f.id = :facultyId) " +
           "AND (:termId IS NULL OR at.id = :termId) " +
           "AND (:dateFrom IS NULL OR s.sessionDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR s.sessionDate <= :dateTo) " +
           "AND (:status IS NULL OR s.status = :status) " +
           "ORDER BY s.sessionDate DESC, s.startTime DESC")
    Page<AttendanceSessionListProjection> findFiltered(
        @Param("enforceCourseScope") boolean enforceCourseScope,
        @Param("accessibleCourseIds") Collection<UUID> accessibleCourseIds,
        @Param("courseId") UUID courseId,
        @Param("sectionId") UUID sectionId,
        @Param("facultyId") UUID facultyId,
        @Param("termId") UUID termId,
        @Param("dateFrom") LocalDate dateFrom,
        @Param("dateTo") LocalDate dateTo,
        @Param("status") SessionStatus status,
        Pageable pageable);

    Optional<AttendanceSession> findBySectionIdAndAcademicTermIdAndSessionDateAndStartTime(
        UUID sectionId, UUID academicTermId, LocalDate sessionDate, java.time.LocalTime startTime);

    List<AttendanceSession> findBySectionIdAndSessionDate(UUID sectionId, LocalDate sessionDate);

    List<AttendanceSession> findByFacultyIdAndSessionDateBetween(UUID facultyId, LocalDate start, LocalDate end);

    long countByAcademicTermId(UUID academicTermId);

    long countBySectionIdAndAcademicTermId(UUID sectionId, UUID termId);

    @Query("SELECT COUNT(s) FROM AttendanceSession s " +
           "JOIN s.section sec " +
           "JOIN sec.course c " +
           "WHERE c.department.id = :departmentId " +
           "AND (:termId IS NULL OR s.academicTerm.id = :termId)")
    long countByDepartment(@Param("departmentId") UUID departmentId, @Param("termId") UUID termId);

    @Query("SELECT COUNT(s) FROM AttendanceSession s " +
           "WHERE s.academicTerm.id = :termId " +
           "AND s.status = 'COMPLETED'")
    long countCompletedByTerm(@Param("termId") UUID termId);

    @Query("SELECT s FROM AttendanceSession s JOIN s.course c WHERE c.department.id = :deptId ORDER BY s.sessionDate DESC")
    List<AttendanceSession> findTopByDepartment(@Param("deptId") UUID deptId, Pageable pageable);

    @Query("SELECT s FROM AttendanceSession s WHERE s.faculty.id = :facultyId ORDER BY s.sessionDate DESC")
    List<AttendanceSession> findTopByFaculty(@Param("facultyId") UUID facultyId, Pageable pageable);
}
