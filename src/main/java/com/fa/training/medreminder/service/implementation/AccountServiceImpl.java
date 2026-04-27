package com.fa.training.medreminder.service.implementation;

import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.dto.account.AccountDto;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.exception.ResourceNotFoundException;
import com.fa.training.medreminder.mapper.AccountMapper;
import com.fa.training.medreminder.service.contract.IAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements IAccountService {

    private final IAccountDal accountDal;
    private final AccountMapper accountMapper;

    @Override
    public List<AccountDto> findAll() {
        return accountDal.findAll().stream().map(accountMapper::toDto).toList();
    }

    @Override
    public AccountDto findById(Long id) {
        Account account = accountDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return accountMapper.toDto(account);
    }

    @Override
    public void delete(Long id) {
        accountDal.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        accountDal.deleteById(id);
    }
}
