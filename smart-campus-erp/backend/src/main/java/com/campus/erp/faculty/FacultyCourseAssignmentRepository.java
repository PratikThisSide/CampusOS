package com.campus.erp.faculty;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface FacultyCourseAssignmentRepository extends JpaRepository<FacultyCourseAssignment, UUID> {

    List<FacultyCourseAssignment> findByFacultyIdAndActiveTrue(UUID facultyId);

    List<FacultyCourseAssignment> findByFacultyId(UUID facultyId);

    List<FacultyCourseAssignment> findByCourseId(UUID courseId);

    List<FacultyCourseAssignment> findByCourseIdAndActiveTrue(UUID courseId);

    @Query("SELECT DISTINCT fca.section.id FROM FacultyCourseAssignment fca WHERE fca.faculty.id = :facultyId AND fca.active = true")
    Set<UUID> findActiveSectionIdsByFacultyId(@Param("facultyId") UUID facultyId);

    @Query("SELECT DISTINCT fca.course.id FROM FacultyCourseAssignment fca WHERE fca.faculty.id = :facultyId AND fca.active = true")
    Set<UUID> findActiveCourseIdsByFacultyId(@Param("facultyId") UUID facultyId);

    @Query("SELECT CASE WHEN COUNT(fca) > 0 THEN true ELSE false END FROM FacultyCourseAssignment fca " +
           "WHERE fca.faculty.id = :facultyId AND fca.course.id = :courseId AND fca.section.id = :sectionId AND fca.active = true")
    boolean isFacultyAssignedToCourseAndSection(@Param("facultyId") UUID facultyId, @Param("courseId") UUID courseId, @Param("sectionId") UUID sectionId);

    @Query("SELECT DISTINCT e.student.id FROM Enrollment e " +
           "WHERE e.course.id IN (SELECT fca.course.id FROM FacultyCourseAssignment fca WHERE fca.faculty.id = :facultyId AND fca.active = true)")
    Set<UUID> findAccessibleStudentIdsByFacultyId(@Param("facultyId") UUID facultyId);
}
