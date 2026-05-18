package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.patient.PatientRequestDto;
import com.fa.training.medreminder.dto.patient.PatientResponseDto;
import com.fa.training.medreminder.dto.patient.PatientWithAccountDto;
import com.fa.training.medreminder.dto.prescription.CreatePrescriptionDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.service.contract.IPatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
@Tag(name = "Patient", description = "Patient management")
public class PatientController {
    private final IPatientService patientService;


    @GetMapping
    public ApiResponse<List<PatientResponseDto>> getAll() {
        return patientService.findAll();
    }

    @GetMapping("/{id}")
    public ApiResponse<PatientResponseDto> getById(@PathVariable Long id) {
        return patientService.findById(id);
    }

    @GetMapping("/account/{id}")
    public ApiResponse<PatientResponseDto> getByAccountId(@PathVariable Long id) {
        return patientService.findByAccountId(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get my patient profile", description = "Patient retrieves their own profile using authentication info.")
    public ApiResponse<PatientResponseDto> getMyProfile(Authentication authentication) {
        return patientService.findByUsername(authentication.getName());
    }

    @GetMapping("/by-doctor/{doctorId}")
    public ApiResponse<List<PatientResponseDto>> getByDoctor(@PathVariable Long doctorId) {
        return patientService.findByDoctorId(doctorId);
    }

    @PostMapping
    public ApiResponse<PatientResponseDto> create(@RequestBody PatientRequestDto patientDto) {
        return patientService.create(patientDto);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<PatientResponseDto> update(@PathVariable Long id, @RequestBody PatientRequestDto patientDto) {
        return patientService.update(id, patientDto);
    }
    
    @GetMapping("/my-patients")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get my patients", description = "Doctor retrieves their own assigned patients with full personal info (joined with account table).")
    public ApiResponse<List<PatientWithAccountDto>> getMyPatients(Authentication authentication) {
        return patientService.findMyPatients(authentication.getName());
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get patients available for prescription", description = "Returns patients with no assigned doctor OR patients currently managed by the logged-in doctor.")
    public ApiResponse<List<PatientResponseDto>> getAvailableForDoctor(Authentication authentication) {
        return patientService.findAvailableForDoctor(authentication.getName());
    }

    @PatchMapping("/assign-doctor/{doctorId}/{patientId}")
    public ResponseEntity assignDoctorToPatient(@PathVariable Long doctorId, @PathVariable Long patientId) {
        boolean isSuccessful = patientService.assignDoctorToPatient(doctorId, patientId);
        return isSuccessful ? ResponseEntity.ok().build() : ResponseEntity.status(409).build();
    }




}
