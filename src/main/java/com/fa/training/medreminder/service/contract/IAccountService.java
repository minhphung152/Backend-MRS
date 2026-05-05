package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.account.AccountCreateRequestDto;
import com.fa.training.medreminder.dto.account.AccountResponseDto;
import com.fa.training.medreminder.dto.account.AccountUpdateRequestDto;
import com.fa.training.medreminder.dto.account.PasswordResetDto;

import java.util.List;

public interface IAccountService {

    ApiResponse<List<AccountResponseDto>> findAll();

    ApiResponse<AccountResponseDto> findById(Long id);
    
    ApiResponse<AccountResponseDto> create(AccountCreateRequestDto dto);
    
    ApiResponse<AccountResponseDto> update(Long id, AccountUpdateRequestDto dto);

    ApiResponse<PagedResponse<AccountResponseDto>> search(String keyword, Long roleId, int page, int size);
    
    ApiResponse<List<AccountResponseDto>> findByUsername(String username);

    ApiResponse<List<AccountResponseDto>> findByEmail(String email);
    
    void updateAccountStatus(Long accountId, boolean status);

    void resetPassword(Long id, PasswordResetDto dto);
}
