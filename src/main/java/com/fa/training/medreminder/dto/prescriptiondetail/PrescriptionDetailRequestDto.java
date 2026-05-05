package com.fa.training.medreminder.dto.prescriptiondetail;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PrescriptionDetailRequestDto {
    @Positive
    @NotNull
    private Long prescriptionId;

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
}
