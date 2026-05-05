package com.fa.training.medreminder.dto.medicationschedule;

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
    private String mealContext;
    private LocalDateTime createdAt;
}
