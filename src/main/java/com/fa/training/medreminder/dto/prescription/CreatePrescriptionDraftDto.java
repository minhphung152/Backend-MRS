package com.fa.training.medreminder.dto.prescription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreatePrescriptionDraftDto {

    @NotBlank
    private String name;

    private String diagnosis;

    @NotNull
    private LocalDate issueDate;

    private String note;
}
