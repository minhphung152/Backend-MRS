package com.fa.training.medreminder.dto.prescriptiondetail;

import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PrescriptionDetailWithSchedulesResponseDto {
    private Long id;
    private Long prescriptionId;
    private Long medicineId;
    private String dosage;
    private String frequencyType;
    private String frequencyValues;
    private LocalDate startDate;
    private LocalDate endDate;
    private String note;
    private LocalDateTime createdAt;
    private List<MedicationScheduleResponseDto> schedules;
}
