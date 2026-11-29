package com.campus.erp.academic.intervention.policy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InterventionEscalationPolicyRepository extends JpaRepository<InterventionEscalationPolicy, UUID> {

    Optional<InterventionEscalationPolicy> findByIsActiveTrue();

    Optional<InterventionEscalationPolicy> findByPolicyVersion(String policyVersion);
}
