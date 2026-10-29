package com.primehaven.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import jakarta.servlet.Filter;

public final class JwtServletAuthorizationFilter implements Filter {

    private final JwtTokenVerifier tokenVerifier;
    private final String service;

    public JwtServletAuthorizationFilter(String secret, String service) {
        tokenVerifier = new JwtTokenVerifier(secret);
        this.service = service;
    }

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain filterChain
    ) throws ServletException, IOException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        if ("OPTIONS".equals(request.getMethod())
                || JwtAccessPolicy.isAllowed(
                        service, request.getMethod(), request.getRequestURI(), null)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")
                || authorization.length() <= "Bearer ".length()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Bearer token required");
            return;
        }

        Claims claims;
        try {
            claims = tokenVerifier.parseClaims(authorization.substring("Bearer ".length()));
        } catch (JwtException | IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return;
        }

        String role = claims.get("role", String.class);
        if (claims.getSubject() == null || claims.getSubject().isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token subject");
            return;
        }
        if (!JwtAccessPolicy.isAllowed(service, request.getMethod(), request.getRequestURI(), role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient role");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
