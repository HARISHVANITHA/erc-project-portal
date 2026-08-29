package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.SampleDTO;
import com.x10think.erc.entity.Sample;

public final class SampleMapper {

    private SampleMapper() {
    }

    public static SampleDTO toDto(Sample s) {
        return new SampleDTO(
                s.getId(),
                s.getSampleCode(),
                s.getProject().getId(),
                s.getProject().getDrecCode(),
                s.getProject().getQuotation().getClientName(),
                s.getDescription(),
                s.getCollectionDate(),
                s.getStatus().name(),
                s.getNotes(),
                s.getAssignedEmployee() != null ? s.getAssignedEmployee().getFullName() : null,
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
