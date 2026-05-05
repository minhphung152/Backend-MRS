package com.fa.training.medreminder.dto.patient;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PatientResponseDto {
    private Long id;
    private Long accountId;
    private String name;
    private boolean gender;
    private float weight;
    private float height;
    private Long assignedDoctorId;
}
