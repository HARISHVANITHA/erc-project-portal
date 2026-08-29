package com.x10think.erc.dto.response;

import java.time.Instant;

public record QuotationResponseDTO(
        Long quotationId,
        Long projectId,
        String projectStatus,
        String clientName,
        String clientEmail,
        String clientLocation,
        String clientContact,
        String jobDescriptionLabel,
        Long documentId,
        Instant createdAt
) {
}
