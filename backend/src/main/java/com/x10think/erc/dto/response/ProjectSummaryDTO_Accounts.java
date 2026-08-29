package com.x10think.erc.dto.response;

/** Row shape for Accounts' Project / Pending Payment / Complete Payment lists. */
public record ProjectSummaryDTO_Accounts(
        Long id,
        String drecCode,
        String clientName,
        String clientContact,
        String clientEmail,
        String paymentStatus
) {
}
