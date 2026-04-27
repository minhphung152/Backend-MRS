package com.fa.training.medreminder.repository.contract;

import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.repository.IGenericRepository;

import java.util.Optional;

public interface IAccountRepository extends IGenericRepository<Account, Long> {

    Optional<Account> findByUsername(String username);

    Optional<Account> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
