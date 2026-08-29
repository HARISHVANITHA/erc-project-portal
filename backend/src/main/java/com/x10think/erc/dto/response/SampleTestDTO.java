package com.x10think.erc.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record SampleTestDTO(
        Long id,
        Long sampleId,
        String sampleCode,
        String testTypeLabel,
        LocalDate testingDate,
        String status,
        String employeeName,
        String remarks,
        Instant createdAt,
        Instant updatedAt
) {
}
