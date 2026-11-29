package com.campus.erp.attendance;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttendanceDashboardService {

    private final AttendanceSessionRepository sessionRepo;
    private final AttendanceRecordRepository recordRepo;
    private final InstitutionalPolicyRepository policyRepo;

    public AttendanceDashboardService(AttendanceSessionRepository sessionRepo,
                                      AttendanceRecordRepository recordRepo,
                                      InstitutionalPolicyRepository policyRepo) {
        this.sessionRepo = sessionRepo;
        this.recordRepo = recordRepo;
        this.policyRepo = policyRepo;
    }

    public AttendanceDashboardDTO getStats() {
        long totalSessions = sessionRepo.count();
        long totalRecords = recordRepo.count();

        long present = 0, absent = 0, excused = 0;
        for (Object[] row : recordRepo.countByStatusGlobal()) {
            AttendanceStatus status = (AttendanceStatus) row[0];
            long count = ((Number) row[1]).longValue();
            switch (status) {
                case PRESENT -> present = count;
                case ABSENT -> absent = count;
                case EXCUSED -> excused = count;
            }
        }

        double averageAttendance = totalRecords > 0 ? (double) present / totalRecords * 100 : 0;

        double threshold = policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .map(p -> {
                try { return Double.parseDouble(p.getPolicyValue()); } catch (NumberFormatException e) { return 75.0; }
            })
            .orElse(75.0);

        long atRiskCount = 0;
        for (Object[] row : recordRepo.statsPerStudent()) {
            long total;
            long pres;
            if (row.length >= 5) {
                total = ((Number) row[3]).longValue();
                pres = row[4] != null ? ((Number) row[4]).longValue() : 0;
            } else if (row.length >= 3) {
                total = ((Number) row[1]).longValue();
                pres = row[2] != null ? ((Number) row[2]).longValue() : 0;
            } else {
                continue;
            }
            double pct = total > 0 ? (double) pres / total * 100 : 0;
            if (pct < threshold) atRiskCount++;
        }

        List<AttendanceDashboardDTO.DepartmentAttendanceDTO> deptBreakdown = recordRepo.statsPerDepartment().stream()
            .map(row -> {
                String code = (String) row[0];
                String name = (String) row[1];
                long tot = ((Number) row[2]).longValue();
                long pres = row[3] != null ? ((Number) row[3]).longValue() : 0;
                double avg = tot > 0 ? (double) pres / tot * 100 : 0;
                return new AttendanceDashboardDTO.DepartmentAttendanceDTO(code, name, Math.round(avg * 10) / 10.0, tot, pres);
            })
            .toList();

        List<AttendanceSessionDTO> recentSessions = sessionRepo.findAll(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "sessionDate", "createdAt"))
            ).getContent().stream()
            .map(s -> new AttendanceSessionDTO(
                s.getId(),
                s.getCourse().getId(),
                s.getCourse().getCode(),
                s.getCourse().getName(),
                s.getSection().getId(),
                s.getSection().getSectionName(),
                s.getFaculty().getId(),
                s.getFaculty().getFullName(),
                s.getAcademicTerm().getId(),
                s.getAcademicTerm().getTermName(),
                s.getSessionDate(),
                s.getStartTime(),
                s.getEndTime(),
                s.getTopic(),
                s.getStatus().name(),
                0, 0, 0, 0,
                s.getCreatedAt()
            ))
            .toList();

        return new AttendanceDashboardDTO(
            Math.round(averageAttendance * 10) / 10.0,
            totalSessions,
            totalRecords,
            present,
            absent,
            excused,
            atRiskCount,
            threshold,
            deptBreakdown,
            recentSessions
        );
    }

    public AttendanceTrendDTO getTrend() {
        List<AttendanceTrendDTO.MonthlyPoint> points;
        try {
            points = recordRepo.monthlyTrendRaw().stream()
                .map(row -> {
                    String month = (String) row[0];
                    long total = ((Number) row[1]).longValue();
                    long present = row[2] != null ? ((Number) row[2]).longValue() : 0;
                    double avg = total > 0 ? (double) present / total * 100 : 0;
                    return new AttendanceTrendDTO.MonthlyPoint(month, Math.round(avg * 10) / 10.0, total, present);
                })
                .toList();
        } catch (Exception e) {
            // Fallback: group in Java if DB function not supported (H2)
            points = computeTrendInJava();
        }
        if (points.isEmpty()) {
            points = computeTrendInJava();
        }
        return new AttendanceTrendDTO(points);
    }

    private List<AttendanceTrendDTO.MonthlyPoint> computeTrendInJava() {
        return recordRepo.findAll().stream()
            .collect(java.util.stream.Collectors.groupingBy(
                r -> r.getSession().getSessionDate().toString().substring(0, 7),
                java.util.stream.Collectors.toList()
            ))
            .entrySet().stream()
            .sorted(java.util.Map.Entry.comparingByKey())
            .map(e -> {
                String month = e.getKey();
                List<AttendanceRecord> recs = e.getValue();
                long total = recs.size();
                long present = recs.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
                double avg = total > 0 ? (double) present / total * 100 : 0;
                return new AttendanceTrendDTO.MonthlyPoint(month, Math.round(avg * 10) / 10.0, total, present);
            })
            .toList();
    }

    public AttendanceSummaryDTO getPersonalSummary(java.util.UUID userId, String role, java.util.UUID linkedStudentId) {
        if (linkedStudentId == null) return null;
        // Find any term with records for this student, otherwise return empty summary
        var termId = recordRepo.findAll().stream()
            .filter(r -> r.getStudent().getId().equals(linkedStudentId))
            .map(r -> r.getSession().getAcademicTerm().getId())
            .findFirst().orElse(null);
        if (termId == null) {
            double threshold = getThresholdValue();
            return new AttendanceSummaryDTO(linkedStudentId, null, null, null, 0, 0, 0, 0, 0, false);
        }
        var counts = recordRepo.countByStudentAndTerm(linkedStudentId, termId);
        int present = 0, absent = 0, excused = 0;
        for (Object[] row : counts) {
            AttendanceStatus s = (AttendanceStatus) row[0];
            int c = ((Number) row[1]).intValue();
            switch (s) {
                case PRESENT -> present = c;
                case ABSENT -> absent = c;
                case EXCUSED -> excused = c;
            }
        }
        int total = present + absent + excused;
        double pct = total > 0 ? (double) present / total * 100 : 0;
        double threshold = getThresholdValue();
        return new AttendanceSummaryDTO(linkedStudentId, null, null, null, total, present, absent, excused, Math.round(pct * 10) / 10.0, pct < threshold);
    }

    private double getThresholdValue() {
        return policyRepo.findByPolicyKey("minimum_attendance_percentage")
            .map(p -> {
                try { return Double.parseDouble(p.getPolicyValue()); } catch (NumberFormatException e) { return 75.0; }
            })
            .orElse(75.0);
    }

    public double getThreshold() { return getThresholdValue(); }
}
