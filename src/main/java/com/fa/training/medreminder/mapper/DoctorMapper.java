package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.doctor.DoctorProfileResponseDto;
import com.fa.training.medreminder.dto.doctor.DoctorRequestDto;
import com.fa.training.medreminder.dto.doctor.DoctorResponseDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Doctor;
import org.springframework.stereotype.Component;

@Component
public class DoctorMapper {

    public DoctorResponseDto toDto(Doctor doctor) {
        if ((doctor) == null || doctor.getAccount() == null) {
            return null;
        }

        return DoctorResponseDto.builder()
                .id(doctor.getId())
                .accountId(doctor.getAccount().getId())
                .name(doctor.getName())
                .department(doctor.getDepartment())
                .build();
    }

    public DoctorProfileResponseDto toProfileDto(Doctor doctor) {
        if (doctor == null || doctor.getAccount() == null) {
            return null;
        }
        Account account = doctor.getAccount();
        return DoctorProfileResponseDto.builder()
                .doctorId(doctor.getId())
                .name(doctor.getName())
                .department(doctor.getDepartment())
                .accountId(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .phoneNumber(account.getPhoneNumber())
                .identityNumber(account.getIdentityNumber())
                .dob(account.getDob())
                .role(account.getRole() != null ? account.getRole().getName() : null)
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public Doctor toEntity(DoctorRequestDto doctorDto, Account account) {
        if (doctorDto == null) {
            return null;
        }
        return Doctor.builder()
                .name(doctorDto.getName())
                .department(doctorDto.getDepartment())
                .account(account)
                .build();
    }
}
