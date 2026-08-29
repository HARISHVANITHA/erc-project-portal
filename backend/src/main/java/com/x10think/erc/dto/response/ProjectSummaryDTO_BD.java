package com.x10think.erc.dto.response;

/** Row shape for BD's Following Project / Project list views. No payment field. */
public record ProjectSummaryDTO_BD(
        Long id,
        String drecCode,
        String status,
        String clientName,
        String clientLocation,
        String jobDescriptionLabel
) {
}
