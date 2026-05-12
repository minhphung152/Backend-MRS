package com.fa.training.medreminder.dto.medicationCalendar;

import com.fa.training.medreminder.entity.enums.MealContext;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class MedicationCalendarResponseDto {
    private Long id;
    private LocalDate scheduledDate;
    private LocalTime takeTime;
    private String medicineName;
    private String dosage;
    private MealContext mealContext;
    private MedicationStatus status;
    private LocalDateTime takenAt;
    private String patientNote;
}
