package com.x10think.erc.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record SampleDTO(
        Long id,
        String sampleCode,
        Long projectId,
        String projectDrecCode,
        String clientName,
        String description,
        LocalDate collectionDate,
        String status,
        String notes,
        String assignedEmployeeName,
        Instant createdAt,
        Instant updatedAt
) {
}
