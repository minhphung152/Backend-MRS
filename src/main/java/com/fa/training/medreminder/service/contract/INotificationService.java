package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.Notification;
import org.springframework.data.domain.Page;

public interface INotificationService {

    ApiResponse<String> createNotificationLog(Notification notification);

    ApiResponse<Page<NotificationResponseDto>> getUserNotifications(Long accountId, int page, int size);

    ApiResponse<Long> getUnreadCount(Long accountId);

    ApiResponse<String> markAsRead(Long notificationId, Long accountId);

    ApiResponse<String> markAllAsRead(Long accountId);
}
