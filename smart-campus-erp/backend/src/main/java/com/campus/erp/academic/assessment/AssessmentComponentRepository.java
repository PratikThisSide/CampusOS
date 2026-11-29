package com.campus.erp.academic.assessment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentComponentRepository extends JpaRepository<AssessmentComponent, UUID> {

    List<AssessmentComponent> findBySchemeIdOrderByDisplayOrderAsc(UUID schemeId);

    Optional<AssessmentComponent> findBySchemeIdAndName(UUID schemeId, String name);
}
