package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dal.contract.*;
import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import com.fa.training.medreminder.dto.prescription.*;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.entity.*;
import com.fa.training.medreminder.entity.enums.FrequencyType;
import com.fa.training.medreminder.entity.enums.MealContext;
import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.*;
import com.fa.training.medreminder.repository.contract.IMedicineRepository;
import com.fa.training.medreminder.service.contract.IMedicationCalendarService;
import com.fa.training.medreminder.service.contract.INotificationService;
import com.fa.training.medreminder.service.contract.IPrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl implements IPrescriptionService {

    private final IPrescriptionDal prescriptionDal;
    private final IPrescriptionDetailDal prescriptionDetailDal;
    private final IMedicationScheduleDal medicationScheduleDal;
    private final IAccountDal accountDal;
    private final IDoctorDal doctorDal;
    private final IPatientDal patientDal;
    private final IMedicineRepository medicineRepository;
    private final PrescriptionMapper prescriptionMapper;
    private final PrescriptionDetailMapper prescriptionDetailMapper;
    private final MedicationScheduleMapper medicationScheduleMapper;
    private final IMedicationCalendarService medicationCalendarService;
    private final INotificationService notificationService;

    @Override
    @Transactional
    public ApiResponse<List<PrescriptionResponseDto>> createPrescription(CreatePrescriptionDto dto, String username) {
        Doctor doctor = resolveDoctor(username);
        LocalDate issueDate = dto.getIssueDate() != null ? dto.getIssueDate() : LocalDate.now();

        List<PrescriptionResponseDto> result = dto.getPatientIds().stream().map(patientId -> {
            Patient patient = patientDal.getPatientById(patientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

            Prescription prescription = Prescription.builder()
                    .name(dto.getName())
                    .doctor(doctor)
                    .patient(patient)
                    .diagnosis(dto.getDiagnosis())
                    .status(PrescriptionStatus.DRAFT)
                    .issueDate(issueDate)
                    .note(dto.getNote())
                    .build();

            return prescriptionMapper.toDto(prescriptionDal.save(prescription));
        }).toList();

        return ApiResponse.success("Prescriptions created successfully", result);
    }

    @Override
    @Transactional
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> createPrescriptionByPatient(CreatePrescriptionPatientDto dto, String username) {
        Patient patient = resolvePatient(username);
        LocalDate issueDate = dto.getIssueDate() != null ? dto.getIssueDate() : LocalDate.now();

        Prescription prescription = Prescription.builder()
                .name(dto.getName())
                .doctor(null)
                .patient(patient)
                .diagnosis(dto.getNote())
                .status(PrescriptionStatus.ACTIVE)
                .issueDate(issueDate)
                .note(dto.getNote())
                .build();

        Prescription savedPrescription = prescriptionDal.save(prescription);

        List<PrescriptionDetailWithSchedulesResponseDto> result =
                saveMedicineItems(savedPrescription, dto.getItems());

        // Generate calendars once after all medicines are saved
        List<PrescriptionDetail> allDetails = prescriptionDetailDal.findByPrescriptionId(savedPrescription.getId());
        for (PrescriptionDetail detail : allDetails) {
            List<MedicationSchedule> schedules = medicationScheduleDal.findByPrescriptionDetailId(detail.getId());
            detail.setMedicationSchedules(schedules);
        }
        medicationCalendarService.generateCalendarsForPrescription(allDetails);

        return ApiResponse.success("Prescription created successfully", result);
    }

    private List<PrescriptionDetailWithSchedulesResponseDto> saveMedicineItems(
            Prescription prescription,
            List<AddMedicineItemDto> medicines
    ) {
        List<PrescriptionDetailWithSchedulesResponseDto> result = new ArrayList<>();

        for (AddMedicineItemDto item : medicines) {
            Medicine medicine = medicineRepository.findByDavId(item.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with id: " + item.getMedicineId()
                    ));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .dosage(item.getDosage())
                    .frequencyType(FrequencyType.valueOf(item.getFrequencyType()))
                    .frequencyValues(item.getFrequencyValues())
                    .startDate(item.getStartDate())
                    .endDate(item.getEndDate())
                    .note(item.getNote())
                    .build();

            PrescriptionDetail savedDetail = prescriptionDetailDal.save(detail);

            List<MedicationScheduleResponseDto> scheduleResponses = new ArrayList<>();

            for (MedicineScheduleItemDto scheduleItem : item.getSchedules()) {
                MedicationSchedule schedule = MedicationSchedule.builder()
                        .prescriptionDetail(savedDetail)
                        .takeTime(scheduleItem.getTakeTime())
                        .mealContext(MealContext.valueOf(scheduleItem.getMealContext()))
                        .build();

                MedicationSchedule savedSchedule = medicationScheduleDal.save(schedule);
                scheduleResponses.add(medicationScheduleMapper.toDto(savedSchedule));
            }

            result.add(prescriptionDetailMapper.toDtoWithSchedules(savedDetail, scheduleResponses));
        }

        return result;
    }


    @Override
    @Transactional
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> addMedicines(Long prescriptionId,
                                                                                      List<AddMedicineItemDto> medicines,
                                                                                      String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        List<PrescriptionDetailWithSchedulesResponseDto> result = new ArrayList<>();

        for (AddMedicineItemDto item : medicines) {
            Medicine medicine = medicineRepository.findByDavId(item.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + item.getMedicineId()));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .dosage(item.getDosage())
                    .frequencyType(FrequencyType.valueOf(item.getFrequencyType()))
                    .frequencyValues(item.getFrequencyValues())
                    .startDate(item.getStartDate())
                    .endDate(item.getEndDate())
                    .note(item.getNote())
                    .build();

            PrescriptionDetail savedDetail = prescriptionDetailDal.save(detail);

            List<MedicationScheduleResponseDto> scheduleResponses = new ArrayList<>();
            for (MedicineScheduleItemDto scheduleItem : item.getSchedules()) {
                MedicationSchedule schedule = MedicationSchedule.builder()
                        .prescriptionDetail(savedDetail)
                        .takeTime(scheduleItem.getTakeTime())
                        .mealContext(MealContext.valueOf(scheduleItem.getMealContext()))
                        .build();

                MedicationSchedule savedSchedule = medicationScheduleDal.save(schedule);
                scheduleResponses.add(medicationScheduleMapper.toDto(savedSchedule));
            }

            result.add(prescriptionDetailMapper.toDtoWithSchedules(savedDetail, scheduleResponses));
        }

        return ApiResponse.success("Medicines added successfully", result);
    }

    @Override
    @Transactional
    public ApiResponse<Void> updateMedicinesByPatient(
            Long prescriptionId,
            List<AddMedicineItemDto> requests,
            String username
    ) {
        Patient patient = resolvePatient(username);

        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        if (prescription.getPatient() == null ||
                !prescription.getPatient().getId().equals(patient.getId())) {
            throw new ResourceNotFoundException(
                    "Prescription not found with id: " + prescriptionId
            );
        }

        // Patient chỉ sửa được đơn tự tạo
        if (prescription.getDoctor() != null) {
            throw new IllegalStateException(
                    "Patient cannot update prescription created by doctor"
            );
        }

        // Xóa schedules cũ
        List<PrescriptionDetail> oldDetails =
                prescriptionDetailDal.findByPrescriptionId(prescriptionId);

        for (PrescriptionDetail detail : oldDetails) {
            medicationScheduleDal.deleteByPrescriptionDetailId(detail.getId());
        }

        // Xóa detail cũ
        prescriptionDetailDal.deleteByPrescriptionId(prescriptionId);

        // Thêm detail mới
        for (AddMedicineItemDto request : requests) {

            Medicine medicine = medicineRepository.findByDavId(request.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with davId: " + request.getMedicineId()
                    ));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .dosage(request.getDosage())
                    .frequencyType(FrequencyType.valueOf(request.getFrequencyType()))
                    .frequencyValues(request.getFrequencyValues())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .note(request.getNote())
                    .build();

            PrescriptionDetail savedDetail = prescriptionDetailDal.save(detail);

            if (request.getSchedules() != null) {
                for (MedicineScheduleItemDto scheduleRequest : request.getSchedules()) {

                    MedicationSchedule schedule = MedicationSchedule.builder()
                            .prescriptionDetail(savedDetail)
                            .takeTime(scheduleRequest.getTakeTime())
                            .mealContext(
                                    MealContext.valueOf(scheduleRequest.getMealContext())
                            )
                            .build();

                    medicationScheduleDal.save(schedule);
                }
            }
        }
        if (prescription.getStatus() == PrescriptionStatus.ACTIVE) {

            medicationCalendarService
                    .cancelFutureSchedulesForPrescription(prescriptionId);

            regenerateCalendarsForPrescription(prescription);
        }
        return ApiResponse.success(
                "Prescription medicines updated successfully",
                null
        );
    }

    @Override
    @Transactional
    public ApiResponse<PrescriptionResponseDto> updateStatus(Long prescriptionId, PrescriptionStatus status, String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        PrescriptionStatus oldStatus = prescription.getStatus();

        if (status == PrescriptionStatus.CANCELLED || status == PrescriptionStatus.COMPLETED) {
            medicationCalendarService.cancelFutureSchedulesForPrescription(prescriptionId);
        }

        prescription.setStatus(status);
        Prescription saved = prescriptionDal.save(prescription);

        if (oldStatus == PrescriptionStatus.DRAFT && status == PrescriptionStatus.ACTIVE) {

            List<PrescriptionDetail> memoryDetails = prescriptionDetailDal.findByPrescriptionId(saved.getId());
            for (PrescriptionDetail detail : memoryDetails) {
                List<MedicationSchedule> memorySchedules = medicationScheduleDal.findByPrescriptionDetailId(detail.getId());
                detail.setMedicationSchedules(memorySchedules);
            }

            // Generate calendar schedules - pass details directly, don't mutate the managed entity
            medicationCalendarService.generateCalendarsForPrescription(memoryDetails);

            // Send the new prescription alert to the patient
            notificationService.notifyPatientOfNewPrescription(saved.getPatient(), saved, doctor);
        }

        return ApiResponse.success("Prescription status updated to " + status, prescriptionMapper.toDto(saved));
    }

    public void updateStatusByPatient(
            Long prescriptionId,
            PrescriptionStatus status,
            String username
    ) {
        Patient patient = resolvePatient(username);

        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        if (prescription.getPatient() == null ||
                !prescription.getPatient().getId().equals(patient.getId())) {
            throw new ResourceNotFoundException(
                    "Prescription not found with id: " + prescriptionId
            );
        }

        if (prescription.getDoctor() != null) {
            throw new IllegalStateException(
                    "Patient cannot update status of prescription created by doctor"
            );
        }

        PrescriptionStatus oldStatus = prescription.getStatus();

        if (status == PrescriptionStatus.CANCELLED || status == PrescriptionStatus.COMPLETED) {
            medicationCalendarService.cancelFutureSchedulesForPrescription(prescriptionId);
        }

        prescription.setStatus(status);
        Prescription saved = prescriptionDal.save(prescription);

        if (status == PrescriptionStatus.ACTIVE) {
            List<PrescriptionDetail> memoryDetails =
                    prescriptionDetailDal.findByPrescriptionId(saved.getId());

            for (PrescriptionDetail detail : memoryDetails) {
                List<MedicationSchedule> memorySchedules =
                        medicationScheduleDal.findByPrescriptionDetailId(detail.getId());
                detail.setMedicationSchedules(memorySchedules);
            }

            medicationCalendarService.generateCalendarsForPrescription(memoryDetails);
        }

        ApiResponse.success(
                "Prescription status updated to " + status,
                prescriptionMapper.toDto(saved)
        );
    }

    @Override
    public ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetailForPatient(
            Long prescriptionId,
            String username
    ) {
        Patient loggedInPatient = resolvePatient(username);

        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        if (prescription.getPatient() == null ||
                !prescription.getPatient().getId().equals(loggedInPatient.getId())) {
            throw new ResourceNotFoundException(
                    "Prescription not found with id: " + prescriptionId
            );
        }

        Doctor doctor = prescription.getDoctor();
        Patient patient = prescription.getPatient();

        PrescriptionFullDetailDto.DoctorInfo doctorInfo = null;
        if (doctor != null) {
            doctorInfo = PrescriptionFullDetailDto.DoctorInfo.builder()
                    .id(doctor.getId())
                    .name(doctor.getName())
                    .department(doctor.getDepartment())
                    .build();
        }

        PrescriptionFullDetailDto.PatientInfo patientInfo = PrescriptionFullDetailDto.PatientInfo.builder()
                .id(patient.getId())
                .name(patient.getName())
                .gender(patient.isGender())
                .weight(patient.getWeight())
                .height(patient.getHeight())
                .build();

        List<PrescriptionDetail> details =
                prescriptionDetailDal.findByPrescriptionId(prescriptionId);

        List<PrescriptionFullDetailDto.MedicineDetailItem> medicineItems =
                details.stream().map(detail -> {
                    Medicine medicine = detail.getMedicine();

                    List<MedicationScheduleResponseDto> schedules =
                            medicationScheduleDal
                                    .findByPrescriptionDetailId(detail.getId())
                                    .stream()
                                    .map(medicationScheduleMapper::toDto)
                                    .toList();

                    return PrescriptionFullDetailDto.MedicineDetailItem.builder()
                            .detailId(detail.getId())
                            .medicineId(medicine.getId())
                            .medicineDavId(medicine.getDavId())
                            .medicineName(medicine.getName())
                            .activeIngredient(medicine.getActiveIngredient())
                            .strength(medicine.getStrength())
                            .dosageForm(medicine.getDosageForm())
                            .dosage(detail.getDosage())
                            .frequencyType(detail.getFrequencyType().name())
                            .frequencyValues(detail.getFrequencyValues())
                            .startDate(detail.getStartDate())
                            .endDate(detail.getEndDate())
                            .note(detail.getNote())
                            .createdAt(detail.getCreatedAt())
                            .schedules(schedules)
                            .build();
                }).toList();

        PrescriptionFullDetailDto dto = PrescriptionFullDetailDto.builder()
                .id(prescription.getId())
                .name(prescription.getName())
                .diagnosis(prescription.getDiagnosis())
                .status(prescription.getStatus())
                .issueDate(prescription.getIssueDate())
                .note(prescription.getNote())
                .createdAt(prescription.getCreatedAt())
                .updatedAt(prescription.getUpdatedAt())
                .doctor(doctorInfo) // patient tự tạo thì null
                .patient(patientInfo)
                .medicines(medicineItems)
                .build();

        return ApiResponse.success(
                "Prescription detail retrieved successfully",
                dto
        );
    }


    @Override
    public ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetail(Long prescriptionId) {
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        Doctor doctor = prescription.getDoctor();
        Patient patient = prescription.getPatient();

        PrescriptionFullDetailDto.DoctorInfo doctorInfo = null;
        if (doctor != null) {
            doctorInfo = PrescriptionFullDetailDto.DoctorInfo.builder()
                    .id(doctor.getId())
                    .name(doctor.getName())
                    .department(doctor.getDepartment())
                    .build();
        }

        PrescriptionFullDetailDto.PatientInfo patientInfo = null;
        if (patient != null) {
            patientInfo = PrescriptionFullDetailDto.PatientInfo.builder()
                    .id(patient.getId())
                    .name(patient.getName())
                    .gender(patient.isGender())
                    .weight(patient.getWeight())
                    .height(patient.getHeight())
                    .build();
        }

        List<PrescriptionDetail> details = prescriptionDetailDal.findByPrescriptionId(prescriptionId);

        List<PrescriptionFullDetailDto.MedicineDetailItem> medicineItems = details.stream()
                .map(detail -> {
                    Medicine medicine = detail.getMedicine();

                    List<MedicationScheduleResponseDto> schedules = medicationScheduleDal
                            .findByPrescriptionDetailId(detail.getId())
                            .stream()
                            .map(medicationScheduleMapper::toDto)
                            .toList();

                    return PrescriptionFullDetailDto.MedicineDetailItem.builder()
                            .detailId(detail.getId())
                            .medicineId(medicine.getId())
                            .medicineDavId(medicine.getDavId())
                            .medicineName(medicine.getName())
                            .activeIngredient(medicine.getActiveIngredient())
                            .strength(medicine.getStrength())
                            .dosageForm(medicine.getDosageForm())
                            .dosage(detail.getDosage())
                            .frequencyType(detail.getFrequencyType().name())
                            .frequencyValues(detail.getFrequencyValues())
                            .startDate(detail.getStartDate())
                            .endDate(detail.getEndDate())
                            .note(detail.getNote())
                            .createdAt(detail.getCreatedAt())
                            .schedules(schedules)
                            .build();
                })
                .toList();

        PrescriptionFullDetailDto dto = PrescriptionFullDetailDto.builder()
                .id(prescription.getId())
                .name(prescription.getName())
                .diagnosis(prescription.getDiagnosis())
                .status(prescription.getStatus())
                .issueDate(prescription.getIssueDate())
                .note(prescription.getNote())
                .createdAt(prescription.getCreatedAt())
                .updatedAt(prescription.getUpdatedAt())
                .doctor(doctorInfo)
                .patient(patientInfo)
                .medicines(medicineItems)
                .build();

        return ApiResponse.success("Prescription detail retrieved successfully", dto);
    }

    @Override
    public ApiResponse<List<PrescriptionResponseDto>> findByDoctorid(Long doctorId) {
        List<PrescriptionResponseDto> responseList = prescriptionDal.findByDoctorId(doctorId).stream()
                .map(prescriptionMapper::toDto)
                .toList();
        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    public ApiResponse<List<PrescriptionResponseDto>> findMyPrescriptions(String username) {
        Doctor doctor = resolveDoctor(username);
        List<PrescriptionResponseDto> responseList = prescriptionDal.findByDoctorId(doctor.getId()).stream()
                .map(prescriptionMapper::toDto)
                .toList();
        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    public ApiResponse<List<PrescriptionResponseDto>> findMyPrescriptionsOfPatient(String username) {
        Patient patient = resolvePatient(username);
        List<PrescriptionResponseDto> responseList = prescriptionDal.findByPatientId(patient.getId()).stream()
                .map(prescriptionMapper::toDto)
                .toList();
        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    public ApiResponse<List<PrescriptionResponseDto>> findByPatientId(Long patientId) {
        patientDal.getPatientById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<PrescriptionResponseDto> responseList = prescriptionDal.findByPatientId(patientId).stream()
                .map(prescriptionMapper::toDto)
                .toList();

        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    public ApiResponse<List<PrescriptionResponseDto>> findMyPrescriptionsByPatient(String username, Long patientId) {
        Doctor doctor = resolveDoctor(username);

        patientDal.getPatientById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<PrescriptionResponseDto> responseList = prescriptionDal
                .findByDoctorIdAndPatientId(doctor.getId(), patientId)
                .stream()
                .map(prescriptionMapper::toDto)
                .toList();

        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    @Transactional
    public ApiResponse<PrescriptionResponseDto> updatePrescription(Long prescriptionId, UpdatePrescriptionDto dto, String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        prescription.setName(dto.getName());
        prescription.setDiagnosis(dto.getDiagnosis());
        prescription.setIssueDate(dto.getIssueDate());
        prescription.setNote(dto.getNote());

        return ApiResponse.success("Prescription updated successfully", prescriptionMapper.toDto(prescriptionDal.save(prescription)));
    }


    @Override
    @Transactional
    public ApiResponse<Void> updatePrescriptionByPatient(Long prescriptionId, UpdatePrescriptionDto request, String username) {
        Patient patient = resolvePatient(username);

        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        if (prescription.getPatient() == null ||
                !prescription.getPatient().getId().equals(patient.getId())) {
            throw new ResourceNotFoundException(
                    "Prescription not found with id: " + prescriptionId
            );
        }

        if (prescription.getDoctor() != null) {
            throw new IllegalStateException(
                    "Patient cannot update prescription created by doctor"
            );
        }

        if (request.getName() != null) {
            prescription.setName(request.getName());
        }

        if (request.getDiagnosis() != null) {
            prescription.setDiagnosis(request.getDiagnosis());
        }

        if (request.getIssueDate() != null) {
            prescription.setIssueDate(request.getIssueDate());
        }

        if (request.getNote() != null) {
            prescription.setNote(request.getNote());
        }

        prescriptionDal.save(prescription);

        return ApiResponse.success("Prescription updated successfully", null);
    }

    @Override
    @Transactional
    public ApiResponse<List<PrescriptionDetailWithSchedulesResponseDto>> updateMedicines(Long prescriptionId,
                                                                                         List<AddMedicineItemDto> medicines,
                                                                                         String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        List<PrescriptionDetail> existingDetails = prescriptionDetailDal.findByPrescriptionId(prescriptionId);
        for (PrescriptionDetail detail : existingDetails) {
            medicationScheduleDal.deleteByPrescriptionDetailId(detail.getId());
        }
        prescriptionDetailDal.deleteByPrescriptionId(prescriptionId);

        List<PrescriptionDetailWithSchedulesResponseDto> result = new ArrayList<>();

        for (AddMedicineItemDto item : medicines) {
            Medicine medicine = medicineRepository.findByDavId(item.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + item.getMedicineId()));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .dosage(item.getDosage())
                    .frequencyType(FrequencyType.valueOf(item.getFrequencyType()))
                    .frequencyValues(item.getFrequencyValues())
                    .startDate(item.getStartDate())
                    .endDate(item.getEndDate())
                    .note(item.getNote())
                    .build();

            PrescriptionDetail savedDetail = prescriptionDetailDal.save(detail);

            List<MedicationScheduleResponseDto> scheduleResponses = new ArrayList<>();
            for (MedicineScheduleItemDto scheduleItem : item.getSchedules()) {
                MedicationSchedule schedule = MedicationSchedule.builder()
                        .prescriptionDetail(savedDetail)
                        .takeTime(scheduleItem.getTakeTime())
                        .mealContext(MealContext.valueOf(scheduleItem.getMealContext()))
                        .build();

                MedicationSchedule savedSchedule = medicationScheduleDal.save(schedule);
                scheduleResponses.add(medicationScheduleMapper.toDto(savedSchedule));
            }

            result.add(prescriptionDetailMapper.toDtoWithSchedules(savedDetail, scheduleResponses));
        }

        return ApiResponse.success("Medicines updated successfully", result);
    }

    @Override
    @Transactional
    public ApiResponse<Void> deletePrescription(Long prescriptionId, String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        if (prescription.getStatus() != PrescriptionStatus.DRAFT && prescription.getStatus() != PrescriptionStatus.CANCELLED) {
            throw new IllegalStateException("Only prescriptions with status DRAFT or CANCELLED can be deleted");
        }

        List<PrescriptionDetail> details = prescriptionDetailDal.findByPrescriptionId(prescriptionId);
        for (PrescriptionDetail detail : details) {
            medicationScheduleDal.deleteByPrescriptionDetailId(detail.getId());
        }
        prescriptionDetailDal.deleteByPrescriptionId(prescriptionId);
        prescriptionDal.deleteById(prescriptionId);

        return ApiResponse.success("Prescription deleted successfully", null);
    }


    @Override
    @Transactional
    public ApiResponse<Void> deletePrescriptionByPatient(Long prescriptionId, String username) {
        Patient patient = resolvePatient(username);

        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prescription not found with id: " + prescriptionId
                ));

        Long prescriptionPatientId = prescription.getPatient() != null
                ? prescription.getPatient().getId()
                : null;

        if (prescriptionPatientId == null || !prescriptionPatientId.equals(patient.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        // Patient chỉ được xóa đơn tự tạo, tức là doctor phải null
        if (prescription.getDoctor() != null) {
            throw new IllegalStateException("Patient cannot delete prescription created by doctor");
        }

        List<PrescriptionDetail> details = prescriptionDetailDal.findByPrescriptionId(prescriptionId);

        for (PrescriptionDetail detail : details) {
            Long detailId = detail.getId();

            if (detailId != null) {
                medicationScheduleDal.deleteByPrescriptionDetailId(detailId);
            }
        }

        prescriptionDetailDal.deleteByPrescriptionId(prescriptionId);
        prescriptionDal.deleteById(prescriptionId);

        return ApiResponse.success("Prescription deleted successfully", null);
    }

    private Doctor resolveDoctor(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        return Optional.ofNullable(doctorDal.getDoctorByAccountId(account.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for account: " + username));
    }

    private Patient resolvePatient(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        return Optional.ofNullable(patientDal.getPatientByAccountId(account.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for account: " + username));
    }


    private void regenerateCalendarsForPrescription(Prescription prescription) {

        List<PrescriptionDetail> details =
                prescriptionDetailDal.findByPrescriptionId(prescription.getId());

        for (PrescriptionDetail detail : details) {

            List<MedicationSchedule> schedules =
                    medicationScheduleDal.findByPrescriptionDetailId(detail.getId());

            detail.setMedicationSchedules(schedules);
        }

        medicationCalendarService.generateCalendarsForPrescription(details);
    }

}