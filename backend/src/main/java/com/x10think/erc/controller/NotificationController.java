package com.x10think.erc.controller;

import com.x10think.erc.dto.response.NotificationDTO;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * No @PreAuthorize role restriction - every employee only ever sees/affects
 * notifications for their own department, enforced inside NotificationService
 * from the authenticated employee's actual role, not a request parameter.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationDTO> list(
            @RequestParam(required = false, defaultValue = "false") boolean unread,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return notificationService.list(principal.getEmployee(), unread);
    }

    @PutMapping("/{id}/read")
    public NotificationDTO markRead(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        return notificationService.markRead(id, principal.getEmployee());
    }
}
