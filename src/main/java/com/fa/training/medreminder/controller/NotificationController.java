package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.mapper.NotificationMapper;
import com.fa.training.medreminder.service.contract.INotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/inbox")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {

    private final INotificationService notificationService;

    @GetMapping
    public ApiResponse<Page<NotificationResponseDto>> getNotifications(
            @RequestParam Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return notificationService.getUserNotifications(accountId, page, size);
    }

    @GetMapping(path = "/unread-count")
    public ApiResponse<Long> getUnreadCount(@RequestParam Long accountId) {
        return notificationService.getUnreadCount(accountId);
    }

    @PutMapping("/{id}/read")
    public ApiResponse<String> markAsRead(
            @PathVariable Long id,
            @RequestParam Long accountId
    ) {
        return notificationService.markAsRead(id, accountId);
    }

    @PutMapping("/read-all")
    public ApiResponse<String> markAllAsRead(@RequestParam Long accountId) {
        return notificationService.markAllAsRead(accountId);
    }
}
