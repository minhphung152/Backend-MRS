package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.prescription.*;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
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

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Step 1 - Create prescriptions", description = "Doctor creates a prescription for one or more patients at once. Each patient gets their own prescription record. Status is set to DRAFT.")
    public ApiResponse<List<PrescriptionResponseDto>> createPrescription(
            @Valid @RequestBody CreatePrescriptionDto dto,
            Authentication authentication) {
        return prescriptionService.createPrescription(dto, authentication.getName());
    }

    @PostMapping("/patient")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Step 1 - Create prescriptions", description = "Patient creates a prescription for one or more patients at once. Each patient gets their own prescription record. Status is set to DRAFT.")
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> createPrescriptionByPatient(
            @Valid @RequestBody CreatePrescriptionPatientDto dto,
            Authentication authentication) {
        return prescriptionService.createPrescriptionByPatient(dto, authentication.getName());
    }

    @PostMapping("/{prescriptionId}/medicines")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Step 2 - Add medicines to prescription", description = "Doctor adds a list of medicines to the prescription. Each medicine creates a PrescriptionDetail with its MedicationSchedule entries.")
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> addMedicines(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody List<@Valid AddMedicineItemDto> medicines,
            Authentication authentication) {
        return prescriptionService.addMedicines(prescriptionId, medicines, authentication.getName());
    }

    @PatchMapping("/{prescriptionId}/status")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update prescription status", description = "Allowed values: DRAFT, ACTIVE, COMPLETED, CANCELLED")
    public ApiResponse<PrescriptionResponseDto> updateStatus(
            @PathVariable Long prescriptionId,
            @RequestBody PrescriptionStatus status,
            Authentication authentication) {
        return prescriptionService.updateStatus(prescriptionId, status, authentication.getName());
    }


    @GetMapping("/{prescriptionId}")
    @Operation(summary = "Get full detail of a prescription", description = "Returns prescription info with doctor name, patient name, medicine names, dosages, and schedules — all IDs are resolved to names for display.")
    public ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetail(
            @PathVariable Long prescriptionId) {
        return prescriptionService.getPrescriptionDetail(prescriptionId);
    }

    @GetMapping("/patient-detail/{prescriptionId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetailForPatient(
            @PathVariable Long prescriptionId,
            Authentication authentication
    ) {
        return prescriptionService.getPrescriptionDetailForPatient(
                prescriptionId,
                authentication.getName()
        );
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get my prescriptions", description = "Doctor retrieves their own prescriptions. DoctorId is resolved from JWT token.")
    public ApiResponse<List<PrescriptionResponseDto>> getMyPrescriptions(Authentication authentication) {
        return prescriptionService.findMyPrescriptions(authentication.getName());
    }

    @GetMapping("/my/patient/{patientId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(
            summary = "Get my prescriptions for a specific patient",
            description = "Doctor retrieves all prescriptions they created for a specific patient. DoctorId resolved from JWT token."
    )
    public ApiResponse<List<PrescriptionResponseDto>> getMyPrescriptionsByPatient(
            @PathVariable Long patientId,
            Authentication authentication) {
        return prescriptionService.findMyPrescriptionsByPatient(authentication.getName(), patientId);
    }

    @GetMapping("/patientmy")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get my prescriptions", description = "Patient retrieves their own prescriptions. DoctorId is resolved from JWT token.")
    public ApiResponse<List<PrescriptionResponseDto>> getMyPrescriptionsPatient(Authentication authentication) {
        return prescriptionService.findMyPrescriptionsOfPatient(authentication.getName());
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get all prescriptions of a patient")
    public ApiResponse<List<PrescriptionResponseDto>> findAllByPatientId(
            @PathVariable Long patientId) {
        return prescriptionService.findByPatientId(patientId);
    }

    @PutMapping("/{prescriptionId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update prescription info", description = "Update name, diagnosis, issueDate, note. Only the owning doctor can update.")
    public ApiResponse<PrescriptionResponseDto> updatePrescription(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody UpdatePrescriptionDto dto,
            Authentication authentication) {
        return prescriptionService.updatePrescription(prescriptionId, dto, authentication.getName());
    }

    @PutMapping("/patient/update/{prescriptionId}")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<Void> updatePrescriptionByPatient(
            @PathVariable Long prescriptionId,
            @RequestBody UpdatePrescriptionDto request,
            Authentication authentication
    ) {
        return prescriptionService.updatePrescriptionByPatient(
                prescriptionId,
                request,
                authentication.getName()

        );
    }

    @PutMapping("/patient/{prescriptionId}/medicines")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<Void> updateMedicinesByPatient(
            @PathVariable Long prescriptionId,
            @RequestBody List<AddMedicineItemDto> requests,
            Authentication authentication
    ) {
        return prescriptionService.updateMedicinesByPatient(
                        prescriptionId,
                        requests,
                        authentication.getName());
    }

    @PutMapping("/{prescriptionId}/medicines")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update medicines in prescription", description = "Replaces all existing medicines and schedules with the new list. Same format as adding medicines.")
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> updateMedicines(
            @PathVariable Long prescriptionId,
            @Valid @RequestBody List<@Valid AddMedicineItemDto> medicines,
            Authentication authentication) {
        return prescriptionService.updateMedicines(prescriptionId, medicines, authentication.getName());
    }

    @DeleteMapping("/{prescriptionId}")
    @PreAuthorize("hasAnyRole('DOCTOR')")
    @Operation(summary = "Delete prescription", description = "Deletes the prescription and all related details and schedules. Only allowed when status is DRAFT or CANCELLED.")
    public ApiResponse<Void> deletePrescription(
            @PathVariable Long prescriptionId,
            Authentication authentication) {
        return prescriptionService.deletePrescription(prescriptionId, authentication.getName());
    }

    @DeleteMapping("/delete_patient/{prescriptionId}")
    @PreAuthorize("hasAnyRole( 'PATIENT')")
    @Operation(summary = "Delete prescription", description = "Deletes the prescription and all related details and schedules. Only allowed when status is DRAFT or CANCELLED.")
    public ApiResponse<Void> deletePrescriptionByPatient(
            @PathVariable Long prescriptionId,
            Authentication authentication) {
        return prescriptionService.deletePrescriptionByPatient(prescriptionId, authentication.getName());
    }

}
