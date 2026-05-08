package com.fa.training.medreminder.dto.doctor;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class DoctorProfileResponseDto {
    private Long doctorId;
    private String name;
    private String department;

    private Long accountId;
    private String username;
    private String email;
    private String phoneNumber;
    private String identityNumber;
    private LocalDate dob;
    private String role;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
