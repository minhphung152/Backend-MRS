package com.fa.training.medreminder.dto.medicationschedule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalTime;

@Data
public class MedicationScheduleRequestDto {
    @Positive
    @NotNull
    private Long prescriptionDetailId;

    @NotNull
    private LocalTime takeTime;

    @NotBlank
    private String mealContext;
}
