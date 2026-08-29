package com.x10think.erc.dto.request;

import java.time.LocalDate;

/** Fields per spec section 21 - none are hard-required by the business rules,
 *  only projectId (path variable) and an implicit assignment to the creating
 *  technician when assignedEmployeeId is omitted. */
public record SampleCreateRequestDTO(
        String description,
        LocalDate collectionDate,
        String notes,
        Long assignedEmployeeId
) {
}
