package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.SampleTestDTO;
import com.x10think.erc.entity.SampleTest;

public final class SampleTestMapper {

    private SampleTestMapper() {
    }

    public static SampleTestDTO toDto(SampleTest t) {
        return new SampleTestDTO(
                t.getId(),
                t.getSample().getId(),
                t.getSample().getSampleCode(),
                t.getTestType().getLabel(),
                t.getTestingDate(),
                t.getStatus().name(),
                t.getEmployee() != null ? t.getEmployee().getFullName() : null,
                t.getRemarks(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }
}
