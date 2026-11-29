package com.campus.erp.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

final class NoAuthDemoIdentityFilter extends OncePerRequestFilter {
    private final NoAuthDemoIdentity demoIdentity;

    NoAuthDemoIdentityFilter(NoAuthDemoIdentity demoIdentity) {
        this.demoIdentity = demoIdentity;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        SecurityContextHolder.getContext().setAuthentication(demoIdentity.authentication());
        chain.doFilter(request, response);
    }
}
