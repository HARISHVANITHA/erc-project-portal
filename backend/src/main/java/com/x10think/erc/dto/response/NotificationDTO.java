package com.x10think.erc.dto.response;

import java.time.Instant;

public record NotificationDTO(
        Long id,
        Long projectId,
        String projectDrecCode,
        String message,
        boolean read,
        Instant createdAt
) {
}
