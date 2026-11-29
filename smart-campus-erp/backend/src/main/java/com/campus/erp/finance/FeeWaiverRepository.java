package com.campus.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeeWaiverRepository extends JpaRepository<FeeWaiver, UUID> {
    List<FeeWaiver> findByStudentId(UUID studentId);
    List<FeeWaiver> findByAssignmentId(UUID assignmentId);
}
