package com.x10think.erc.dto.response;

import java.time.Instant;

/**
 * Returned only by GET /api/projects/{id}/payment and
 * GET /api/projects/{id}/payment-history, both @PreAuthorize("hasRole('ACCOUNTS')").
 * This type is constructed exclusively inside PaymentService - there is no
 * code path from a BD or Technical controller that can reach it.
 */
public record PaymentHistoryResponseDTO(
        Long projectId,
        String drecCode,
        String status,
        String updatedByName,
        Instant updatedAt
) {
}
