package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.prescription.AddMedicineItemDto;
import com.fa.training.medreminder.dto.prescription.CreatePrescriptionDraftDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.service.contract.IPrescriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescription")
@RequiredArgsConstructor
@Tag(name = "Prescription", description = "Prescription management for doctors")
public class PrescriptionController {

    private final IPrescriptionService prescriptionService;

    @PostMapping("/draft")
    @Operation(summary = "Step 1 - Create a draft prescription", description = "Doctor creates a new prescription in DRAFT status. DoctorId is resolved from JWT token.")
    public ApiResponse<PrescriptionResponseDto> createDraft(
            @Valid @RequestBody CreatePrescriptionDraftDto dto,
            Authentication authentication) {
        return prescriptionService.createDraft(dto, authentication.getName());
    }

    @PostMapping("/{prescriptionId}/medicines")
    @Operation(summary = "Step 2 - Add medicines to prescription", description = "Doctor adds a list of medicines to the draft prescription. Each medicine creates a PrescriptionDetail with its MedicationSchedule entries.")
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> addMedicines(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody List<@Valid AddMedicineItemDto> medicines,
            Authentication authentication) {
        return prescriptionService.addMedicines(prescriptionId, medicines, authentication.getName());
    }

    @PatchMapping("/{prescriptionId}/assign-patient/{patientId}")
    @Operation(summary = "Step 3 - Assign patient and activate prescription", description = "Doctor assigns a patient to the prescription and changes status from DRAFT to ACTIVE.")
    public ApiResponse<PrescriptionResponseDto> assignPatient(
            @PathVariable Long prescriptionId,
            @PathVariable Long patientId,
            Authentication authentication) {
        return prescriptionService.assignPatient(prescriptionId, patientId, authentication.getName());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get my prescriptions", description = "Doctor retrieves their own prescriptions. DoctorId is resolved from JWT token, no need to pass it.")
    public ApiResponse<List<PrescriptionResponseDto>> getMyPrescriptions(Authentication authentication) {
        return prescriptionService.findMyPrescriptions(authentication.getName());
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get all prescriptions of a patient")
    public ApiResponse<List<PrescriptionResponseDto>> findAllByPatientId(
            @PathVariable Long patientId) {
        return prescriptionService.findByPatientId(patientId);
    }
}
