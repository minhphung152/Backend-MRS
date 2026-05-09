package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.exception.UnauthorizedException;
import com.fa.training.medreminder.mapper.MedicationCalendarMapper;
import com.fa.training.medreminder.repository.contract.IMedicationCalendarRepository;
import com.fa.training.medreminder.service.contract.IMedicationCalendarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicationCalendarServiceImpl implements IMedicationCalendarService {

    private final IMedicationCalendarRepository medicationCalendarRepository;
    private final MedicationCalendarMapper mapper;

    @Override
    public ApiResponse<List<MedicationCalendarResponseDto>> getUserCalendars(String username, LocalDate startDate, LocalDate endDate) {

        List<MedicationCalendar> calendars = medicationCalendarRepository.findUserCalendarsByDateRange(username, startDate, endDate);

        List<MedicationCalendarResponseDto> calendarDto = calendars.stream().map(mapper::toDto).toList();

        return ApiResponse.success(calendarDto);
    }

    @Override
    @Transactional
    public ApiResponse<String> updateMedicationStatus(Long calendarId, MedicationStatus newStatus, String loggedInUsername) {

        if (newStatus != MedicationStatus.TAKEN && newStatus != MedicationStatus.SKIPPED) {
            throw new IllegalArgumentException("Patients can only mark medication as TAKEN or SKIPPED");
        }

        MedicationCalendar calendar = medicationCalendarRepository.findById(calendarId)
                .orElseThrow(() -> new ResourceNotFoundException("Not found calendar with calendarID"));

        String ownerUsername = calendar.getMedicationSchedule().getPrescriptionDetail()
                .getPrescription().getPatient().getAccount().getUsername();

        if (!ownerUsername.equals(loggedInUsername)) {
            throw new UnauthorizedException("You do not have permission to update this medication.");
        }

        if (calendar.getStatus() == MedicationStatus.MISSING) {
            throw new IllegalStateException("Cannot update medication that has already marked as MISSING");
        }

        calendar.setStatus(newStatus);

        if (newStatus == MedicationStatus.TAKEN) {
            calendar.setTakenAt(LocalDateTime.now());
        }

        medicationCalendarRepository.save(calendar);

        return ApiResponse.success("Update medication status successfully.");
    }
}
