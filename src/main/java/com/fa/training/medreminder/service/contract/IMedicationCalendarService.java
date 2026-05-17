package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.ComplianceReportDto;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.entity.enums.MedicationStatus;

import java.time.LocalDate;
import java.util.List;

public interface IMedicationCalendarService {

    ApiResponse<List<MedicationCalendarResponseDto>> getUserCalendars(String username, LocalDate startDate, LocalDate endDate);

    ApiResponse<String> updateMedicationStatus(Long calendarId, MedicationStatus newStatus, String loggedInUsername);

    ApiResponse<ComplianceReportDto> getComplianceStats(Long prescriptionId, String username);

    void generateCalendarsForPrescription(List<PrescriptionDetail> details);

    void cancelFutureSchedulesForPrescription(Long prescriptionId);
}
