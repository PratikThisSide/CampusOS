package com.campus.erp.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InstitutionalPolicyRepository extends JpaRepository<InstitutionalPolicy, UUID> {

    Optional<InstitutionalPolicy> findByPolicyKey(String policyKey);
}
