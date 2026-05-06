package com.fa.training.medreminder.dto.prescription;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AddMedicineItemDto {

    @Positive
    @NotNull
    private Long medicineId;

    @NotBlank
    private String dosage;

    @NotBlank
    private String frequencyType;

    private String frequencyValues;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private String note;

    @Valid
    @NotEmpty
    private List<MedicineScheduleItemDto> schedules;
}
