package com.fa.training.medreminder.dto.account;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponseDto {

    private Long id;
    private String username;
    private String email;
    private String phoneNumber;
    private String identityNumber;
    private LocalDate dob;
    private String roleName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
