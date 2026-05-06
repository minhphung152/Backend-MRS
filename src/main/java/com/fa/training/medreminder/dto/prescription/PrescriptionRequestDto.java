package com.fa.training.medreminder.dto.prescription;

import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PrescriptionRequestDto {
    @NotBlank
    private String name;
    
    @Positive
    @NotNull
    private Long doctorId;
    
    @Positive
    @NotNull
    private Long patientId;
    
    private String diagnosis;
    
    @NotBlank
    private PrescriptionStatus status;
    
    @NotNull
    private LocalDate issueDate;
    
    private String note;
}
