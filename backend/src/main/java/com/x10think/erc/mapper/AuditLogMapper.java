package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.AuditLogDTO;
import com.x10think.erc.entity.AuditLog;

public final class AuditLogMapper {

    private AuditLogMapper() {
    }

    public static AuditLogDTO toDto(AuditLog log) {
        return new AuditLogDTO(
                log.getId(),
                log.getEmployee().getFullName(),
                log.getAction(),
                log.getPreviousValue(),
                log.getNewValue(),
                log.getDescription(),
                log.getCreatedAt()
        );
    }
}
