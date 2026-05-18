package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.email.EmailRequest;
import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.*;
import com.fa.training.medreminder.entity.enums.NotificationType;
import com.fa.training.medreminder.exception.UnauthorizedException;
import com.fa.training.medreminder.mapper.NotificationMapper;
import com.fa.training.medreminder.repository.contract.IAccountRepository;
import com.fa.training.medreminder.repository.contract.IDoctorRepository;
import com.fa.training.medreminder.repository.contract.INotificationRepository;
import com.fa.training.medreminder.repository.contract.IPatientRepository;
import com.fa.training.medreminder.service.contract.IEmailService;
import com.fa.training.medreminder.service.contract.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final INotificationRepository notificationRepository;
    private final NotificationMapper mapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final IAccountRepository accountRepository;
    private final IEmailService emailService;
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

        Notification saved = notificationRepository.save(newNotification);
        String username =  saved.getAccount().getUsername();
        Account account = accountRepository.findById(saved.getAccount().getId()).get();


        messagingTemplate.convertAndSendToUser(
                username,
                "/queue/notifications",
                mapper.toDto(saved)
        );



        EmailRequest request = new EmailRequest();
        request.setTo(account.getEmail());
        request.setSubject(notification.getTitle());
        request.setContent(notification.getDescription());

        emailService.sendEmailNotification(request);

    }

    @Override
    public ApiResponse<Page<NotificationResponseDto>> getUserNotifications(String username, int page, int size, NotificationType type
    ) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Notification> notifications =
                notificationRepository.findNotifications(username, type, pageable);
        Page<NotificationResponseDto> dtoPage = notifications.map(mapper::toDto);

        return ApiResponse.success(dtoPage);
    }

    @Override
    public ApiResponse<Long> getUnreadCount(String username) {
        Long count = notificationRepository.countByAccountUsernameAndIsReadFalse(username);
        return ApiResponse.success(count);
    }

    @Override
    @Transactional
    public ApiResponse<String> markAsRead(Long notificationId, String loggedInUsername) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            if (!notification.getAccount().getUsername().equals(loggedInUsername)) {
                throw new UnauthorizedException("You do not have permission to modify this notification");
            }

            if (!notification.isRead()) {
                notification.setRead(true);
                notification.setReadAt(LocalDateTime.now());
                notificationRepository.save(notification);
            }
        });
        return ApiResponse.success("Notification marked as read");
    }

    @Override
    @Transactional
    public ApiResponse<String> markAllAsRead(String username) {
        List<Notification> unreadList = notificationRepository.findByAccountUsernameAndIsReadFalse(username);
        LocalDateTime now = LocalDateTime.now();

        unreadList.forEach(n -> {
            n.setRead(true);
            n.setReadAt(now);
        });

        notificationRepository.saveAll(unreadList);

        return ApiResponse.success("All notifications marked as read");
    }

    @Override
    public void notifyPatientOfNewPrescription(Patient patient, Prescription prescription, Doctor doctor) {
        Notification notification = new Notification();
        notification.setAccount(patient.getAccount());
        notification.setType(NotificationType.PRESCRIPTION_NEW);
        notification.setTitle("New Prescription: " + prescription.getName());
        notification.setDescription("Dr. " + doctor.getName() + " has assigned you a new schedule plan.");
        notification.setRead(false);

        Notification saved = notificationRepository.save(notification);

        messagingTemplate.convertAndSendToUser(
                saved.getAccount().getUsername(),
                "/queue/notifications",
                mapper.toDto(saved)
        );
    }

    @Override
    public ApiResponse<String> deleteNotification(Long id) {
        Notification notification = notificationRepository.findById(id).orElse(null);

        if (notification == null) {
            return ApiResponse.error("Notification not found");
        }
        notificationRepository.delete(notification);

        return ApiResponse.success("Delete notification successfully");
    }
}
