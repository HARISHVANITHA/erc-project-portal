package com.x10think.erc.controller;

import com.x10think.erc.dto.response.EmployeeMeDTO;
import com.x10think.erc.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Proves the auth chain end-to-end: any request here without a valid
 * "Authorization: Bearer <access token>" header is rejected by
 * SecurityConfig before this method ever runs (401), and a valid token for
 * an inactive/deleted employee is rejected too, since JwtAuthFilter only
 * authenticates against a live, active employee row.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping("/me")
    public EmployeeMeDTO me(@AuthenticationPrincipal CustomUserDetails principal) {
        var employee = principal.getEmployee();
        return new EmployeeMeDTO(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getRole().name()
        );
    }
}
