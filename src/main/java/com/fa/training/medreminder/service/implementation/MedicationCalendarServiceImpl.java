package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.GlobalComplianceReportDto;
import com.fa.training.medreminder.dto.report.PrescriptionCalendarReportDto;
import com.fa.training.medreminder.entity.MedicationCalendar;
import com.fa.training.medreminder.entity.MedicationSchedule;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.entity.enums.FrequencyType;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.exception.UnauthorizedException;
import com.fa.training.medreminder.mapper.MedicationCalendarMapper;
import com.fa.training.medreminder.repository.contract.IMedicationCalendarRepository;
import com.fa.training.medreminder.repository.projection.ComplianceStatsProjection;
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
    public ApiResponse<GlobalComplianceReportDto> getGlobalComplianceStats(String username, int days) {
        // Calculate how far back to look based on the requested days
        LocalDate startDate = LocalDate.now().minusDays(days);

        ComplianceStatsProjection stats = medicationCalendarRepository.getGlobalComplianceStats(username, startDate);

        long total = (stats != null && stats.getTotalDoses() != null) ? stats.getTotalDoses() : 0L;
        long taken = (stats != null && stats.getTakenDoses() != null) ? stats.getTakenDoses() : 0L;

        // If no pills were scheduled in this window, return 0% safely
        if (total == 0) {
            return ApiResponse.success(GlobalComplianceReportDto.builder()
                    .totalScheduledDoses(0)
                    .takenDoses(0)
                    .missedOrSkippedDoses(0)
                    .adherencePercentage(0.0)
                    .build());
        }

        double percentage = ((double) taken / total) * 100.0;

        return ApiResponse.success(GlobalComplianceReportDto.builder()
                .totalScheduledDoses((int) total)
                .takenDoses((int) taken)
                .missedOrSkippedDoses((int) (total - taken))
                .adherencePercentage(Math.round(percentage * 10.0) / 10.0) // Round to 1 decimal
                .build());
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

    @Override
    public ApiResponse<List<MedicationCalendarDetailDto>> getHistory(String username, LocalDate startDate, LocalDate endDate) {
        List<MedicationCalendar> history = medicationCalendarRepository.getPatientHistory(username, startDate, endDate);
        List<MedicationCalendarDetailDto> result = history.stream().map(mapper::toDetailDto).toList();
        return ApiResponse.success(result);
    }

    @Override
    public ApiResponse<PrescriptionCalendarReportDto> getPrescriptionCalendarReport(Long prescriptionId) {
        List<MedicationCalendar> calendars =
                medicationCalendarRepository.findByPrescriptionIdWithDetails(prescriptionId);

        if (calendars.isEmpty()) {
            return ApiResponse.success(
                    "No calendar entries found for prescriptionId: " + prescriptionId,
                    PrescriptionCalendarReportDto.builder()
                            .prescriptionId(prescriptionId)
                            .totalDoses(0)
                            .takenDoses(0)
                            .missedDoses(0)
                            .skippedDoses(0)
                            .pendingDoses(0)
                            .compliancePercentage(0.0)
                            .calendars(List.of())
                            .build()
            );
        }

        // Lấy thông tin prescription & patient từ bản ghi đầu tiên
        var firstEntry = calendars.get(0);
        var prescription = firstEntry.getMedicationSchedule().getPrescriptionDetail().getPrescription();
        String prescriptionName = prescription.getName();
        String patientName = prescription.getPatient() != null ? prescription.getPatient().getName() : null;

        // Tính thống kê
        int takenDoses    = 0;
        int missedDoses   = 0;
        int skippedDoses  = 0;
        int pendingDoses  = 0;

        for (MedicationCalendar cal : calendars) {
            switch (cal.getStatus()) {
                case TAKEN    -> takenDoses++;
                case MISSING  -> missedDoses++;
                case SKIPPED  -> skippedDoses++;
                default       -> pendingDoses++; // NOT_YET, REMINDED
            }
        }

        int totalDoses = calendars.size();
        int doneOrMissed = takenDoses + missedDoses;
        double compliancePercentage = doneOrMissed > 0
                ? Math.round((takenDoses * 100.0 / doneOrMissed) * 10.0) / 10.0
                : 0.0;

        List<MedicationCalendarDetailDto> calendarDtos = calendars.stream()
                .map(mapper::toDetailDto)
                .toList();

        PrescriptionCalendarReportDto report = PrescriptionCalendarReportDto.builder()
                .prescriptionId(prescriptionId)
                .prescriptionName(prescriptionName)
                .patientName(patientName)
                .totalDoses(totalDoses)
                .takenDoses(takenDoses)
                .missedDoses(missedDoses)
                .skippedDoses(skippedDoses)
                .pendingDoses(pendingDoses)
                .compliancePercentage(compliancePercentage)
                .calendars(calendarDtos)
                .build();

        return ApiResponse.success("Prescription calendar report retrieved successfully", report);
    }
}
