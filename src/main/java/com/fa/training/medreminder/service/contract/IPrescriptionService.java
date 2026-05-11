package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.prescription.AddMedicineItemDto;
import com.fa.training.medreminder.dto.prescription.CreatePrescriptionDraftDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionFullDetailDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;

import java.util.List;

public interface IPrescriptionService {

    ApiResponse<PrescriptionResponseDto> createDraft(CreatePrescriptionDraftDto dto, String username);

    ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetail(Long prescriptionId);

    ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> addMedicines(Long prescriptionId,
                                                                               List<AddMedicineItemDto> medicines,
                                                                               String username);

    ApiResponse<List<PrescriptionResponseDto>> assignPatients(Long prescriptionId, List<Long> patientIds, String username);

    ApiResponse<List<PrescriptionResponseDto>> findByDoctorid(Long doctorId);

    ApiResponse<List<PrescriptionResponseDto>> findMyPrescriptions(String username);

    ApiResponse<List<PrescriptionResponseDto>> findByPatientId(Long patientId);
}
