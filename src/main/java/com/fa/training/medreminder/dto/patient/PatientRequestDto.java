package com.fa.training.medreminder.dto.patient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PatientRequestDto {
    @Positive
    private Long accountId;
    @NotBlank
    private String name;
    private boolean gender;
    @Positive
    private float weight;
    @Positive
    private float height;
    private Long assignedDoctorId;
}
