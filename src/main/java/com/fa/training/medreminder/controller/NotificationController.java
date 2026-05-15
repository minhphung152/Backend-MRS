package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.enums.NotificationType;
import com.fa.training.medreminder.mapper.NotificationMapper;
import com.fa.training.medreminder.service.contract.INotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping(path = "api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {

    private final INotificationService notificationService;

    @GetMapping
    public ApiResponse<Page<NotificationResponseDto>> getNotifications(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) NotificationType type
    ) {
        String username = principal.getName();
        return notificationService.getUserNotifications(username, page, size, type);
    }

    @GetMapping(path = "/unread-count")
    public ApiResponse<Long> getUnreadCount(Principal principal) {
        return notificationService.getUnreadCount(principal.getName());
    }

    @PutMapping("/{notificationId}/read")
    public ApiResponse<String> markAsRead(
            @PathVariable Long notificationId,
            Principal principal
    ) {
        return notificationService.markAsRead(notificationId, principal.getName());
    }

    @PutMapping("/read-all")
    public ApiResponse<String> markAllAsRead(Principal principal) {
        return notificationService.markAllAsRead(principal.getName());
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse<String> deleteNotification(@PathVariable Long id) {
        return notificationService.deleteNotification(id);
    }

}
