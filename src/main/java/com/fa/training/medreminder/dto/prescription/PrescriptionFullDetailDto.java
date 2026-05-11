package com.fa.training.medreminder.dto.prescription;

import com.fa.training.medreminder.dto.medicationschedule.MedicationScheduleResponseDto;
import com.fa.training.medreminder.entity.enums.PrescriptionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PrescriptionFullDetailDto {
    private Long id;
    private String name;
    private String diagnosis;
    private PrescriptionStatus status;
    private LocalDate issueDate;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private DoctorInfo doctor;
    private PatientInfo patient;
    private List<MedicineDetailItem> medicines;

    @Data
    @Builder
    public static class DoctorInfo {
        private Long id;
        private String name;
        private String department;
    }

    @Data
    @Builder
    public static class PatientInfo {
        private Long id;
        private String name;
        private Boolean gender;
        private Float weight;
        private Float height;
    }

    @Data
    @Builder
    public static class MedicineDetailItem {
        private Long detailId;
        private Long medicineId;
        private Long medicineDavId;
        private String medicineName;
        private String activeIngredient;
        private String strength;
        private String dosageForm;
        private String dosage;
        private String frequencyType;
        private String frequencyValues;
        private LocalDate startDate;
        private LocalDate endDate;
        private String note;
        private LocalDateTime createdAt;
        private List<MedicationScheduleResponseDto> schedules;
    }
}
