package com.fa.training.medreminder.dto.prescriptiondetail;

import com.fa.training.medreminder.entity.enums.FrequencyType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class PrescriptionDetailResponseDto {
    private Long id;
    private Long prescriptionId;
    private Long medicineId;
    private String dosage;
    private FrequencyType frequencyType;
    private String frequencyValues;
    private LocalDate startDate;
    private LocalDate endDate;
    private String note;
    private LocalDateTime createdAt;
}
