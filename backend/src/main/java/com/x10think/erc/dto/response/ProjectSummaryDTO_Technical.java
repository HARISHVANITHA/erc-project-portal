package com.x10think.erc.dto.response;

/** Row shape for Technical's Project list view. No payment field. */
public record ProjectSummaryDTO_Technical(
        Long id,
        String drecCode,
        String clientName,
        String clientLocation,
        String jobDescriptionLabel
) {
}
