package com.fa.training.medreminder.dto.medicationCalendar;

import com.fa.training.medreminder.entity.enums.FrequencyType;
import com.fa.training.medreminder.entity.enums.MealContext;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class MedicationCalendarDetailDto {

    // MedicationCalendar
    private Long calendarId;
    private LocalDate scheduledDate;
    private MedicationStatus status;
    private LocalDateTime takenAt;
    private String patientNote;

    // MedicationSchedule
    private Long scheduleId;
    private LocalTime takeTime;
    private MealContext mealContext;

    // Medicine
    private Long medicineId;
    private String medicineName;
    private String activeIngredient;
    private String strength;
    private String dosageForm;

    // PrescriptionDetail
    private Long detailId;
    private String dosage;
    private FrequencyType frequencyType;
    private String frequencyValues;
    private LocalDate detailStartDate;
    private LocalDate detailEndDate;

    // Prescription
    private Long prescriptionId;
    private String prescriptionName;
    private String diagnosis;
}
