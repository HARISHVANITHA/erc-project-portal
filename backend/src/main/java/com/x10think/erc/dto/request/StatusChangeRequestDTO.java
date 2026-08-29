package com.x10think.erc.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Only CLOSED or CONFIRMED are legal targets from FOLLOWING_UP (spec section 46). */
public record StatusChangeRequestDTO(
        @NotNull(message = "Status is required")
        @Pattern(regexp = "CLOSED|CONFIRMED", message = "Status must be either CLOSED or CONFIRMED")
        String status
) {
}
