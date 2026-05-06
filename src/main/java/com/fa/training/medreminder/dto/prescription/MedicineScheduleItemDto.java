package com.fa.training.medreminder.dto.prescription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class MedicineScheduleItemDto {

    @NotNull
    private LocalTime takeTime;

    @NotBlank
    private String mealContext;
}
