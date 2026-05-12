package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.auth.RefreshTokenRequest;
import com.fa.training.medreminder.dto.email.EmailRequest;
import com.fa.training.medreminder.dto.email.ResetPasswordRequest;

public interface IEmailService {

    ApiResponse<String> sendEmail(EmailRequest request);

    void resetPassword(ResetPasswordRequest request);

}
