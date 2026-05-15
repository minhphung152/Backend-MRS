package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.notification.NotificationResponseDto;
import com.fa.training.medreminder.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponseDto toDto(Notification notification) {
        if (notification == null) {
            return null;
        }

        return NotificationResponseDto.builder()
                .id(notification.getId())
                .medicationScheduleId(notification.getMedicationSchedule() != null
                        ? notification.getMedicationSchedule().getId()
                        : null)
                .type(notification.getType())
                .title(notification.getTitle())
                .description(notification.getDescription())
                .isRead(notification.isRead())
                .sentAt(notification.getSentAt())
                .readAt(notification.getReadAt())
                .build();
    }
}
