package com.x10think.erc.dto.request;

import jakarta.validation.constraints.Pattern;

public record SampleUpdateRequestDTO(
        @Pattern(regexp = "PENDING|IN_TESTING|COMPLETED", message = "Invalid sample status")
        String status,
        String notes,
        Long assignedEmployeeId
) {
}
