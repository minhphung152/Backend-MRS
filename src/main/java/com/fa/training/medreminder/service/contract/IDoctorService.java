package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.doctor.DoctorProfileResponseDto;
import com.fa.training.medreminder.dto.doctor.DoctorRequestDto;
import com.fa.training.medreminder.dto.doctor.DoctorResponseDto;
import java.util.List;

public interface IDoctorService {

    ApiResponse<List<DoctorResponseDto>> findAll();

    ApiResponse<DoctorResponseDto> findById(Long id);

    ApiResponse<List<DoctorResponseDto>> findByDepartment(String department);

    ApiResponse<DoctorResponseDto> create(DoctorRequestDto doctorDto);

    ApiResponse<DoctorResponseDto> update(Long id, DoctorRequestDto doctorDto);

    ApiResponse<DoctorResponseDto> findByAccountId(Long accountId);

    ApiResponse<DoctorProfileResponseDto> getMyProfile(String username);
}
