package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dal.contract.IRoleDal;
import com.fa.training.medreminder.dto.account.AccountCreateRequestDto;
import com.fa.training.medreminder.dto.account.AccountResponseDto;
import com.fa.training.medreminder.dto.account.AccountUpdateRequestDto;
import com.fa.training.medreminder.dto.account.PasswordResetDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Role;
import com.fa.training.medreminder.exception.DuplicateResourceException;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.AccountMapper;
import com.fa.training.medreminder.service.contract.IAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements IAccountService {

    private final IAccountDal accountDal;
    private final IRoleDal roleDal;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<List<AccountResponseDto>> findAll() {
        return ApiResponse.success(accountDal.findAll().stream().map(accountMapper::toDto).toList());
    }

    @Override
    public ApiResponse<AccountResponseDto> findById(Long id) {
        Account account = accountDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return ApiResponse.success(accountMapper.toDto(account));
    }

    @Override
    public ApiResponse<AccountResponseDto> create(AccountCreateRequestDto dto) {
        Role role = roleDal.findById(dto.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + dto.getRoleId()));
        
        if (accountDal.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email existed: " + dto.getEmail());
        }
        
        if (accountDal.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("Username existed: " + dto.getUsername());
        }
        
        Account account = accountMapper.toEntity(dto, role);
        
        return ApiResponse.success("User created successfully", accountMapper.toDto(accountDal.save(account)));
    }
    
    @Override
    public ApiResponse<AccountResponseDto> update(Long id, AccountUpdateRequestDto dto) {
        Role role = roleDal.findById(dto.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + dto.getRoleId()));
        
        if (accountDal.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new DuplicateResourceException("Email existed: " + dto.getEmail());
        }
        
        if (accountDal.existsByUsernameAndIdNot(dto.getUsername(), id)) {
            throw new DuplicateResourceException("Username existed: " + dto.getUsername());
        }
        
        Account account = accountDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        account.setUsername(dto.getUsername());
        account.setEmail(dto.getEmail());
        account.setPhoneNumber(dto.getPhoneNumber());
        account.setIdentityNumber(dto.getIdentityNumber());
        account.setDob(dto.getDob());
        account.setRole(role);
        
        return ApiResponse.success("User updated successfully", accountMapper.toDto(accountDal.save(account)));
    }

    @Override
    public ApiResponse<List<AccountResponseDto>> findByUsername(String username) {
        var accountList = accountDal.findByUsername(username);
        var mappedAccountList = accountList.stream().map(accountMapper::toDto).collect(Collectors.toList());
        return ApiResponse.success(mappedAccountList);
    }

    @Override
    public ApiResponse<List<AccountResponseDto>> findByEmail(String email) {
        var accountList = accountDal.findByEmail(email);
        var mappedAccountList = accountList.stream().map(accountMapper::toDto).collect(Collectors.toList());
        return ApiResponse.success(mappedAccountList);
    }

    @Override
    public void updateAccountStatus(Long accountId, boolean status) {
        accountDal.updateAccountStatus(accountId, status);
    }

    @Override
    public void resetPassword(Long id, PasswordResetDto dto) {
        Account account = accountDal.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        String encodedPassword = passwordEncoder.encode(dto.getPassword());
        account.setPassword(encodedPassword);
        
        accountDal.save(account);
    }

    @Override
    public ApiResponse<PagedResponse<AccountResponseDto>> search(String keyword, Long roleId, int page, int size) {
      Pageable pageable = PageRequest.of(page - 1, size);
      var accountPage = accountDal.search(keyword, (roleId == null || roleId == 0) ? null : roleId, pageable);
      var response = new PagedResponse<AccountResponseDto>();
      response.setContent(accountPage.getContent().stream().map(accountMapper::toDto).collect(Collectors.toList()));
      response.setPage(accountPage.getNumber() + 1);
      response.setSize(accountPage.getSize());
      response.setTotalElements(accountPage.getTotalElements());
      response.setTotalPages(accountPage.getTotalPages());
      return ApiResponse.success(response);
    }
}
