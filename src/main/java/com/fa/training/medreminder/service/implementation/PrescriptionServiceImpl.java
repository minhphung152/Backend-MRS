package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dal.contract.IDoctorDal;
import com.fa.training.medreminder.dal.contract.IMedicationScheduleDal;
import com.fa.training.medreminder.dal.contract.IPatientDal;
import com.fa.training.medreminder.dal.contract.IPrescriptionDal;
import com.fa.training.medreminder.dal.contract.IPrescriptionDetailDal;
import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import com.fa.training.medreminder.dto.prescription.AddMedicineItemDto;
import com.fa.training.medreminder.dto.prescription.CreatePrescriptionDraftDto;
import com.fa.training.medreminder.dto.prescription.MedicineScheduleItemDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionFullDetailDto;
import com.fa.training.medreminder.dto.prescription.PrescriptionResponseDto;
import com.fa.training.medreminder.dto.prescriptiondetail.PrescriptionDetailWithSchedulesResponseDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Doctor;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.Medicine;
import com.fa.training.medreminder.entity.Patient;
import com.fa.training.medreminder.entity.Prescription;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.entity.enums.FrequencyType;
import com.fa.training.medreminder.entity.enums.MealContext;
import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.MedicationScheduleMapper;
import com.fa.training.medreminder.mapper.PrescriptionDetailMapper;
import com.fa.training.medreminder.mapper.PrescriptionMapper;
import com.fa.training.medreminder.repository.contract.IMedicineRepository;
import com.fa.training.medreminder.service.contract.IMedicationCalendarService;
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

//    private static final String STATUS_DRAFT = "DRAFT";
//    private static final String STATUS_ACTIVE = "ACTIVE";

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
    private final PrescriptionStatus STATUS_DRAFT = PrescriptionStatus.DRAFT;
    private final PrescriptionStatus STATUS_ACTIVE = PrescriptionStatus.ACTIVE;

    @Override
    @Transactional
    public ApiResponse<PrescriptionResponseDto> createDraft(CreatePrescriptionDraftDto dto, String username) {
        Doctor doctor = resolveDoctor(username);

        Prescription prescription = Prescription.builder()
                .name(dto.getName())
                .doctor(doctor)
                .patient(null)
                .diagnosis(dto.getDiagnosis())
                .status(STATUS_DRAFT)
                .issueDate(dto.getIssueDate() != null ? dto.getIssueDate() : LocalDate.now())
                .note(dto.getNote())
                .build();

        Prescription saved = prescriptionDal.save(prescription);
        return ApiResponse.success("Prescription draft created successfully", prescriptionMapper.toDto(saved));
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
    public ApiResponse<List<PrescriptionResponseDto>> assignPatients(Long prescriptionId,
                                                                      List<Long> patientIds,
                                                                      String username) {
        Doctor doctor = resolveDoctor(username);
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        if (!prescription.getDoctor().getId().equals(doctor.getId())) {
            throw new ResourceNotFoundException("Prescription not found with id: " + prescriptionId);
        }

        List<Patient> patients = patientIds.stream()
                .map(id -> patientDal.getPatientById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id)))
                .toList();

        List<PrescriptionResponseDto> result = new ArrayList<>();

        // First patient: update the original prescription in-place
        prescription.setPatient(patients.get(0));
        prescription.setStatus(STATUS_ACTIVE);
        result.add(prescriptionMapper.toDto(prescriptionDal.save(prescription)));

        // Additional patients: clone the entire prescription tree for each one
        for (int i = 1; i < patients.size(); i++) {
            result.add(prescriptionMapper.toDto(cloneForPatient(prescription, patients.get(i))));
        }

        medicationCalendarService.generateCalendarsForPrescription(prescription);

        return ApiResponse.success("Patients assigned and prescriptions activated", result);
    }

    private Prescription cloneForPatient(Prescription original, Patient patient) {
        Prescription clone = Prescription.builder()
                .name(original.getName())
                .doctor(original.getDoctor())
                .patient(patient)
                .diagnosis(original.getDiagnosis())
                .status(STATUS_ACTIVE)
                .issueDate(original.getIssueDate())
                .note(original.getNote())
                .build();
        Prescription savedClone = prescriptionDal.save(clone);

        List<PrescriptionDetail> originalDetails = prescriptionDetailDal.findByPrescriptionId(original.getId());
        for (PrescriptionDetail detail : originalDetails) {
            PrescriptionDetail clonedDetail = PrescriptionDetail.builder()
                    .prescription(savedClone)
                    .medicine(detail.getMedicine())
                    .dosage(detail.getDosage())
                    .frequencyType(detail.getFrequencyType())
                    .frequencyValues(detail.getFrequencyValues())
                    .startDate(detail.getStartDate())
                    .endDate(detail.getEndDate())
                    .note(detail.getNote())
                    .build();
            PrescriptionDetail savedDetail = prescriptionDetailDal.save(clonedDetail);

            List<MedicationSchedule> originalSchedules = medicationScheduleDal.findByPrescriptionDetailId(detail.getId());
            for (MedicationSchedule schedule : originalSchedules) {
                medicationScheduleDal.save(MedicationSchedule.builder()
                        .prescriptionDetail(savedDetail)
                        .takeTime(schedule.getTakeTime())
                        .mealContext(schedule.getMealContext())
                        .build());
            }
        }

        return savedClone;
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
    public ApiResponse<List<PrescriptionResponseDto>> findByPatientId(Long patientId) {
        patientDal.getPatientById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + patientId));

        List<PrescriptionResponseDto> responseList = prescriptionDal.findByPatientId(patientId).stream()
                .map(prescriptionMapper::toDto)
                .toList();

        return ApiResponse.success("Prescriptions retrieved successfully", responseList);
    }

    @Override
    public ApiResponse<PrescriptionFullDetailDto> getPrescriptionDetail(Long prescriptionId) {
        Prescription prescription = prescriptionDal.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + prescriptionId));

        Doctor doctor = prescription.getDoctor();
        Patient patient = prescription.getPatient();

        PrescriptionFullDetailDto.DoctorInfo doctorInfo = PrescriptionFullDetailDto.DoctorInfo.builder()
                .id(doctor.getId())
                .name(doctor.getName())
                .department(doctor.getDepartment())
                .build();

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
        List<PrescriptionFullDetailDto.MedicineDetailItem> medicineItems = details.stream().map(detail -> {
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
                .doctor(doctorInfo)
                .patient(patientInfo)
                .medicines(medicineItems)
                .build();

        return ApiResponse.success("Prescription detail retrieved successfully", dto);
    }

    private Doctor resolveDoctor(String username) {
        Account account = accountDal.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + username));
        return Optional.ofNullable(doctorDal.getDoctorByAccountId(account.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for account: " + username));
    }
}
