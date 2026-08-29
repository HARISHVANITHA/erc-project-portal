package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.NotificationDTO;
import com.x10think.erc.entity.Notification;

public final class NotificationMapper {

    private NotificationMapper() {
    }

    public static NotificationDTO toDto(Notification n) {
        return new NotificationDTO(
                n.getId(),
                n.getProject().getId(),
                n.getProject().getDrecCode(),
                n.getMessage(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
