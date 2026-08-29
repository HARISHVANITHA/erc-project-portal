package com.x10think.erc.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FollowUpRequestDTO(
        @NotNull(message = "Follow-up date is required")
        LocalDate followUpDate,

        @NotBlank(message = "A follow-up reason is required")
        String reason
) {
}
