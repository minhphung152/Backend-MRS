package com.fa.training.medreminder.dto.prescription;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class PrescriptionResponseDto {
    private Long id;
    private String name;
    private Long doctorId;
    private Long patientId;
    private String diagnosis;
    private String status;
    private LocalDate issueDate;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
