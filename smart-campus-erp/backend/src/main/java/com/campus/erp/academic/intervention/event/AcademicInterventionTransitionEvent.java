package com.campus.erp.academic.intervention.event;

import com.campus.erp.academic.intervention.AcademicIntervention;
import com.campus.erp.academic.intervention.InterventionEvent;
import com.campus.erp.academic.intervention.InterventionStatus;

import java.time.Instant;

public class AcademicInterventionTransitionEvent {

    private final AcademicIntervention intervention;
    private final InterventionEvent event;
    private final String sourceAction;
    private final InterventionStatus fromStatus;
    private final InterventionStatus toStatus;
    private final Instant timestamp;

    public AcademicInterventionTransitionEvent(
            AcademicIntervention intervention,
            InterventionEvent event,
            String sourceAction,
            InterventionStatus fromStatus,
            InterventionStatus toStatus
    ) {
        this.intervention = intervention;
        this.event = event;
        this.sourceAction = sourceAction;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.timestamp = Instant.now();
    }

    public AcademicIntervention getIntervention() { return intervention; }
    public InterventionEvent getEvent() { return event; }
    public String getSourceAction() { return sourceAction; }
    public InterventionStatus getFromStatus() { return fromStatus; }
    public InterventionStatus getToStatus() { return toStatus; }
    public Instant getTimestamp() { return timestamp; }
}
