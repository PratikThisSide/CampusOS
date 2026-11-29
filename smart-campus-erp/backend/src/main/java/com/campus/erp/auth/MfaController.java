package com.campus.erp.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/mfa")
public class MfaController {
    private final MfaService mfaService;

    public MfaController(MfaService mfaService) { this.mfaService = mfaService; }

    @PostMapping("/setup")
    public ResponseEntity<MfaService.MfaSetup> setup(Authentication authentication) {
        User user = authenticatedUser(authentication);
        if (user.getRole() != UserRole.ADMIN) throw new AccessDeniedException("Only administrators can configure MFA");
        return ResponseEntity.ok(mfaService.setup(user));
    }

    @PostMapping("/confirm")
    public ResponseEntity<RecoveryCodesResponse> confirm(Authentication authentication,
                                                           @Valid @RequestBody MfaCodeRequest request) {
        User user = authenticatedUser(authentication);
        if (user.getRole() != UserRole.ADMIN) throw new AccessDeniedException("Only administrators can configure MFA");
        return ResponseEntity.ok(new RecoveryCodesResponse(mfaService.confirmSetup(user, request.code())));
    }

    private static User authenticatedUser(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        return principal instanceof User user ? user
                : principal instanceof SecurityUser securityUser ? securityUser.getUser()
                : null;
    }

    public record MfaCodeRequest(@NotBlank @Pattern(regexp = "[A-Za-z0-9-]{6,32}") String code) { }
    public record RecoveryCodesResponse(List<String> recoveryCodes) { }
}
