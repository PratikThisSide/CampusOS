package com.campus.erp.academic;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcademicTermRepository extends JpaRepository<AcademicTerm, UUID> {
    Optional<AcademicTerm> findByTermNameAndAcademicYear(String termName, String academicYear);

    List<AcademicTerm> findByActive(Boolean active);
}
