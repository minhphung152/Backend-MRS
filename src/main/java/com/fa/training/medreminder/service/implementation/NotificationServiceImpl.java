package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.entity.Notification;
import com.fa.training.medreminder.mapper.NotificationMapper;
import com.fa.training.medreminder.repository.contract.INotificationRepository;
import com.fa.training.medreminder.service.contract.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final INotificationRepository notificationRepository;
    private final NotificationMapper mapper;

    @Override
    @Transactional
    public void createNotificationLog(Notification notification) {

        Notification newNotification = new Notification();
        newNotification.setMedicationSchedule(notification.getMedicationSchedule());
        newNotification.setAccount(notification.getAccount());
        newNotification.setType(notification.getType());
        newNotification.setTitle(notification.getTitle());
        newNotification.setDescription(notification.getDescription());
        newNotification.setRead(false);

        notificationRepository.save(newNotification);
    }

    @Override
    public Page<Notification> getUserNotifications(Long accountId, int page, int size) {
        return notificationRepository.findByAccountIdOrderBySentAtDesc(accountId, PageRequest.of(page, size));
    }

    @Override
    public long getUnreadCount(Long accountId) {
        return notificationRepository.countByAccountIdAndIsReadFalse(accountId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long accountId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            if (notification.getAccount().getId().equals(accountId) && !notification.isRead()) {
                notification.setRead(true);
                notification.setReadAt(LocalDateTime.now());
                notificationRepository.save(notification);
            }
        });
    }

    @Override
    @Transactional
    public void markAllAsRead(Long accountId) {
        List<Notification> unreadList = notificationRepository.findByAccountIdAndIsReadFalse(accountId);
        LocalDateTime now = LocalDateTime.now();

        unreadList.forEach(n -> {
            n.setRead(true);
            n.setReadAt(now);
        });

        notificationRepository.saveAll(unreadList);
    }
}
