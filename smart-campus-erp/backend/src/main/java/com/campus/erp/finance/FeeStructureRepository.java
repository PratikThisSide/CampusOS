package com.campus.erp.finance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, UUID> {

    List<FeeStructure> findByAcademicTermIdAndActiveTrue(UUID academicTermId);

    List<FeeStructure> findByAcademicTermIdAndDepartmentIdAndActiveTrue(UUID academicTermId, UUID departmentId);

    @Query("SELECT fs FROM FeeStructure fs WHERE " +
           "(:termId IS NULL OR fs.academicTerm.id = :termId) AND " +
           "(:deptId IS NULL OR fs.department.id = :deptId) AND " +
           "(:feeType IS NULL OR fs.feeType = :feeType) AND " +
           "(:active IS NULL OR fs.active = :active) " +
           "ORDER BY fs.createdAt DESC")
    Page<FeeStructure> findFiltered(
        @Param("termId") UUID termId,
        @Param("deptId") UUID deptId,
        @Param("feeType") FeeType feeType,
        @Param("active") Boolean active,
        Pageable pageable
    );
}
