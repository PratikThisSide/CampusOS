package com.campus.erp.academic.intervention.service;

import com.campus.erp.academic.intervention.*;
import com.campus.erp.academic.intervention.dto.FacultyWorkloadDTO;
import com.campus.erp.academic.intervention.dto.InterventionAnalyticsDTO;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.faculty.Faculty;
import com.campus.erp.faculty.FacultyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class InterventionAnalyticsService {

    private final AcademicInterventionRepository interventionRepository;
    private final FacultyRepository facultyRepository;
    private final AcademicScopeService scopeService;

    private static final Set<InterventionStatus> TERMINAL_STATUSES = Set.of(
            InterventionStatus.RESOLVED,
            InterventionStatus.CANCELLED
    );

    public InterventionAnalyticsService(
            AcademicInterventionRepository interventionRepository,
            FacultyRepository facultyRepository,
            AcademicScopeService scopeService
    ) {
        this.interventionRepository = interventionRepository;
        this.facultyRepository = facultyRepository;
        this.scopeService = scopeService;
    }

    public InterventionAnalyticsDTO getAnalytics() {
        List<AcademicIntervention> all = interventionRepository.findAll();

        long total = all.size();
        long active = 0;
        long overdue = 0;
        long stalled = 0;
        long escalated = 0;
        long recurring = 0;
        long resolved = 0;

        double totalResolutionHours = 0.0;
        long resolvedWithTimeCount = 0;

        double totalScoreDelta = 0.0;
        long deltaCount = 0;

        Map<InterventionType, Long> byType = new EnumMap<>(InterventionType.class);
        Map<InterventionStatus, Long> byStatus = new EnumMap<>(InterventionStatus.class);
        Map<InterventionPriority, Long> byPriority = new EnumMap<>(InterventionPriority.class);
        Map<InterventionHealth, Long> byHealth = new EnumMap<>(InterventionHealth.class);
        Map<InterventionOutcome, Long> byOutcome = new EnumMap<>(InterventionOutcome.class);
        Map<String, Long> byDepartment = new HashMap<>();

        for (AcademicIntervention iv : all) {
            if (!iv.getStatus().isTerminal()) {
                active++;
            }
            if (iv.isOverdue()) {
                overdue++;
            }
            if (iv.getHealth() == InterventionHealth.STALLED) {
                stalled++;
            }
            if (iv.getStatus() == InterventionStatus.ESCALATED || iv.getHealth() == InterventionHealth.ESCALATED) {
                escalated++;
            }
            if (Boolean.TRUE.equals(iv.getIsRecurring())) {
                recurring++;
            }
            if (iv.getStatus() == InterventionStatus.RESOLVED) {
                resolved++;
                if (iv.getCreatedAt() != null && iv.getUpdatedAt() != null) {
                    long hours = Duration.between(iv.getCreatedAt(), iv.getUpdatedAt()).toHours();
                    totalResolutionHours += hours;
                    resolvedWithTimeCount++;
                }
            }

            if (iv.getScoreDelta() != null) {
                totalScoreDelta += iv.getScoreDelta();
                deltaCount++;
            }

            byType.merge(iv.getInterventionType(), 1L, Long::sum);
            byStatus.merge(iv.getStatus(), 1L, Long::sum);
            byPriority.merge(iv.getPriority(), 1L, Long::sum);
            byHealth.merge(iv.getHealth(), 1L, Long::sum);
            if (iv.getOutcome() != null) {
                byOutcome.merge(iv.getOutcome(), 1L, Long::sum);
            }

            if (iv.getStudent() != null && iv.getStudent().getDepartment() != null) {
                String deptName = iv.getStudent().getDepartment().getName();
                byDepartment.merge(deptName, 1L, Long::sum);
            }
        }

        double avgResolutionDays = resolvedWithTimeCount > 0
                ? Math.round((totalResolutionHours / resolvedWithTimeCount / 24.0) * 10.0) / 10.0
                : 0.0;

        // Average score improvement: negative scoreDelta means risk dropped, so improvement is -scoreDelta
        double avgScoreImprovement = deltaCount > 0
                ? Math.round((-totalScoreDelta / deltaCount) * 100.0) / 100.0
                : 0.0;

        double successRate = total > 0
                ? Math.round(((double) resolved / total) * 1000.0) / 10.0
                : 0.0;

        double recurrenceRate = total > 0
                ? Math.round(((double) recurring / total) * 1000.0) / 10.0
                : 0.0;

        return new InterventionAnalyticsDTO(
                total,
                active,
                overdue,
                stalled,
                escalated,
                recurring,
                resolved,
                avgResolutionDays,
                avgScoreImprovement,
                successRate,
                recurrenceRate,
                byType,
                byStatus,
                byPriority,
                byHealth,
                byOutcome,
                byDepartment
        );
    }

    public List<FacultyWorkloadDTO> getFacultyWorkloads() {
        List<Faculty> faculties = facultyRepository.findAll();
        List<AcademicIntervention> allInterventions = interventionRepository.findAll();

        Map<UUID, List<AcademicIntervention>> facultyInterventions = new HashMap<>();
        for (AcademicIntervention iv : allInterventions) {
            if (iv.getAssignedFaculty() != null) {
                facultyInterventions.computeIfAbsent(iv.getAssignedFaculty().getId(), k -> new ArrayList<>()).add(iv);
            }
        }

        List<FacultyWorkloadDTO> dtos = new ArrayList<>();
        for (Faculty f : faculties) {
            List<AcademicIntervention> ivs = facultyInterventions.getOrDefault(f.getId(), Collections.emptyList());

            long assigned = ivs.size();
            long active = 0;
            long overdue = 0;
            long critical = 0;
            long resolved = 0;
            double totalResolutionDays = 0.0;
            long resolvedCount = 0;

            for (AcademicIntervention iv : ivs) {
                if (!iv.getStatus().isTerminal()) {
                    active++;
                }
                if (iv.isOverdue()) {
                    overdue++;
                }
                if (iv.getPriority() == InterventionPriority.CRITICAL) {
                    critical++;
                }
                if (iv.getStatus() == InterventionStatus.RESOLVED) {
                    resolved++;
                    if (iv.getCreatedAt() != null && iv.getUpdatedAt() != null) {
                        double days = Duration.between(iv.getCreatedAt(), iv.getUpdatedAt()).toHours() / 24.0;
                        totalResolutionDays += days;
                        resolvedCount++;
                    }
                }
            }

            double avgDays = resolvedCount > 0 ? Math.round((totalResolutionDays / resolvedCount) * 10.0) / 10.0 : 0.0;
            String deptName = f.getDepartment() != null ? f.getDepartment().getName() : "Unassigned";

            dtos.add(new FacultyWorkloadDTO(
                    f.getId(),
                    f.getFirstName() + " " + f.getLastName(),
                    deptName,
                    assigned,
                    active,
                    overdue,
                    critical,
                    resolved,
                    avgDays
            ));
        }

        dtos.sort(Comparator.comparingLong(FacultyWorkloadDTO::activeCount).reversed());
        return dtos;
    }
}
