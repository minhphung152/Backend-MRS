package com.fa.training.medreminder.dto.auth;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String token;
    private String refreshToken;
    private long expiresIn;
    private String username;
    private String email;
    private String role;
}
