package com.fa.training.medreminder.dto.auth;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshTokenResponse {

    private String token;
    private String refreshToken;
    private long expiresIn;
}
