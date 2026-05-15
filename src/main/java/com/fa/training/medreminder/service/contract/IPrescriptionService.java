package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.prescription.AddMedicineItemDto;
import com.fa.training.medreminder.dto.prescription.CreatePrescriptionDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionFullDetailDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.dto.prescription.UpdatePrescriptionDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.entity.enums.PrescriptionStatus;

import java.util.List;

public interface IPrescriptionService {

    ApiResponse<List<PrescriptionResponseDto>> createPrescription(CreatePrescriptionDto dto, String username);

    ApiResponse<PrescriptionResponseDto> updateStatus(Long prescriptionId, PrescriptionStatus status, String username);

    ApiResponse<PrescriptionResponseDto> updatePrescription(Long prescriptionId, UpdatePrescriptionDto dto, String username);

    ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> addMedicines(Long prescriptionId,
                                                                               List<AddMedicineItemDto> medicines,
                                                                               String username);

    ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> updateMedicines(Long prescriptionId,
                                                                                   List<AddMedicineItemDto> medicines,
                                                                                   String username);

    ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetail(Long prescriptionId);

    ApiResponse<List<PrescriptionResponseDto>> findByDoctorid(Long doctorId);

    ApiResponse<List<PrescriptionResponseDto>> findMyPrescriptions(String username);

    ApiResponse<List<PrescriptionResponseDto>> findByPatientId(Long patientId);

    ApiResponse<Void> deletePrescription(Long prescriptionId, String username);
}
