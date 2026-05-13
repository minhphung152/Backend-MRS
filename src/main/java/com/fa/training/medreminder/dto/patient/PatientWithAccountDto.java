package com.fa.training.medreminder.dto.patient;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class PatientWithAccountDto {
    private Long id;
    private String name;
    private boolean gender;
    private Float weight;
    private Float height;

    private Long accountId;
    private String username;
    private String email;
    private String phoneNumber;
    private String identityNumber;
    private LocalDate dob;
}
