package com.fa.training.medreminder.dal.implementation;

import com.fa.training.medreminder.dal.contract.IAccountDal;
import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.repository.contract.IAccountRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AccountDalImpl implements IAccountDal {

    private final IAccountRepository accountRepository;

    @Override
    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Override
    public Account save(Account account) {
        return accountRepository.save(account);
    }

    @Override
    public Optional<Account> findByUsername(String username) {
        return accountRepository.findByUsername(username);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return accountRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return accountRepository.existsByEmail(email);
    }

    @Override
    public void updateAccountStatus(Long accountId, boolean status) {
        accountRepository.updateAccountStatus(accountId, status);
    }

    @Override
    public boolean existsByUsernameAndIdNot(String username, Long id) {
        return accountRepository.existsByUsernameAndIdNot(username, id);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return accountRepository.existsByEmailAndIdNot(email, id);
    }

    @Override
    public Page<Account> search(String keyword, Long roleId, Pageable pageable) {
        return accountRepository.search(keyword, roleId, pageable);
    }
}
