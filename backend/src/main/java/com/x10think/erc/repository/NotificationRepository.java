package com.x10think.erc.repository;

import com.x10think.erc.entity.EmployeeRole;
import com.x10think.erc.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientRoleOrderByCreatedAtDesc(EmployeeRole recipientRole);
    List<Notification> findByRecipientRoleAndReadFalseOrderByCreatedAtDesc(EmployeeRole recipientRole);
}
