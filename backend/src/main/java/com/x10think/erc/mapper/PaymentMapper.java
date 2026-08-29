package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.PaymentHistoryResponseDTO;
import com.x10think.erc.entity.Payment;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentHistoryResponseDTO toDto(Payment payment) {
        return new PaymentHistoryResponseDTO(
                payment.getProject().getId(),
                payment.getProject().getDrecCode(),
                payment.getStatus().name(),
                payment.getUpdatedBy().getFullName(),
                payment.getUpdatedAt()
        );
    }
}
