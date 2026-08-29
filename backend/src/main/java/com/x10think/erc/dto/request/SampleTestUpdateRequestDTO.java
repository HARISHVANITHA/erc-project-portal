package com.x10think.erc.dto.request;

import jakarta.validation.constraints.Pattern;

public record SampleTestUpdateRequestDTO(
        @Pattern(regexp = "PENDING|IN_PROGRESS|COMPLETED", message = "Invalid test status")
        String status,
        String remarks
) {
}
