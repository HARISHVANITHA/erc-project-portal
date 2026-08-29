package com.x10think.erc.service;

import com.x10think.erc.dto.request.LoginRequestDTO;
import com.x10think.erc.dto.request.RefreshRequestDTO;
import com.x10think.erc.dto.response.LoginResponseDTO;
import com.x10think.erc.entity.Employee;
import com.x10think.erc.repository.EmployeeRepository;
import com.x10think.erc.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDTO request) {
        Employee employee = employeeRepository.findByEmployeeCodeAndActiveTrue(request.employeeCode())
                // Deliberately the same error for "no such employee" and "wrong
                // password" - spec section 4 asks for an "invalid credentials"
                // message, and distinguishing the two would let an attacker
                // enumerate valid employee IDs.
                .orElseThrow(() -> new BadCredentialsException("Invalid employee ID or password"));

        if (!passwordEncoder.matches(request.password(), employee.getPasswordHash())) {
            throw new BadCredentialsException("Invalid employee ID or password");
        }

        return buildTokens(employee);
    }

    public LoginResponseDTO refresh(RefreshRequestDTO request) {
        Claims claims = jwtService.parseClaims(request.refreshToken())
                .filter(jwtService::isRefreshToken)
                .orElseThrow(() -> new BadCredentialsException("Invalid or expired refresh token"));

        Employee employee = employeeRepository.findByEmployeeCodeAndActiveTrue(claims.getSubject())
                .orElseThrow(() -> new BadCredentialsException("Invalid or expired refresh token"));

        return buildTokens(employee);
    }

    private LoginResponseDTO buildTokens(Employee employee) {
        return new LoginResponseDTO(
                jwtService.generateAccessToken(employee),
                jwtService.generateRefreshToken(employee),
                "Bearer",
                jwtService.accessTokenTtlSeconds(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getRole().name()
        );
    }
}
