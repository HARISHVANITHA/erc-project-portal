package com.x10think.erc.dto.response;

import java.time.Instant;

public record AuditLogDTO(
        Long id,
        String employeeName,
        String action,
        String previousValue,
        String newValue,
        String description,
        Instant createdAt
) {
}
