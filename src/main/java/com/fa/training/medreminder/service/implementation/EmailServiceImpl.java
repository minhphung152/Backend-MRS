package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.dto.email.EmailRequest;
import com.fa.training.medreminder.dto.email.ResetPasswordRequest;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.repository.contract.IAccountRepository;
import com.fa.training.medreminder.service.contract.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class EmailServiceImpl implements IEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private IAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<String> sendEmailForgetPassword(EmailRequest request) {

        Optional<Account> accountOptional = accountRepository.findByEmail(request.getTo());

        if(accountOptional.isEmpty()) {
            return ApiResponse.error("Không tìm thấy email này");
        }

        Account account = accountOptional.get();

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        account.setResetOtp(otp);
        account.setResetOtpExpiry(LocalDateTime.now().plusMinutes(2));
        accountRepository.save(account);
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(request.getTo());
        message.setSubject("Mã OTP đặt lại mật khẩu");
        message.setText("Mã OTP của bạn là: " + otp + "\nMã có hiệu lực trong 2 phút.");

        mailSender.send(message);

        return ApiResponse.success("Gửi email thành công");
    }

    @Override
    public ApiResponse<String> sendEmailNotification(EmailRequest request) {
        Optional<Account> accountOptional = accountRepository.findByEmail(request.getTo());

        if(accountOptional.isEmpty()) {
            return ApiResponse.error("Không tìm thấy email này");
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(request.getTo());
        message.setSubject(request.getSubject());
        message.setText(request.getContent());

        mailSender.send(message);

        return ApiResponse.success("Gửi email thành công");
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        Account account = accountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        if (!request.getOtp().equals(account.getResetOtp())) {
            throw new RuntimeException("OTP không đúng");
        }

        if (account.getResetOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP đã hết hạn");
        }

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));

        account.setResetOtp(null);
        account.setResetOtpExpiry(null);

        accountRepository.save(account);
    }


}
