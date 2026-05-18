package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.email.EmailRequest;
import com.fa.training.medreminder.dto.email.ResetPasswordRequest;
import com.fa.training.medreminder.service.implementation.EmailServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailServiceImpl emailService;

    @PostMapping("/send")
    public ApiResponse<String> sendEmailForgetPassword(@RequestBody EmailRequest request) {
        return emailService.sendEmailForgetPassword(request);
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) {
        emailService.resetPassword(request);
        return "Đổi mật khẩu thành công";
    }

}
