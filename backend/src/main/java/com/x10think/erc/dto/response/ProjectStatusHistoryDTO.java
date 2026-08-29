package com.x10think.erc.dto.response;

import java.time.Instant;

public record ProjectStatusHistoryDTO(
        String previousStatus,
        String newStatus,
        String changedByName,
        Instant changedAt
) {
}
