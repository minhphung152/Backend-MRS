package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.patient.PatientRequestDto;
import com.fa.training.medreminder.dto.patient.PatientResponseDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientResponseDto toDto(Patient patient) {
        if ((patient) == null || patient.getAccount() == null) {
            return null;
        }
        
        Long assignedDoctorId = patient.getAssignedDoctor() != null ? patient.getAssignedDoctor().getId() : null;

        return PatientResponseDto.builder()
                .id(patient.getId())
                .accountId(patient.getAccount().getId())
                .name(patient.getName())
                .gender(patient.isGender())
                .weight(patient.getWeight())
                .height(patient.getHeight())
                .assignedDoctorId(assignedDoctorId)
                .build();
    }

    public Patient toEntity(PatientRequestDto patientDto, Account account) {
        if (patientDto == null) {
            return null;
        }
        return Patient.builder()
                .name(patientDto.getName())
                .gender(patientDto.isGender())
                .weight(patientDto.getWeight())
                .height(patientDto.getHeight())
                .account(account)
                .build();
    }
}
