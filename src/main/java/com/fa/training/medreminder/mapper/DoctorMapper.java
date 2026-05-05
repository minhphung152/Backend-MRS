package com.fa.training.medreminder.mapper;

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
