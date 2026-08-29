package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.FollowUpDTO;
import com.x10think.erc.entity.ProjectFollowup;

public final class FollowUpMapper {

    private FollowUpMapper() {
    }

    public static FollowUpDTO toDto(ProjectFollowup f) {
        return new FollowUpDTO(
                f.getId(),
                f.getFollowUpDate(),
                f.getReason(),
                f.getEmployee().getFullName(),
                f.getCreatedAt()
        );
    }
}
