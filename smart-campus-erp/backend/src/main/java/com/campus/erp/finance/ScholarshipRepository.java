package com.campus.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScholarshipRepository extends JpaRepository<Scholarship, UUID> {
    List<Scholarship> findByStudentId(UUID studentId);
    List<Scholarship> findByStudentIdAndStatus(UUID studentId, String status);
    List<Scholarship> findByStatus(String status);
}
