package com.x10think.erc.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Legal targets are validated further in PaymentService's state machine
 *  (NOT_APPLICABLE -> PENDING|COMPLETE, PENDING -> COMPLETE only). */
public record PaymentStatusRequestDTO(
        @NotNull(message = "Status is required")
        @Pattern(regexp = "PENDING|COMPLETE", message = "Status must be either PENDING or COMPLETE")
        String status
) {
}
