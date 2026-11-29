package com.campus.erp.academic.intervention;

import com.campus.erp.auth.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_intervention_events", indexes = {
    @Index(name = "idx_intervention_events_intervention", columnList = "intervention_id"),
    @Index(name = "idx_intervention_events_created_at", columnList = "created_at")
})
public class InterventionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intervention_id", nullable = false)
    private AcademicIntervention intervention;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(name = "actor_role", length = 30)
    private String actorRole;

    @Column(name = "actor_name", length = 100)
    private String actorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private InterventionStatus fromStatus;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private InterventionStatus toStatus;

    @NotNull
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 30)
    private NoteVisibility visibility = NoteVisibility.INTERNAL;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public InterventionEvent() {}

    public InterventionEvent(
            AcademicIntervention intervention,
            User actor,
            String actorRole,
            String actorName,
            InterventionStatus fromStatus,
            InterventionStatus toStatus,
            String action,
            String notes
    ) {
        this(intervention, actor, actorRole, actorName, fromStatus, toStatus, action, notes, NoteVisibility.INTERNAL);
    }

    public InterventionEvent(
            AcademicIntervention intervention,
            User actor,
            String actorRole,
            String actorName,
            InterventionStatus fromStatus,
            InterventionStatus toStatus,
            String action,
            String notes,
            NoteVisibility visibility
    ) {
        this.intervention = intervention;
        this.actor = actor;
        this.actorRole = actorRole;
        this.actorName = actorName;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.action = action;
        this.notes = notes;
        this.visibility = visibility != null ? visibility : NoteVisibility.INTERNAL;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AcademicIntervention getIntervention() { return intervention; }
    public void setIntervention(AcademicIntervention intervention) { this.intervention = intervention; }
    public User getActor() { return actor; }
    public void setActor(User actor) { this.actor = actor; }
    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }
    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }
    public InterventionStatus getFromStatus() { return fromStatus; }
    public void setFromStatus(InterventionStatus fromStatus) { this.fromStatus = fromStatus; }
    public InterventionStatus getToStatus() { return toStatus; }
    public void setToStatus(InterventionStatus toStatus) { this.toStatus = toStatus; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public NoteVisibility getVisibility() { return visibility; }
    public void setVisibility(NoteVisibility visibility) { this.visibility = visibility; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
