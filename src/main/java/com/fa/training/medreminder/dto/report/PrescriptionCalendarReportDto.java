package com.fa.training.medreminder.dto.report;

import com.fa.training.medreminder.dto.medicationCalendar.MedicationCalendarDetailDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionCalendarReportDto {

    // ── Thông tin đơn thuốc ──
    private Long prescriptionId;
    private String prescriptionName;
    private String patientName;

    // ── Thống kê tổng hợp ──
    private int totalDoses;          // Tổng số lịch uống
    private int takenDoses;          // Số lần đã uống (TAKEN)
    private int missedDoses;         // Số lần bỏ lỡ (MISSING)
    private int skippedDoses;        // Số lần bỏ qua có lý do (SKIPPED)
    private int pendingDoses;        // Chưa đến giờ / chưa xác nhận (NOT_YET + REMINDED)
    private double compliancePercentage; // % tuân thủ = TAKEN / (TAKEN + MISSING) * 100

    // ── Danh sách chi tiết lịch uống ──
    private List<MedicationCalendarDetailDto> calendars;
}
