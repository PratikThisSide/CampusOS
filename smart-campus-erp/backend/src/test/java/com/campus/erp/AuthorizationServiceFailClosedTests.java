package com.campus.erp;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceFailClosedTests {

    @Mock
    private UserRepository userRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void genericAuthenticatedAdminPrincipalWithoutAccountIsDeniedAndNotPersisted() {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("missing-admin")
                .password("not-used")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
        when(userRepository.findByUsername("missing-admin")).thenReturn(Optional.empty());

        AuthorizationService authorizationService = new AuthorizationService(userRepository);

        assertThrows(AccessDeniedException.class, authorizationService::getCurrentUser);
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}

