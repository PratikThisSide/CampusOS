package com.campus.erp.course;

import com.campus.erp.department.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    Optional<Course> findByCode(String code);
    boolean existsByCode(String code);
    List<Course> findBySemesterOffered(Integer semesterOffered);

    @Query("SELECT c FROM Course c WHERE " +
           "(:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR LOWER(c.code) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) AND " +
           "(:departmentId IS NULL OR c.department.id = :departmentId) AND " +
           "(:semester IS NULL OR c.semesterOffered = :semester)")
    Page<Course> findAllFiltered(String search, UUID departmentId, Integer semester, Pageable pageable);

    @Query("SELECT c.id FROM Course c WHERE c.department.id = :departmentId")
    Set<UUID> findIdsByDepartmentId(@Param("departmentId") UUID departmentId);
}
