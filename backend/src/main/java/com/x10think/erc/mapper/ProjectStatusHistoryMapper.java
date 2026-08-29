package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.ProjectStatusHistoryDTO;
import com.x10think.erc.entity.ProjectStatusHistory;

public final class ProjectStatusHistoryMapper {

    private ProjectStatusHistoryMapper() {
    }

    public static ProjectStatusHistoryDTO toDto(ProjectStatusHistory h) {
        return new ProjectStatusHistoryDTO(
                h.getPreviousStatus(),
                h.getNewStatus(),
                h.getChangedBy().getFullName(),
                h.getChangedAt()
        );
    }
}
