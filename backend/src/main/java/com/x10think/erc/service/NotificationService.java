package com.x10think.erc.service;

import com.x10think.erc.dto.response.NotificationDTO;
import com.x10think.erc.entity.Employee;
import com.x10think.erc.entity.Notification;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.NotificationMapper;
import com.x10think.erc.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Read side of the notification system (spec section 29). The write side
 * has existed since Phase 5 (project activation) and Phase 6 (payment
 * completion) - this service only surfaces what those already record.
 *
 * Notifications are scoped to the caller's own role by construction: a BD
 * employee simply has no rows targeting BUSINESS_DEVELOPMENT (spec section 5
 * - BD originates workflow events, it doesn't receive them), so no
 * @PreAuthorize role restriction is needed here, only the ownership check in
 * markRead to stop one department marking another's notification read.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<NotificationDTO> list(Employee employee, boolean unreadOnly) {
        List<Notification> notifications = unreadOnly
                ? notificationRepository.findByRecipientRoleAndReadFalseOrderByCreatedAtDesc(employee.getRole())
                : notificationRepository.findByRecipientRoleOrderByCreatedAtDesc(employee.getRole());
        return notifications.stream().map(NotificationMapper::toDto).toList();
    }

    @Transactional
    public NotificationDTO markRead(Long notificationId, Employee employee) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));

        if (notification.getRecipientRole() != employee.getRole()) {
            throw new AccessDeniedException("This notification does not belong to your department");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
        return NotificationMapper.toDto(notification);
    }
}
