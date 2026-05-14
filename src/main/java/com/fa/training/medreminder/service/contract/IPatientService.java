package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.patient.PatientRequestDto;
import com.fa.training.medreminder.dto.patient.PatientResponseDto;
import com.fa.training.medreminder.dto.patient.PatientWithAccountDto;
import java.util.List;

public interface IPatientService {

    ApiResponse<List<PatientResponseDto>> findAll();

    ApiResponse<PatientResponseDto> findById(Long id);

    ApiResponse<List<PatientResponseDto>> findByDoctorId(Long doctorId);

    ApiResponse<PatientResponseDto> create(PatientRequestDto patientDto);
    
    ApiResponse<PatientResponseDto> update(Long id, PatientRequestDto doctorDto);

    boolean assignDoctorToPatient(Long doctorId, Long patientId);

    ApiResponse<PatientResponseDto> findByAccountId(Long accountId);

    ApiResponse<PatientResponseDto> findByUsername(String username);

    ApiResponse<List<PatientResponseDto>> findAvailableForDoctor(String username);

    ApiResponse<List<PatientWithAccountDto>> findMyPatients(String username);
}
