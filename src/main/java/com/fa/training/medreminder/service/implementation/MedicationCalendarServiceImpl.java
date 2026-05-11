package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.ComplianceReportDto;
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

    @Override
    public ApiResponse<ComplianceReportDto> getComplianceStats(Long prescriptionId, String username) {
        Object[][] stats = medicationCalendarRepository.getComplianceStats(prescriptionId, username);

        // If the array is empty or the first row is null, it means no record exist yet.
        if (stats == null || stats.length == 0 || stats[0][0] == null) {
            throw new ResourceNotFoundException("No calendar records found for this prescription.");
        }

        long totalDoses = (long) stats[0][0];
        long takenDoses = stats [0][1] != null ? (long) stats[0][1] : 0L;

        // Prevent divide by 0
        if (totalDoses == 0) {
            totalDoses = 1;
        }

        // Calculate the Proportion of Days Covered
        double adherencePercentage = ((double) takenDoses / totalDoses) * 100.0;

        ComplianceReportDto report = new ComplianceReportDto();
        report.setPrescriptionId(prescriptionId);
        report.setTotalScheduledDoses((int) totalDoses);
        report.setTakenDoses((int) takenDoses);
        report.setMissedOrSkippedDoses((int) (totalDoses - takenDoses));

        // Round to 1 decimal place
        report.setAdherencePercentage(Math.round(adherencePercentage * 10.0) / 10.0);

        return ApiResponse.success(report);
    }
}
