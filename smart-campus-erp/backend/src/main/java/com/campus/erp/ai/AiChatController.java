package com.campus.erp.ai;

import com.campus.erp.ai.dto.AiChatRequest;
import com.campus.erp.ai.dto.AiChatResponse;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai")
public class AiChatController {

    private final AiChatService chatService;
    private final UserRepository userRepository;

    public AiChatController(AiChatService chatService, UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @Valid @RequestBody AiChatRequest request,
            @AuthenticationPrincipal Object principal) {
        SecurityUser securityUser = resolveSecurityUser(principal);
        AiChatResponse response = chatService.chat(request, securityUser);
        return ResponseEntity.ok(response);
    }

    private SecurityUser resolveSecurityUser(Object principal) {
        if (principal instanceof SecurityUser su) return su;
        if (principal instanceof User u) return new SecurityUser(u);
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            if (auth.getPrincipal() instanceof SecurityUser su) return su;
            if (auth.getPrincipal() instanceof User u) return new SecurityUser(u);
            if (auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
                return userRepository.findByUsername(auth.getName())
                        .map(SecurityUser::new)
                        .orElse(null);
            }
        }
        return null;
    }
}

