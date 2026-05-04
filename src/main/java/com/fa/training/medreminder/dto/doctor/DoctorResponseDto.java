package com.fa.training.medreminder.dto.doctor;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorResponseDto {
    private Long id;
    private Long accountId;
    private String name;
    private String department;
}
