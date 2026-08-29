package com.x10think.erc.dto.response;

import java.time.Instant;

/**
 * Project detail as seen by Business Development.
 * Deliberately has NO payment field of any kind (no status, no history, no
 * updatedBy/updatedAt) - per the approved access-control requirement, a
 * missing field on the class is a stronger guarantee than a nulled-out one,
 * since no future serialization change can accidentally leak it.
 */
public record ProjectDetailDTO_BD(
        Long id,
        String drecCode,
        String status,
        String clientName,
        String clientEmail,
        String clientLocation,
        String clientContact,
        String jobDescriptionLabel,
        Long documentId,
        Instant confirmedAt,
        Instant activatedAt,
        Instant createdAt
) {
}
