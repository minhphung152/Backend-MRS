package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.Notification;
import com.fa.training.medreminder.mapper.NotificationMapper;
import com.fa.training.medreminder.service.contract.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/inbox")
@RequiredArgsConstructor
public class NotificationController {

    private final INotificationService notificationService;
    private final NotificationMapper notificationMapper;

    @GetMapping
    public ResponseEntity<Page<NotificationResponseDto>> getNotifications(
            @RequestParam Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<Notification> notifications = notificationService.getUserNotifications(accountId, page, size);
        return ResponseEntity.ok(notifications.map(notificationMapper::toDto));
    }

    @GetMapping(path = "/unread-count")
    public ResponseEntity<Long> getUnreadCount(@RequestParam Long accountId) {
        return ResponseEntity.ok(notificationService.getUnreadCount(accountId));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long id,
            @RequestParam Long accountId
    ) {
        notificationService.markAsRead(id, accountId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@RequestParam Long accountId) {
        notificationService.markAllAsRead(accountId);
        return ResponseEntity.ok().build();
    }
}
