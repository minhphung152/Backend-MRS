package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.account.AccountCreateRequestDto;
import com.fa.training.medreminder.dto.account.AccountResponseDto;
import com.fa.training.medreminder.dto.account.AccountUpdateRequestDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public AccountResponseDto toDto(Account account) {
        if (account == null) return null;
        return AccountResponseDto.builder()
                .id(account.getId())
                .username(account.getUsername())
                .email(account.getEmail())
                .phoneNumber(account.getPhoneNumber())
                .identityNumber(account.getIdentityNumber())
                .dob(account.getDob())
                .roleName(account.getRole() != null ? account.getRole().getName() : null)
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
    
    public Account toEntity(AccountCreateRequestDto dto, Role role) {
        if (dto == null) return null;
        return Account.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .identityNumber(dto.getIdentityNumber())
                .dob(dto.getDob())
                .role(role)
                .active(dto.isActive())
                .build();
    }
}
