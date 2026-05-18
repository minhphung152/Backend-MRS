package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.auth.RefreshTokenRequest;
import com.fa.training.medreminder.dto.email.EmailRequest;
import com.fa.training.medreminder.dto.email.ResetPasswordRequest;

public interface IEmailService {

    ApiResponse<String> sendEmailForgetPassword(EmailRequest request);

    ApiResponse<String> sendEmailNotification(EmailRequest request);

    void resetPassword(ResetPasswordRequest request);

}
