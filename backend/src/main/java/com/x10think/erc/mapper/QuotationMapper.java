package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.QuotationResponseDTO;
import com.x10think.erc.entity.Project;
import com.x10think.erc.entity.Quotation;

public final class QuotationMapper {

    private QuotationMapper() {
    }

    public static QuotationResponseDTO toDto(Quotation q, Project p) {
        return new QuotationResponseDTO(
                q.getId(),
                p.getId(),
                p.getStatus().name(),
                q.getClientName(),
                q.getClientEmail(),
                q.getClientLocation(),
                q.getClientContact(),
                q.getJobDescription().getLabel(),
                q.getDocument().getId(),
                q.getCreatedAt()
        );
    }
}
