package com.fa.training.medreminder.dto.doctor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class DoctorRequestDto {
    @Positive
    private Long accountId;
    @NotBlank
    private String name;
    @NotBlank
    private String department;
}
