package com.fa.training.medreminder.dto.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import lombok.Data;

@Data
public class AccountCreateRequestDto {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    @Email
    @NotBlank
    private String email;
    
    @Pattern(regexp = "^(\\d{10,11})?$")
    private String phoneNumber;
    
    @Pattern(regexp = "^(\\d{9}|\\d{12})?$")
    private String identityNumber;
    private LocalDate dob;
    private Long roleId;
    private boolean active;
}
