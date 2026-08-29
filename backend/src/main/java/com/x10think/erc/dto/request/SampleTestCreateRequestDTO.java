package com.x10think.erc.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SampleTestCreateRequestDTO(
        @NotNull(message = "Test type is required")
        Long testTypeId,
        LocalDate testingDate,
        String remarks,
        Long employeeId
) {
}
