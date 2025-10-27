package com.myitzone.config;

import com.myitzone.Service.ServiceImpl.CustomUserDetailsService;
import com.myitzone.entity.SuperAdminTwo;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/auth/login-user",
            "/auth/login-representative",
            "/auth/login-company-admin",
            "/auth/login-superadmin",
            "/auth/register-superadmin",
            "/auth/register-representative",
            "/auth/login-superadmin2"
    );

    public JwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        log.info("🔹 Incoming request: {} {}", request.getMethod(), path);

        // Skip public endpoints
        if (PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith)) {
            log.info("🔹 Public endpoint, skipping JWT validation: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.error("❌ Missing or invalid Authorization header");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Missing or invalid token");
            return;
        }

        String token = authHeader.substring(7);
        log.info("🔹 Token received: {}", token);

        try {
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);
            String companySlug = jwtUtil.extractCompanySlug(token);

            log.info("🔹 Token details | username: {}, role: {}, companySlug: {}", username, role, companySlug);

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                log.info("🔹 Loaded user details: {}", userDetails.getUsername());

                // Handle SUPER_ADMIN_TWO properly
                if ("SUPER_ADMIN_TWO".equals(role)) {
                    SuperAdminTwo sa2 = userDetailsService.getSuperAdminTwoEntity(username);
                    log.info("🔹 SA2 assigned companies: {}", sa2.getAssignedCompanies());

                    if (sa2.getAssignedCompanies() != null && !sa2.getAssignedCompanies().isEmpty()
                            && !sa2.getAssignedCompanies().contains(companySlug)) {
                        log.error("❌ SUPER_ADMIN_2 cannot access companySlug: {}", companySlug);
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden: No access to this company");
                        return;
                    }
                }

                boolean valid = jwtUtil.isTokenValid(token, userDetails.getUsername());
                if (!valid) {
                    log.error("❌ Token is invalid or expired for user: {}", username);
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Invalid token");
                    return;
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, token, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info("✅ Authentication set in SecurityContext for user: {}", username);
            }

        } catch (Exception e) {
            log.error("❌ JWT authentication failed: {}", e.getMessage(), e);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: " + e.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }
}