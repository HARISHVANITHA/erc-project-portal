package com.x10think.erc.repository;

import com.x10think.erc.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByProjectIdOrderByCreatedAtAsc(Long projectId);
}
