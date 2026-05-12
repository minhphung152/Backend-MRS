package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.ComplianceReportDto;
import com.fa.training.medreminder.entity.enums.MedicationStatus;
import com.fa.training.medreminder.service.contract.IMedicationCalendarService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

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
        String loggedInUsername = principal.getName();

        return medicationCalendarService.updateMedicationStatus(calendarId, status, loggedInUsername);
    }

    @GetMapping(path = "/reports/compliance/{prescriptionId}")
    public ApiResponse<ComplianceReportDto> getPrescriptionCompliance(
            @PathVariable Long prescriptionId,
            Principal principal
    ) {
        String username = principal.getName();
        return medicationCalendarService.getComplianceStats(prescriptionId, username);
    }
}
