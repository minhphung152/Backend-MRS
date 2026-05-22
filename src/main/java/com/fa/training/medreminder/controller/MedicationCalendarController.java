package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.GlobalComplianceReportDto;
import com.fa.training.medreminder.dto.report.PrescriptionCalendarReportDto;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import com.fa.training.medreminder.service.contract.IMedicationCalendarService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/calendar")
@RequiredArgsConstructor
@Tag(name = "Calendar")
public class MedicationCalendarController {

    private final IMedicationCalendarService medicationCalendarService;

    @GetMapping
    public ApiResponse<List<MedicationCalendarResponseDto>> getUserCalendars(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Principal principal
    ) {
        String username = principal.getName();
        return medicationCalendarService.getUserCalendars(username, startDate, endDate);
    }

    @PatchMapping(path = "/{calendarId}/status")
    public ApiResponse<String> updateMedicationStatus(
            @PathVariable Long calendarId,
            @RequestParam MedicationStatus status,
            Principal principal
    ) {
        return medicationCalendarService.updateMedicationStatus(calendarId, status, principal.getName());
    }

    @PatchMapping("/by-schedule/{scheduleId}/status")
    @Operation(
            summary = "Update calendar status by scheduleId",
            description = "Used by FE after receiving a WebSocket notification. Pass medicationScheduleId and the scheduledDate (from sentAt field of the notification)."
    )
    public ApiResponse<String> updateStatusBySchedule(
            @PathVariable Long scheduleId,
            @RequestParam MedicationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Principal principal
    ) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return medicationCalendarService.updateStatusByScheduleId(scheduleId, targetDate, status, principal.getName());
    }

    @GetMapping("/details")
    @Operation(
            summary = "Get my medication calendar with full details (Patient)",
            description = "Patient views ONLY their own calendar entries, with full medicine and prescription details. All date params optional: year, month, day."
    )
    public ApiResponse<List<MedicationCalendarDetailDto>> getCalendarDetails(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day,
            Principal principal
    ) {
        return medicationCalendarService.getCalendarDetails(principal.getName(), year, month, day);
    }

    @GetMapping("/details/all")
    @Operation(
            summary = "Get ALL patients' medication calendar with full details (Doctor/Admin)",
            description = "Returns calendar entries for ALL patients. All date params optional: year, month, day."
    )
    public ApiResponse<List<MedicationCalendarDetailDto>> getAllCalendarDetails(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer day
    ) {
        return medicationCalendarService.getAllCalendarDetails(year, month, day);
    }

    @GetMapping("/reports/compliance")
    public ApiResponse<GlobalComplianceReportDto> getGlobalCompliance(
            @RequestParam(defaultValue = "7") int days,
            Principal principal
    ) {
        String username = principal.getName();
        return medicationCalendarService.getGlobalComplianceStats(username, days);
    }

    @GetMapping("/history")
    public ApiResponse<List<MedicationCalendarDetailDto>> getHistory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Principal principal
    ) {
        String username = principal.getName();
        return medicationCalendarService.getHistory(username, startDate, endDate);
    }

    @GetMapping("/prescription/{prescriptionId}/report")
    @Operation(
            summary = "Get full calendar report by prescription",
            description = "Returns all medication calendar entries for a prescription, " +
                    "plus summary stats: totalDoses, takenDoses, missedDoses, skippedDoses, pendingDoses, compliancePercentage."
    )
    public ApiResponse<PrescriptionCalendarReportDto> getPrescriptionCalendarReport(
            @PathVariable Long prescriptionId
    ) {
        return medicationCalendarService.getPrescriptionCalendarReport(prescriptionId);
    }
}
