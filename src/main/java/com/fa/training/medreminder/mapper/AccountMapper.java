package com.fa.training.medreminder.mapper;

import com.fa.training.medreminder.dto.account.AccountDto;
import com.fa.training.medreminder.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountDto toDto(Account account) {
        if (account == null) return null;
        return AccountDto.builder()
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
}
