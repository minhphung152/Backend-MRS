package com.fa.training.medreminder.dto.medicationschedule;

import com.fa.training.medreminder.entity.enums.MealContext;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class MedicationScheduleResponseDto {
    private Long id;
    private Long prescriptionDetailId;
    private LocalTime takeTime;
    private MealContext mealContext;
    private LocalDateTime createdAt;
}
