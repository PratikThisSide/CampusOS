package com.campus.erp.academic.intervention;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterventionEventRepository extends JpaRepository<InterventionEvent, UUID> {

    List<InterventionEvent> findByInterventionIdOrderByCreatedAtAsc(UUID interventionId);

    List<InterventionEvent> findByInterventionIdAndVisibilityOrderByCreatedAtAsc(UUID interventionId, NoteVisibility visibility);
}
