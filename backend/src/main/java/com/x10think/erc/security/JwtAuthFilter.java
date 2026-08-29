package com.x10think.erc.security;

import com.x10think.erc.entity.Employee;
import com.x10think.erc.repository.EmployeeRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Reads "Authorization: Bearer <token>", validates it, and - only for
 * type=access tokens belonging to a still-active employee - populates the
 * SecurityContext so downstream @PreAuthorize checks have a principal and
 * role to evaluate. A refresh token presented here is rejected (it is only
 * valid at POST /api/auth/refresh); an invalid/expired/missing token simply
 * leaves the request unauthenticated, which the existing authorizeHttpRequests
 * rules then turn into 401 for any endpoint that isn't permitAll.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring("Bearer ".length());
        Optional<Claims> claimsOpt = jwtService.parseClaims(token);

        if (claimsOpt.isPresent() && jwtService.isAccessToken(claimsOpt.get())) {
            Claims claims = claimsOpt.get();
            String employeeCode = claims.getSubject();

            employeeRepository.findByEmployeeCodeAndActiveTrue(employeeCode)
                    .ifPresent(employee -> setAuthentication(request, employee));
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(HttpServletRequest request, Employee employee) {
        CustomUserDetails principal = new CustomUserDetails(employee);
        var authToken = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        authToken.setDetails(new org.springframework.security.web.authentication.WebAuthenticationDetailsSource()
                .buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}
