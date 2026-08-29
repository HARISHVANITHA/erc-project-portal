package com.x10think.erc.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record FollowUpDTO(
        Long id,
        LocalDate followUpDate,
        String reason,
        String employeeName,
        Instant createdAt
) {
}
