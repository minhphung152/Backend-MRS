package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dal.contract.IDoctorDal;
import com.fa.training.medreminder.dto.doctor.DoctorProfileResponseDto;
import com.fa.training.medreminder.dto.doctor.DoctorRequestDto;
import com.fa.training.medreminder.dto.doctor.DoctorResponseDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.exception.DuplicateResourceException;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.DoctorMapper;
import com.fa.training.medreminder.service.contract.IDoctorService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DoctorServiceImpl implements IDoctorService {

    @Autowired
    private IDoctorDal doctorDal;

    @Autowired
    private IAccountDal accountDal;

    @Autowired
    private DoctorMapper doctorMapper;

    @Override
    public ApiResponse<List<DoctorResponseDto>> findAll() {
        return ApiResponse.success(doctorDal.getAllDoctors().stream().map(doctorMapper::toDto).toList());
    }

    @Override
    public ApiResponse<DoctorResponseDto> findById(Long id) {
        Doctor doctor = doctorDal.getDoctorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return ApiResponse.success(doctorMapper.toDto(doctor));
    }

    @Override
    public ApiResponse<List<DoctorResponseDto>> findByDepartment(String department) {
        return ApiResponse.success(doctorDal.getDoctorsByDepartment(department).stream().map(doctorMapper::toDto).toList());
    }

    @Override
    public ApiResponse<DoctorResponseDto> create(DoctorRequestDto doctorDto) {
        Account account = accountDal.findById(doctorDto.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with account id: " + doctorDto.getAccountId()));
        
        if (doctorDal.existsByAccountId(doctorDto.getAccountId())) {
            throw new DuplicateResourceException("Account id " + doctorDto.getAccountId() + " already assigned!");
        }
        
        Doctor doctor = doctorMapper.toEntity(doctorDto, account);
        return ApiResponse.success("Doctor created successfully", doctorMapper.toDto(doctorDal.saveDoctor(doctor)));
    }

    @Override
    public ApiResponse<DoctorResponseDto> update(Long id, DoctorRequestDto doctorDto) {
        Doctor doctor = doctorDal.getDoctorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        doctor.setName(doctorDto.getName());
        doctor.setDepartment(doctorDto.getDepartment());
        return ApiResponse.success("Doctor updated successfully", doctorMapper.toDto(doctorDal.saveDoctor(doctor)));
    }

    @Override
    public ApiResponse<DoctorResponseDto> findByAccountId(Long accountId) {
        Doctor doctor = doctorDal.getDoctorByAccountId(accountId);
        return ApiResponse.success(doctorMapper.toDto(doctor));
    }

    @Override
    public ApiResponse<DoctorProfileResponseDto> getMyProfile(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        Doctor doctor = doctorDal.getDoctorByAccountId(account.getId());
        if (doctor == null) {
            throw new ResourceNotFoundException("Doctor profile not found for account: " + username);
        }
        return ApiResponse.success(doctorMapper.toProfileDto(doctor));
    }
}
