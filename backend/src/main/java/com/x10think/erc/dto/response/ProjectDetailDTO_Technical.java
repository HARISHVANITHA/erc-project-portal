package com.x10think.erc.dto.response;

import java.time.Instant;

/**
 * Project detail as seen by Technical. Same "no payment field exists on this
 * class" guarantee as ProjectDetailDTO_BD. Technical simply receives the
 * project once it is visible (payment_status = COMPLETE is applied as a
 * server-side query filter before this DTO is ever built - see
 * ProjectRepository#findByStatusAndPaymentStatusOrderByActivatedAtDesc).
 */
public record ProjectDetailDTO_Technical(
        Long id,
        String drecCode,
        String status,
        String clientName,
        String clientEmail,
        String clientLocation,
        String clientContact,
        String jobDescriptionLabel,
        Long documentId,
        Instant activatedAt
) {
}
