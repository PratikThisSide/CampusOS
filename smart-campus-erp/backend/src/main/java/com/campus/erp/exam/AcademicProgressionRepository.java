package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AcademicProgressionRepository extends JpaRepository<AcademicProgression, UUID> {

    List<AcademicProgression> findByStudentId(UUID studentId);

    Optional<AcademicProgression> findByStudentIdAndAcademicTermId(UUID studentId, UUID academicTermId);

    @Query("SELECT p FROM AcademicProgression p JOIN FETCH p.academicTerm t " +
           "WHERE p.student.id = :studentId ORDER BY p.currentSemester DESC")
    List<AcademicProgression> findLatestByStudentId(@Param("studentId") UUID studentId);

    List<AcademicProgression> findByProgressionStatus(AcademicProgression.ProgressionStatus status);
}
