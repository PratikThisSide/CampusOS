package com.campus.erp.attendance;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.UserRepository;

@RestController
@RequestMapping("/api/v1/attendance/dashboard")
public class AttendanceDashboardController {

    private final AttendanceDashboardService dashboardService;
    private final UserRepository userRepository;

    public AttendanceDashboardController(AttendanceDashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL')")
    public ResponseEntity<AttendanceDashboardDTO> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }

    @GetMapping("/trend")
    @PreAuthorize("hasAnyRole('ADMIN','PRINCIPAL')")
    public ResponseEntity<AttendanceTrendDTO> getTrend() {
        return ResponseEntity.ok(dashboardService.getTrend());
    }

    @GetMapping("/me")
    public ResponseEntity<AttendanceSummaryDTO> getPersonal(@AuthenticationPrincipal Object principal) {
        String username = null;
        if (principal instanceof SecurityUser su) username = su.getUsername();
        else if (principal instanceof com.campus.erp.auth.User u) username = u.getUsername();
        else {
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
                username = auth.getName();
            }
        }
        if (username == null) return ResponseEntity.noContent().build();
        var user = userRepository.findByUsername(username).orElse(null);
        if (user == null || user.getStudentId() == null) {
            return ResponseEntity.noContent().build();
        }
        var summary = dashboardService.getPersonalSummary(
            user.getId(),
            user.getRole().name(),
            user.getStudentId()
        );
        if (summary == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(summary);
    }
}
