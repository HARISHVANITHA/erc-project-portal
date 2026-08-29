package com.x10think.erc.dto.response;

public record EmployeeMeDTO(
        Long id,
        String employeeCode,
        String fullName,
        String role
) {
}
