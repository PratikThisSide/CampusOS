package com.campus.erp.section;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SectionRepository extends JpaRepository<Section, UUID> {

    List<Section> findByCourseId(UUID courseId);

    List<Section> findByCourseIdAndAcademicTermId(UUID courseId, UUID academicTermId);

    Optional<Section> findByCourseIdAndSectionNameAndAcademicTermId(UUID courseId, String sectionName, UUID academicTermId);

    List<Section> findByFacultyId(UUID facultyId);

    @Query("SELECT s FROM Section s WHERE s.faculty.id = :facultyId AND s.course.department.id = :departmentId")
    List<Section> findByFacultyAndDepartment(@Param("facultyId") UUID facultyId, @Param("departmentId") UUID departmentId);

    boolean existsByCourseIdAndSectionNameAndAcademicTermId(UUID courseId, String sectionName, UUID academicTermId);

    @Query("SELECT s FROM Section s JOIN s.course c WHERE c.code = :courseCode AND LOWER(s.sectionName) = LOWER(:sectionName)")
    Optional<Section> findByCourseCodeAndSectionNameIgnoreCase(@Param("courseCode") String courseCode, @Param("sectionName") String sectionName);

    @Query("SELECT s FROM Section s WHERE (:courseId IS NULL OR s.course.id = :courseId) AND (:academicTermId IS NULL OR s.academicTermId = :academicTermId)")
    Page<Section> findAllFiltered(@Param("courseId") UUID courseId, @Param("academicTermId") UUID academicTermId, Pageable pageable);
}
