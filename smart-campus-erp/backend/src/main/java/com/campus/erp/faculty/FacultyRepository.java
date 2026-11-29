package com.campus.erp.faculty;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FacultyRepository extends JpaRepository<Faculty, UUID> {

    Optional<Faculty> findByEmployeeId(String employeeId);
    boolean existsByEmployeeId(String employeeId);
    boolean existsByEmail(String email);

    @Query("SELECT new com.campus.erp.faculty.FacultyListProjection(" +
           "f.id, f.employeeId, f.firstName, f.lastName, f.email, " +
           "f.phone, d.name, f.designation, f.teachingHours, " +
           "f.coursesCount, f.workload, CAST(f.status AS string)) " +
           "FROM Faculty f JOIN f.department d WHERE " +
           "(:search IS NULL OR LOWER(f.firstName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(f.lastName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(f.employeeId) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) AND " +
           "(:departmentId IS NULL OR f.department.id = :departmentId) AND " +
           "(:status IS NULL OR CAST(f.status AS string) = :status)")
    Page<FacultyListProjection> findAllFiltered(
        @Param("search") String search,
        @Param("departmentId") UUID departmentId,
        @Param("status") String status,
        Pageable pageable
    );

    long countByDepartmentId(UUID departmentId);

    @Query("SELECT f.department.id, COUNT(f) FROM Faculty f GROUP BY f.department.id")
    java.util.List<Object[]> countByDepartment();
}
