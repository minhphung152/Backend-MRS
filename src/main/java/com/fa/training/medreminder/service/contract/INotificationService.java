package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Notification;
import com.fa.training.medreminder.entity.enums.NotificationType;
import com.fa.training.medreminder.entity.Patient;
import com.fa.training.medreminder.entity.Prescription;
import org.springframework.data.domain.Page;

public interface INotificationService {

    void createNotificationLog(Notification notification);

    ApiResponse<Page<NotificationResponseDto>> getUserNotifications(String username, int page, int size, NotificationType type);

    ApiResponse<Long> getUnreadCount(String username);

    ApiResponse<String> markAsRead(Long notificationId, String loggedInUsername);

    ApiResponse<String> markAllAsRead(String username);

    ApiResponse<String> deleteNotification(Long id);

    void notifyPatientOfNewPrescription(Patient patient, Prescription prescription, Doctor doctor);
}
