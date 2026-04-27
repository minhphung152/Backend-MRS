package com.fa.training.medreminder.service.contract;

import com.fa.training.medreminder.dto.account.AccountDto;

import java.util.List;

public interface IAccountService {

    List<AccountDto> findAll();

    AccountDto findById(Long id);

    void delete(Long id);
}
