package com.campus.erp.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByEnrollmentNo(String enrollmentNo);
    boolean existsByEnrollmentNo(String enrollmentNo);
    boolean existsByEmail(String email);

    @Query("SELECT new com.campus.erp.student.StudentListProjection(" +
           "s.id, s.enrollmentNo, s.firstName, s.lastName, s.email, " +
           "d.code, d.name, s.semester, s.section, " +
           "s.cumulativeGpa, s.attendancePercentage, CAST(s.status AS string)) " +
           "FROM Student s JOIN s.department d WHERE " +
           "(:enforceScope = false OR s.id IN :accessibleIds) AND " +
           "(:search IS NULL OR LOWER(s.firstName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(s.enrollmentNo) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) AND " +
           "(:departmentId IS NULL OR s.department.id = :departmentId) AND " +
           "(:semester IS NULL OR s.semester = :semester) AND " +
           "(:section IS NULL OR LOWER(s.section) = LOWER(CAST(:section AS string))) AND " +
           "(:status IS NULL OR CAST(s.status AS string) = :status)")
    Page<StudentListProjection> findAllFiltered(
        @Param("enforceScope") boolean enforceScope,
        @Param("accessibleIds") Collection<UUID> accessibleIds,
        @Param("search") String search,
        @Param("departmentId") UUID departmentId,
        @Param("semester") Integer semester,
        @Param("section") String section,
        @Param("status") String status,
        Pageable pageable
    );

    @Query("SELECT new com.campus.erp.student.StudentDetailProjection(" +
           "s.id, s.enrollmentNo, s.firstName, s.lastName, s.email, " +
           "s.phone, d.code, d.name, d.id, s.semester, s.section, " +
           "s.currentSemesterGpa, s.cumulativeGpa, s.attendancePercentage, " +
           "CAST(s.status AS string), s.createdAt, s.updatedAt) " +
           "FROM Student s JOIN s.department d WHERE s.id = :id")
    Optional<StudentDetailProjection> findDetailById(@Param("id") UUID id);

    @Query("SELECT s FROM Student s JOIN FETCH s.department d ORDER BY d.code, s.semester, s.section, s.enrollmentNo")
    List<Student> findAllWithDepartment();

    List<Student> findByDepartmentIdAndSemester(UUID departmentId, Integer semester);
    List<Student> findByDepartmentId(UUID departmentId);
    List<Student> findBySemester(Integer semester);

    long countByDepartmentId(UUID departmentId);
    long countBySemester(Integer semester);

    @Query("SELECT COUNT(s) FROM Student s WHERE CAST(s.status AS string) = :status")
    long countByStatusStr(@Param("status") String status);

    @Query("SELECT COALESCE(AVG(s.attendancePercentage), 0) FROM Student s WHERE CAST(s.status AS string) = 'ACTIVE'")
    Double averageAttendance();

    @Query("SELECT s.department.id, COUNT(s) FROM Student s GROUP BY s.department.id")
    List<Object[]> countByDepartment();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.attendancePercentage < :threshold AND CAST(s.status AS string) = 'ACTIVE'")
    long countByAttendanceBelow(@Param("threshold") Double threshold);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.id IN :ids")
    long countByIds(@Param("ids") Collection<UUID> ids);

    @Query("SELECT COALESCE(AVG(s.attendancePercentage), 0) FROM Student s WHERE s.id IN :ids AND CAST(s.status AS string) = 'ACTIVE'")
    Double averageAttendanceByIds(@Param("ids") Collection<UUID> ids);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.id IN :ids AND s.attendancePercentage < :threshold AND CAST(s.status AS string) = 'ACTIVE'")
    long countByAttendanceBelowAndIds(@Param("threshold") Double threshold, @Param("ids") Collection<UUID> ids);

    @Query("SELECT s.id FROM Student s WHERE s.department.id = :deptId")
    java.util.Set<UUID> findStudentIdsByDepartmentId(@Param("deptId") UUID deptId);
}
