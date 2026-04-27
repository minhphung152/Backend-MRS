package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.dto.auth.LoginRequest;
import com.fa.training.medreminder.dto.auth.LoginResponse;
import com.fa.training.medreminder.dto.auth.RefreshTokenRequest;
import com.fa.training.medreminder.dto.auth.RefreshTokenResponse;

public interface IAuthService {

    LoginResponse login(LoginRequest request);

    RefreshTokenResponse refreshToken(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}
