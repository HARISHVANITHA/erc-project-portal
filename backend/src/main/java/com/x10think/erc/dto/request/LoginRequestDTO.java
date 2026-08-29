package com.x10think.erc.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "Employee ID is required")
        String employeeCode,

        @NotBlank(message = "Password is required")
        String password
) {
}
