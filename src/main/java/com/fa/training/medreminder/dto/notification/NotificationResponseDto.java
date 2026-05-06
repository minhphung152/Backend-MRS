package com.fa.training.medreminder.dto.notification;

import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.enums.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponseDto {
    private Long id;
    private Long medicationScheduleId;
    private NotificationType type;
    private String title;
    private String description;
    private boolean isRead;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
}
