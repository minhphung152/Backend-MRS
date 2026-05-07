package com.fa.training.medreminder.dto.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import lombok.Data;

@Data
public class AccountCreateRequestDto {
    @NotBlank(message = "Vui lòng điền vào trường này.")
    private String username;
    @NotBlank(message = "Vui lòng điền vào trường này.")
    private String password;
    @Email(message = "Sai định dạng email.")
    @NotBlank(message = "Vui lòng điền vào trường này.")
    private String email;
    
    @Pattern(regexp = "^(0\\d{9,10})?$", message = "Số điện thoại sai định dạng!")
    private String phoneNumber;
    
    @Pattern(regexp = "^(\\d{9}|\\d{12})?$", message = "Nhập 9 chữ số cho CMT hoặc 12 chữ số cho CCCD!")
    private String identityNumber;
    private LocalDate dob;
    private Long roleId;
    private boolean active;
}
