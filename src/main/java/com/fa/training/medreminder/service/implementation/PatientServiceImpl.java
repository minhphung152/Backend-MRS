package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dal.contract.IDoctorDal;
import com.fa.training.medreminder.dal.contract.IPatientDal;
import com.fa.training.medreminder.dto.patient.PatientRequestDto;
import com.fa.training.medreminder.dto.patient.PatientResponseDto;
import com.fa.training.medreminder.dto.patient.PatientWithAccountDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.Patient;
import com.fa.training.medreminder.exception.DuplicateResourceException;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.PatientMapper;
import com.fa.training.medreminder.service.contract.IPatientService;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientServiceImpl implements IPatientService {
    
    @Autowired
    private IPatientDal patientDal;
    
    @Autowired
    private IDoctorDal doctorDal;
    
    @Autowired
    private IAccountDal accountDal;
    
    @Autowired
    private PatientMapper patientMapper;

    @Override
    public ApiResponse<List<PatientResponseDto>> findAll() {
        return ApiResponse.success(patientDal.getAllPatients().stream().map(patientMapper::toDto).toList());
    }

    @Override
    public ApiResponse<PatientResponseDto> findById(Long id) {
        Patient patient = patientDal.getPatientById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return ApiResponse.success(patientMapper.toDto(patient));
    }

    @Override
    public ApiResponse<List<PatientResponseDto>> findByDoctorId(Long doctorId) {
        return ApiResponse.success(patientDal.getPatientsByDoctor(doctorId).stream().map(patientMapper::toDto).toList());
    }

    @Override
    public ApiResponse<PatientResponseDto> create(PatientRequestDto patientDto) {
        Account account = accountDal.findById(patientDto.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with account id: " + patientDto.getAccountId()));
        
        if (patientDal.existsByAccountId(patientDto.getAccountId())) {
            throw new DuplicateResourceException("Account id " + patientDto.getAccountId() + " already assigned!");
        }
        
        Patient patient = patientMapper.toEntity(patientDto, account);
        return ApiResponse.success(patientMapper.toDto(patientDal.savePatient(patient)));
    }

    @Override
    public ApiResponse<PatientResponseDto> update(Long id, PatientRequestDto patientDto) {
        Patient patient = patientDal.getPatientById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        patient.setName(patientDto.getName());
        patient.setWeight(patientDto.getWeight());
        patient.setHeight(patientDto.getHeight());
        patient.setGender(patientDto.isGender());
        return ApiResponse.success("Patient updated successfully", patientMapper.toDto(patientDal.savePatient(patient)));
    }

    @Override
    public boolean assignDoctorToPatient(Long doctorId, Long patientId) {
        
        Doctor doctor = doctorDal.getDoctorById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with doctor id: " + doctorId));
        
        if (!patientDal.getPatientById(patientId).isPresent()) {
            throw new ResourceNotFoundException("Patient not found with patient id: " + patientId);
        }
        
        return patientDal.assignDoctorToPatient(doctor, patientId);
    }

    @Override
    public ApiResponse<PatientResponseDto> findByAccountId(Long accountId) {
        Patient patient = patientDal.getPatientByAccountId(accountId);
        return ApiResponse.success(patientMapper.toDto(patient));
    }

    @Override
    public ApiResponse<PatientResponseDto> findByUsername(String username) {
        Optional<Account> accountOpt = accountDal.findByUsername(username);
        if (accountOpt.isEmpty()) {
            return ApiResponse.error("Account not found");
        }

        Account account = accountOpt.get();
        Patient patient = patientDal.getPatientByAccountId(account.getId());

        PatientResponseDto dto = patientMapper.toDto(patient);

        return ApiResponse.success(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<PatientWithAccountDto>> findMyPatients(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        Doctor doctor = Optional.ofNullable(doctorDal.getDoctorByAccountId(account.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for account: " + username));

        List<PatientWithAccountDto> result = patientDal.getPatientsByDoctor(doctor.getId()).stream()
                .map(patient -> PatientWithAccountDto.builder()
                        .id(patient.getId())
                        .name(patient.getName())
                        .gender(patient.isGender())
                        .weight(patient.getWeight())
                        .height(patient.getHeight())
                        .accountId(patient.getAccount().getId())
                        .username(patient.getAccount().getUsername())
                        .email(patient.getAccount().getEmail())
                        .phoneNumber(patient.getAccount().getPhoneNumber())
                        .identityNumber(patient.getAccount().getIdentityNumber())
                        .dob(patient.getAccount().getDob())
                        .build())
                .toList();

        return ApiResponse.success("Patients retrieved successfully", result);
    }

    @Override
    public ApiResponse<List<PatientResponseDto>> findAvailableForDoctor(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        Doctor doctor = Optional.ofNullable(doctorDal.getDoctorByAccountId(account.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for account: " + username));

        List<PatientResponseDto> result = patientDal.findAvailableForDoctor(doctor.getId())
                .stream()
                .map(patientMapper::toDto)
                .toList();
        return ApiResponse.success("Patients retrieved successfully", result);
    }
}
