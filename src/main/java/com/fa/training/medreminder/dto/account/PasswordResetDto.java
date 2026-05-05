package com.fa.training.medreminder.dto.account;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordResetDto {
    @NotBlank(message = "Password cannot be empty")
    private String password;
}
