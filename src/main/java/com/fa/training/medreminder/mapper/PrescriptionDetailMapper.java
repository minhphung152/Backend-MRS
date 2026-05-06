package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailRequestDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.entity.Medicine;
import com.fa.training.medreminder.entity.Prescription;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PrescriptionDetailMapper {

    public PrescriptionDetailResponseDto toDto(PrescriptionDetail prescriptionDetail) {
        if (prescriptionDetail == null) {
            return null;
        }

        return PrescriptionDetailResponseDto.builder()
                .id(prescriptionDetail.getId())
                .prescriptionId(prescriptionDetail.getPrescription() != null ? prescriptionDetail.getPrescription().getId() : null)
                .medicineId(prescriptionDetail.getMedicine() != null ? prescriptionDetail.getMedicine().getId() : null)
                .dosage(prescriptionDetail.getDosage())
                .frequencyType(prescriptionDetail.getFrequencyType())
                .frequencyValues(prescriptionDetail.getFrequencyValues())
                .startDate(prescriptionDetail.getStartDate())
                .endDate(prescriptionDetail.getEndDate())
                .note(prescriptionDetail.getNote())
                .createdAt(prescriptionDetail.getCreatedAt())
                .build();
    }

    public PrescriptionDetailWithSchedulesResponseDto toDtoWithSchedules(PrescriptionDetail prescriptionDetail,
                                                                          List<MedicationScheduleResponseDto> schedules) {
        if (prescriptionDetail == null) {
            return null;
        }

        return PrescriptionDetailWithSchedulesResponseDto.builder()
                .id(prescriptionDetail.getId())
                .prescriptionId(prescriptionDetail.getPrescription() != null ? prescriptionDetail.getPrescription().getId() : null)
                .medicineId(prescriptionDetail.getMedicine() != null ? prescriptionDetail.getMedicine().getId() : null)
                .dosage(prescriptionDetail.getDosage())
                .frequencyType(String.valueOf(prescriptionDetail.getFrequencyType()))
                .frequencyValues(prescriptionDetail.getFrequencyValues())
                .startDate(prescriptionDetail.getStartDate())
                .endDate(prescriptionDetail.getEndDate())
                .note(prescriptionDetail.getNote())
                .createdAt(prescriptionDetail.getCreatedAt())
                .schedules(schedules)
                .build();
    }

    public PrescriptionDetail toEntity(PrescriptionDetailRequestDto dto, Prescription prescription, Medicine medicine) {
        if (dto == null) {
            return null;
        }

        return PrescriptionDetail.builder()
                .prescription(prescription)
                .medicine(medicine)
                .dosage(dto.getDosage())
                .frequencyType(dto.getFrequencyType())
                .frequencyValues(dto.getFrequencyValues())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .note(dto.getNote())
                .build();
    }
}
