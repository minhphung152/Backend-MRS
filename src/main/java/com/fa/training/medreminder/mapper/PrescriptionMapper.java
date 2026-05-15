package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.prescription.PrescriptionRequestDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Patient;
import com.fa.training.medreminder.entity.Prescription;
import org.springframework.stereotype.Component;

@Component
public class PrescriptionMapper {

    public PrescriptionResponseDto toDto(Prescription prescription) {
        if (prescription == null) {
            return null;
        }

        return PrescriptionResponseDto.builder()
                .id(prescription.getId())
                .name(prescription.getName())
                .doctorId(prescription.getDoctor() != null ? prescription.getDoctor().getId() : null)
                .patientId(prescription.getPatient() != null ? prescription.getPatient().getId() : null)
                .patientName(prescription.getPatient() != null ? prescription.getPatient().getName() : null)
                .diagnosis(prescription.getDiagnosis())
                .status(prescription.getStatus())
                .issueDate(prescription.getIssueDate())
                .note(prescription.getNote())
                .createdAt(prescription.getCreatedAt())
                .updatedAt(prescription.getUpdatedAt())
                .build();
    }

    public Prescription toEntity(PrescriptionRequestDto dto, Doctor doctor, Patient patient) {
        if (dto == null) {
            return null;
        }

        return Prescription.builder()
                .name(dto.getName())
                .doctor(doctor)
                .patient(patient)
                .diagnosis(dto.getDiagnosis())
                .status(dto.getStatus())
                .issueDate(dto.getIssueDate())
                .note(dto.getNote())
                .build();
    }
}
