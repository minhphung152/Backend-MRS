package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import org.springframework.stereotype.Component;

@Component
public class MedicationCalendarMapper {

    public MedicationCalendarResponseDto toDto(MedicationCalendar calendar) {
        if (calendar == null) {
            return null;
        }

        return MedicationCalendarResponseDto.builder()
                .id(calendar.getId())
                .scheduledDate(calendar.getScheduledDate())
                .takeTime(calendar.getMedicationSchedule().getTakeTime())
                .medicineName(calendar.getMedicationSchedule().getPrescriptionDetail().getMedicine().getName())
                .dosage(calendar.getMedicationSchedule().getPrescriptionDetail().getDosage())
                .mealContext(calendar.getMedicationSchedule().getMealContext())
                .status(calendar.getStatus())
                .takenAt(calendar.getTakenAt())
                .patientNote(calendar.getPatientNote())
                .build();
    }

    public MedicationCalendarDetailDto toDetailDto(MedicationCalendar calendar) {
        MedicationSchedule schedule = calendar.getMedicationSchedule();
        PrescriptionDetail detail = schedule.getPrescriptionDetail();

        return MedicationCalendarDetailDto.builder()
                .calendarId(calendar.getId())
                .scheduledDate(calendar.getScheduledDate())
                .status(calendar.getStatus())
                .takenAt(calendar.getTakenAt())
                .patientNote(calendar.getPatientNote())
                .scheduleId(schedule.getId())
                .takeTime(schedule.getTakeTime())
                .mealContext(schedule.getMealContext())
                .medicineId(detail.getMedicine().getId())
                .medicineName(detail.getMedicine().getName())
                .activeIngredient(detail.getMedicine().getActiveIngredient())
                .strength(detail.getMedicine().getStrength())
                .dosageForm(detail.getMedicine().getDosageForm())
                .detailId(detail.getId())
                .dosage(detail.getDosage())
                .frequencyType(detail.getFrequencyType())
                .frequencyValues(detail.getFrequencyValues())
                .detailStartDate(detail.getStartDate())
                .detailEndDate(detail.getEndDate())
                .prescriptionId(detail.getPrescription().getId())
                .prescriptionName(detail.getPrescription().getName())
                .diagnosis(detail.getPrescription().getDiagnosis())
                .build();
    }
}
