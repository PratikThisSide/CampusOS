package com.campus.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LateFeePolicyRepository extends JpaRepository<LateFeePolicy, UUID> {
    List<LateFeePolicy> findByActiveTrue();
    Optional<LateFeePolicy> findFirstByActiveTrueOrderByCreatedAtAsc();
}
