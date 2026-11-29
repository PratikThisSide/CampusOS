package com.campus.erp.academic.intervention.policy;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "academic_intervention_escalation_policies", indexes = {
    @Index(name = "idx_policy_version", columnList = "policy_version", unique = true)
})
public class InterventionEscalationPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "policy_version", nullable = false, unique = true, length = 20)
    private String policyVersion;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = false;

    @Column(name = "ack_reminder_delay_hours", nullable = false)
    private int ackReminderDelayHours = 48;

    @Column(name = "overdue_threshold_days", nullable = false)
    private int overdueThresholdDays = 0;

    @Column(name = "escalation_delay_days", nullable = false)
    private int escalationDelayDays = 3;

    @Column(name = "critical_risk_immediate_escalation", nullable = false)
    private boolean criticalRiskImmediateEscalation = true;

    @Column(name = "max_reminder_frequency_hours", nullable = false)
    private int maxReminderFrequencyHours = 24;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public InterventionEscalationPolicy() {}

    public InterventionEscalationPolicy(String policyVersion, boolean isActive, int ackReminderDelayHours, int overdueThresholdDays, int escalationDelayDays, boolean criticalRiskImmediateEscalation, int maxReminderFrequencyHours) {
        this.policyVersion = policyVersion;
        this.isActive = isActive;
        this.ackReminderDelayHours = ackReminderDelayHours;
        this.overdueThresholdDays = overdueThresholdDays;
        this.escalationDelayDays = escalationDelayDays;
        this.criticalRiskImmediateEscalation = criticalRiskImmediateEscalation;
        this.maxReminderFrequencyHours = maxReminderFrequencyHours;
    }

    public UUID getId() { return id; }
    public String getPolicyVersion() { return policyVersion; }
    public boolean isActive() { return isActive; }
    public int getAckReminderDelayHours() { return ackReminderDelayHours; }
    public int getOverdueThresholdDays() { return overdueThresholdDays; }
    public int getEscalationDelayDays() { return escalationDelayDays; }
    public boolean isCriticalRiskImmediateEscalation() { return criticalRiskImmediateEscalation; }
    public int getMaxReminderFrequencyHours() { return maxReminderFrequencyHours; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setActive(boolean active) { isActive = active; }
    public void setAckReminderDelayHours(int ackReminderDelayHours) { this.ackReminderDelayHours = ackReminderDelayHours; }
    public void setOverdueThresholdDays(int overdueThresholdDays) { this.overdueThresholdDays = overdueThresholdDays; }
    public void setEscalationDelayDays(int escalationDelayDays) { this.escalationDelayDays = escalationDelayDays; }
    public void setCriticalRiskImmediateEscalation(boolean criticalRiskImmediateEscalation) { this.criticalRiskImmediateEscalation = criticalRiskImmediateEscalation; }
    public void setMaxReminderFrequencyHours(int maxReminderFrequencyHours) { this.maxReminderFrequencyHours = maxReminderFrequencyHours; }
}
