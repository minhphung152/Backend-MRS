package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.ComplianceReportDto;
import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.entity.enums.FrequencyType;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    public ApiResponse<List<MedicationCalendarDetailDto>> getCalendarDetails(String username, Integer year, Integer month, Integer day) {
        List<MedicationCalendar> calendars = medicationCalendarRepository.findByUsernameWithDateFilters(username, year, month, day);
        List<MedicationCalendarDetailDto> result = calendars.stream().map(mapper::toDetailDto).toList();
        return ApiResponse.success(result);
    }

    @Override
    public ApiResponse<List<MedicationCalendarDetailDto>> getAllCalendarDetails(Integer year, Integer month, Integer day) {
        List<MedicationCalendar> calendars = medicationCalendarRepository.findAllWithDateFilters(year, month, day);
        List<MedicationCalendarDetailDto> result = calendars.stream().map(mapper::toDetailDto).toList();
        return ApiResponse.success(result);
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
    @Transactional
    public ApiResponse<String> updateStatusByScheduleId(Long scheduleId, LocalDate scheduledDate, MedicationStatus newStatus, String username) {

        if (newStatus != MedicationStatus.TAKEN && newStatus != MedicationStatus.SKIPPED) {
            throw new IllegalArgumentException("Patients can only mark medication as TAKEN or SKIPPED");
        }

        MedicationCalendar calendar = medicationCalendarRepository
                .findByScheduleIdAndDate(scheduleId, scheduledDate)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No calendar found for scheduleId " + scheduleId + " on " + scheduledDate));

        String ownerUsername = calendar.getMedicationSchedule().getPrescriptionDetail()
                .getPrescription().getPatient().getAccount().getUsername();

        if (!ownerUsername.equals(username)) {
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

    @Override
    public void generateCalendarsForPrescription(List<PrescriptionDetail> details) {
        List<MedicationCalendar> calendarsToSave = new ArrayList<>();

        for (PrescriptionDetail detail : details) {

            LocalDate startDate = detail.getStartDate();
            LocalDate endDate = detail.getEndDate();

            LocalDate currentDate = startDate;

            while (!currentDate.isAfter(endDate)) {

                if (shouldTakeOnDay(startDate, currentDate, detail.getFrequencyType(), detail.getFrequencyValues())) {
                    for (MedicationSchedule schedule : detail.getMedicationSchedules()) {
                            MedicationCalendar calendar = MedicationCalendar.builder()
                                    .medicationSchedule(schedule)
                                    .scheduledDate(currentDate)
                                    .status(MedicationStatus.NOT_YET)
                                    .updatedAt(LocalDateTime.now())
                                    .build();

                            calendarsToSave.add(calendar);
                    }
                }
                currentDate = currentDate.plusDays(1);
            }
        }

        medicationCalendarRepository.saveAll(calendarsToSave);
    }

    private boolean shouldTakeOnDay(LocalDate startDate, LocalDate currentDate, FrequencyType type, String frequencyValues) {
        return switch (type) {
            case DAILY -> true;

            case SPECIFIC_DAYS -> {
                if (frequencyValues == null) yield false;
                String dayPrefix = currentDate.getDayOfWeek().name().substring(0, 3).toUpperCase();
                yield frequencyValues.toUpperCase().contains(dayPrefix);
            }

            // Interval expects a simple number (e.g. "3" for every 3 days)
            case INTERVAL -> {
                if (frequencyValues == null) yield false;
                try {
                    int intervalDays = Integer.parseInt(frequencyValues.trim());
                    if (intervalDays <= 0) yield false;

                    long daysSinceStart = ChronoUnit.DAYS.between(startDate, currentDate);

                    // If the difference is perfectly divisible by the interval, take the pill
                    yield daysSinceStart % intervalDays == 0;
                } catch (NumberFormatException e) {
                    System.err.println("Failed to parse interval days: " + frequencyValues);
                    yield false;
                }
            }

            // Cycle expects the specific pattern (e.g., "{on:21,off:7}")
            case CYCLE -> {
                if (frequencyValues == null) yield false;
                try {
                    int onDays = extractNumber(frequencyValues, "on:(\\d+)");
                    int offDays = extractNumber(frequencyValues, "off:(\\d+)");

                    if (onDays == 0) yield false;

                    long daysSinceStart = ChronoUnit.DAYS.between(startDate, currentDate);
                    long cycleLength = onDays + offDays;

                    yield (daysSinceStart % cycleLength) < onDays;
                } catch (Exception e) {
                    System.err.println("Failed to parse cycle: " + frequencyValues);
                    yield false;
                }
            }
        };
    }

    private int extractNumber(String text, String regexPattern) {
        Pattern pattern = Pattern.compile(regexPattern);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }

    @Override
    @Transactional
    public void cancelFutureSchedulesForPrescription(Long prescriptionId) {

        List<MedicationCalendar> pendingSchedules = medicationCalendarRepository.findPendingSchedules(prescriptionId);

        if (pendingSchedules == null || pendingSchedules.isEmpty()) {
            return;
        }

        for (MedicationCalendar schedule : pendingSchedules) {
            schedule.setStatus(MedicationStatus.SKIPPED);
        }

        medicationCalendarRepository.saveAll(pendingSchedules);
    }
}
