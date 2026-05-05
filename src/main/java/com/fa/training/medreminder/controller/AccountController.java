package com.fa.training.medreminder.controller;

import com.fa.training.medreminder.common.ApiResponse;
import com.fa.training.medreminder.common.PagedResponse;
import com.fa.training.medreminder.dto.account.AccountCreateRequestDto;
import com.fa.training.medreminder.dto.account.AccountResponseDto;
import com.fa.training.medreminder.dto.account.AccountUpdateRequestDto;
import com.fa.training.medreminder.dto.account.PasswordResetDto;
import com.fa.training.medreminder.service.contract.IAccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
@Tag(name = "Account", description = "Account management")
public class AccountController {
    private final IAccountService accountService;
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse<List<AccountResponseDto>> getAll() {
        return accountService.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ApiResponse<AccountResponseDto> getById(@PathVariable Long id) {
        return accountService.findById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ApiResponse<AccountResponseDto> create(@Valid @RequestBody AccountCreateRequestDto accountDto) {
        return accountService.create(accountDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ApiResponse<AccountResponseDto> update(@PathVariable Long id, @Valid @RequestBody AccountUpdateRequestDto accountDto) {
        return accountService.update(id, accountDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/activate/{id}")
    public ResponseEntity activate(@PathVariable Long id) {
        accountService.updateAccountStatus(id, true);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/deactivate/{id}")
    public ResponseEntity deactivate(@PathVariable Long id) {
        accountService.updateAccountStatus(id, false);
        return ResponseEntity.ok().build();
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/reset-password/{id}")
    public ResponseEntity resetPassword(@PathVariable Long id, @Valid @RequestBody PasswordResetDto dto) {
        accountService.resetPassword(id, dto);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ApiResponse<PagedResponse<AccountResponseDto>> search(
      @RequestParam(value = "keyword", required = false) String keyword,
      @RequestParam(value = "roleId", required = false) Long roleId,
      @RequestParam(value = "page", defaultValue = "1") int page,
      @RequestParam(value = "size", defaultValue = "10") int size) {
        return accountService.search(keyword, roleId, page, size);
    }
}
