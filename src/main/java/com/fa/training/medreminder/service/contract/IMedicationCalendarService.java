package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarResponseDto;
import com.fa.training.medreminder.dto.report.GlobalComplianceReportDto;
import com.fa.training.medreminder.dto.report.PrescriptionCalendarReportDto;
import com.fa.training.medreminder.entity.PrescriptionDetail;
import com.fa.training.medreminder.entity.enums.MedicationStatus;

import java.time.LocalDate;
import java.util.List;

public interface IMedicationCalendarService {

    ApiResponse<List<MedicationCalendarResponseDto>> getUserCalendars(String username, LocalDate startDate, LocalDate endDate);

    ApiResponse<List<MedicationCalendarDetailDto>> getCalendarDetails(String username, Integer year, Integer month, Integer day);

    ApiResponse<List<MedicationCalendarDetailDto>> getAllCalendarDetails(Integer year, Integer month, Integer day);

    ApiResponse<String> updateMedicationStatus(Long calendarId, MedicationStatus newStatus, String loggedInUsername);

    ApiResponse<String> updateStatusByScheduleId(Long scheduleId, LocalDate scheduledDate, MedicationStatus newStatus, String username);

    ApiResponse<GlobalComplianceReportDto> getGlobalComplianceStats(String username, int days);

    void generateCalendarsForPrescription(List<PrescriptionDetail> details);

    void cancelFutureSchedulesForPrescription(Long prescriptionId);

    ApiResponse<List<MedicationCalendarDetailDto>> getHistory(String username, LocalDate startDate, LocalDate endDate);

    ApiResponse<PrescriptionCalendarReportDto> getPrescriptionCalendarReport(Long prescriptionId);
}
