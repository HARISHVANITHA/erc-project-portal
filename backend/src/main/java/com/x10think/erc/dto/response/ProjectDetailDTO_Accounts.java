package com.x10think.erc.dto.response;

import java.time.Instant;

/**
 * Project detail as seen by Accounts - the only role-specific DTO that
 * carries payment fields.
 */
public record ProjectDetailDTO_Accounts(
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
        String paymentStatus,          // PENDING / COMPLETE / null if not yet applicable
        String paymentUpdatedByName,
        Instant paymentUpdatedAt
) {
}
