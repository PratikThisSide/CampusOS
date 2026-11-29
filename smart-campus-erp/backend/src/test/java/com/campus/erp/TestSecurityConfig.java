package com.campus.erp;

import com.campus.erp.auth.JwtService;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.auth.SecurityUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Profile("test")
public class TestSecurityConfig {

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http, UserRepository userRepository, org.springframework.beans.factory.ObjectProvider<JwtService> jwtServiceProvider) throws Exception {
        JwtService jwtService = jwtServiceProvider.getIfAvailable();
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write("{\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication required\"}");
            }))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/attendance/dashboard/**").authenticated()
                .requestMatchers("/api/v1/ai/**").authenticated()
                .requestMatchers("/api/v1/knowledge/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(testAuthFilter(userRepository, jwtServiceProvider), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public OncePerRequestFilter testAuthFilter(UserRepository userRepository, org.springframework.beans.factory.ObjectProvider<JwtService> jwtServiceProvider) {
        JwtService jwtService = jwtServiceProvider.getIfAvailable();
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
                if (SecurityContextHolder.getContext().getAuthentication() != null
                        && SecurityContextHolder.getContext().getAuthentication().isAuthenticated()
                        && !"anonymousUser".equals(SecurityContextHolder.getContext().getAuthentication().getPrincipal())) {
                    filterChain.doFilter(request, response);
                    return;
                }
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && !authHeader.isBlank()) {
                    String username = null;
                    try {
                        if (authHeader.startsWith("Basic ")) {
                            String b64 = authHeader.substring(6);
                            String decoded = new String(java.util.Base64.getDecoder().decode(b64));
                            int idx = decoded.indexOf(':');
                            if (idx > 0) username = decoded.substring(0, idx);
                        } else if (authHeader.startsWith("Bearer ")) {
                            String token = authHeader.substring(7);
                            if (jwtService != null && jwtService.isTokenValid(token)) {
                                username = jwtService.extractUsername(token);
                            }
                        }
                    } catch (Exception ignored) {}
                    com.campus.erp.auth.User user = null;
                    if (username != null) {
                        try { user = userRepository.findByUsername(username).orElse(null); } catch (Exception ignored) {}
                    }
                    if (user == null) {
                        user = new com.campus.erp.auth.User("testAdmin", "test@test.com", "dummy", UserRole.ADMIN);
                        user.setId(UUID.randomUUID());
                    }
                    SecurityUser securityUser = new SecurityUser(user);
                    var authentication = new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
                filterChain.doFilter(request, response);
            }
        };
    }
}

