package com.x10think.erc.dto.response;

public record LoginResponseDTO(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        String employeeCode,
        String fullName,
        String role
) {
}
