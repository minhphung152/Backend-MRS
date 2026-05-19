package com.fa.training.medreminder.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GlobalComplianceReportDto {
    private int totalScheduledDoses;
    private int takenDoses;
    private int missedOrSkippedDoses;
    private double adherencePercentage;
}
