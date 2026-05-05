package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleRequestDto;
import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import org.springframework.stereotype.Component;

@Component
public class MedicationScheduleMapper {

    public MedicationScheduleResponseDto toDto(MedicationSchedule medicationSchedule) {
        if (medicationSchedule == null) {
            return null;
        }

        return MedicationScheduleResponseDto.builder()
                .id(medicationSchedule.getId())
                .prescriptionDetailId(medicationSchedule.getPrescriptionDetail() != null ? medicationSchedule.getPrescriptionDetail().getId() : null)
                .takeTime(medicationSchedule.getTakeTime())
                .mealContext(medicationSchedule.getMealContext())
                .createdAt(medicationSchedule.getCreatedAt())
                .build();
    }

    public MedicationSchedule toEntity(MedicationScheduleRequestDto dto, PrescriptionDetail prescriptionDetail) {
        if (dto == null) {
            return null;
        }

        return MedicationSchedule.builder()
                .prescriptionDetail(prescriptionDetail)
                .takeTime(dto.getTakeTime())
                .mealContext(dto.getMealContext())
                .build();
    }
}
