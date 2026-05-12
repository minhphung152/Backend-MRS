package com.fa.training.medreminder.dto.prescription;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreatePrescriptionDto {

    @NotBlank
    private String name;

    @NotEmpty
    private List<Long> patientIds;

    private String diagnosis;

    @NotNull
    private LocalDate issueDate;

    private String note;
}
