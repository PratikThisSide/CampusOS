package com.campus.erp.academic.intervention.policy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InterventionEscalationPolicyService {

    private static final Logger log = LoggerFactory.getLogger(InterventionEscalationPolicyService.class);

    private final InterventionEscalationPolicyRepository policyRepository;

    private static final InterventionEscalationPolicy DEFAULT_FALLBACK_POLICY =
            new InterventionEscalationPolicy("v1.0-default", true, 48, 0, 3, true, 24);

    public InterventionEscalationPolicyService(InterventionEscalationPolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public InterventionEscalationPolicy getActivePolicy() {
        return policyRepository.findByIsActiveTrue().orElseGet(() -> {
            log.warn("No active InterventionEscalationPolicy found in database. Using fallback policy.");
            return DEFAULT_FALLBACK_POLICY;
        });
    }

    public List<InterventionEscalationPolicy> getAllPolicies() {
        return policyRepository.findAll();
    }

    @Transactional
    public InterventionEscalationPolicy activatePolicy(String policyVersion) {
        InterventionEscalationPolicy target = policyRepository.findByPolicyVersion(policyVersion)
                .orElseThrow(() -> new IllegalArgumentException("Escalation policy not found for version: " + policyVersion));

        List<InterventionEscalationPolicy> all = policyRepository.findAll();
        for (InterventionEscalationPolicy p : all) {
            p.setActive(p.getId().equals(target.getId()));
        }
        policyRepository.saveAll(all);
        log.info("Activated intervention escalation policy version [{}]", policyVersion);
        return target;
    }
}
