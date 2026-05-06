package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.entity.Notification;
import org.springframework.data.domain.Page;

public interface INotificationService {

    void createNotificationLog(Notification notification);

    Page<Notification> getUserNotifications(Long accountId, int page, int size);

    long getUnreadCount(Long accountId);

    void markAsRead(Long notificationId, Long accountId);

    void markAllAsRead(Long accountId);
}
