package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.entity.MedicationCalendar;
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
}
